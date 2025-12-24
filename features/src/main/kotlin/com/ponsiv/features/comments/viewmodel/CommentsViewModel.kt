package com.ponsiv.features.comments.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.ponsiv.core.model.Comment
import com.ponsiv.core.repository.CommentRepository
import com.ponsiv.core.repository.UserRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import java.util.UUID
import javax.inject.Inject

data class CommentUiState(
    val comments: List<Comment> = emptyList(),
    val likedCommentIDs: Set<String> = emptySet(),
    val likeCounts: Map<String, Int> = emptyMap()
)

@HiltViewModel
class CommentsViewModel @Inject constructor(
    private val commentRepository: CommentRepository,
    private val userRepository: UserRepository
) : ViewModel() {
    private val _state = MutableStateFlow(CommentUiState())
    val state: StateFlow<CommentUiState> = _state

    fun load(resourceId: String, resourceType: Comment.ResourceType) {
        viewModelScope.launch {
            val comments = commentRepository.loadComments(resourceId, resourceType)
            val user = userRepository.currentUser()
            val liked = user?.let { commentRepository.likedCommentIDs(it.id) } ?: emptyList()
            val counts = commentRepository.likeCounts(comments.map { it.id })
            _state.value = CommentUiState(
                comments = comments,
                likedCommentIDs = liked.map { it.toString() }.toSet(),
                likeCounts = counts.mapKeys { it.key.toString() }
            )
        }
    }

    fun addComment(resourceId: String, resourceType: Comment.ResourceType, message: String) {
        viewModelScope.launch {
            val user = userRepository.currentUser() ?: return@launch
            commentRepository.createComment(
                resourceID = resourceId,
                resourceType = resourceType,
                author = Comment.Author(user.id, user.name, user.avatarPath),
                message = message
            )
            load(resourceId, resourceType)
        }
    }

    fun toggleLike(resourceId: String, resourceType: Comment.ResourceType, commentId: String) {
        viewModelScope.launch {
            val user = userRepository.currentUser() ?: return@launch
            commentRepository.toggleLike(UUID.fromString(commentId), user.id)
            load(resourceId, resourceType)
        }
    }
}
