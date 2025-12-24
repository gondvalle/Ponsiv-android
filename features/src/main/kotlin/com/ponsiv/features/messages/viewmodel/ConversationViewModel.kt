package com.ponsiv.features.messages.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.ponsiv.core.model.DirectMessage
import com.ponsiv.core.repository.MessagingRepository
import com.ponsiv.core.repository.UserRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

data class ConversationUiState(
    val messages: List<DirectMessage> = emptyList()
)

@HiltViewModel
class ConversationViewModel @Inject constructor(
    private val messagingRepository: MessagingRepository,
    private val userRepository: UserRepository
) : ViewModel() {

    private val _state = MutableStateFlow(ConversationUiState())
    val state: StateFlow<ConversationUiState> = _state

    fun load(threadId: String) {
        viewModelScope.launch {
            val thread = messagingRepository.loadThread(threadId)
            _state.value = ConversationUiState(thread?.messages ?: emptyList())
        }
    }

    fun send(threadId: String, text: String) {
        viewModelScope.launch {
            val user = userRepository.currentUser() ?: return@launch
            messagingRepository.sendMessage(threadId = threadId, senderID = user.id, text = text)
            load(threadId)
        }
    }
}
