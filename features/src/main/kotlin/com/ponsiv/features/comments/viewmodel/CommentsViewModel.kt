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
import javax.inject.Inject

data class CommentUiState(
    val comments: List<Comment> = emptyList()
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
            _state.value = CommentUiState(comments)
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
}
