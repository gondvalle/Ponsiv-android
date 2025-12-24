package com.ponsiv.features.messages.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.ponsiv.core.model.MessageThread
import com.ponsiv.core.repository.MessagingRepository
import com.ponsiv.core.repository.UserRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

data class MessagesUiState(
    val threads: List<MessageThread> = emptyList()
)

@HiltViewModel
class MessagesViewModel @Inject constructor(
    private val messagingRepository: MessagingRepository,
    private val userRepository: UserRepository
) : ViewModel() {
    private val _state = MutableStateFlow(MessagesUiState())
    val state: StateFlow<MessagesUiState> = _state

    init {
        refresh()
    }

    fun refresh() {
        viewModelScope.launch {
            val user = userRepository.currentUser() ?: return@launch
            val threads = messagingRepository.loadThreads(user.id)
            _state.value = MessagesUiState(threads)
        }
    }
}
