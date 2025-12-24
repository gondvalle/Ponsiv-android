package com.ponsiv.features.profile.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.ponsiv.core.model.User
import com.ponsiv.core.repository.SocialGraphRepository
import com.ponsiv.core.repository.UserRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

data class ProfileUiState(
    val user: User? = null,
    val followers: List<java.util.UUID> = emptyList(),
    val following: List<java.util.UUID> = emptyList()
)

@HiltViewModel
class ProfileViewModel @Inject constructor(
    private val userRepository: UserRepository,
    private val socialGraphRepository: SocialGraphRepository
) : ViewModel() {
    private val _state = MutableStateFlow(ProfileUiState())
    val state: StateFlow<ProfileUiState> = _state

    init {
        refresh()
    }

    fun refresh() {
        viewModelScope.launch {
            val user = userRepository.currentUser()
            val followers = user?.let { socialGraphRepository.followers(it.id) } ?: emptyList()
            val following = user?.let { socialGraphRepository.following(it.id) } ?: emptyList()
            _state.value = ProfileUiState(user = user, followers = followers, following = following)
        }
    }
}
