package com.ponsiv.features.looks.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.ponsiv.core.model.Look
import com.ponsiv.core.repository.LookRepository
import com.ponsiv.core.repository.UserRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import java.util.UUID
import javax.inject.Inject

data class LooksUiState(
    val looks: List<Look> = emptyList()
)

@HiltViewModel
class LooksViewModel @Inject constructor(
    private val lookRepository: LookRepository,
    private val userRepository: UserRepository
) : ViewModel() {
    private val _state = MutableStateFlow(LooksUiState())
    val state: StateFlow<LooksUiState> = _state

    init {
        refresh()
    }

    fun refresh() {
        viewModelScope.launch {
            _state.value = _state.value.copy(looks = lookRepository.loadLooks())
        }
    }

    fun createLook(title: String, description: String?, productIds: List<String>) {
        viewModelScope.launch {
            val user = userRepository.currentUser()
            val author = Look.Author(
                name = user?.name ?: "Ponsiv",
                avatarPath = user?.avatarPath
            )
            val look = Look(
                id = UUID.randomUUID().toString(),
                title = title,
                author = author,
                userId = user?.id?.toString() ?: "",
                productIDs = productIds,
                coverPath = "",
                galleryPaths = emptyList(),
                description = description
            )
            lookRepository.save(look)
            refresh()
        }
    }
}
