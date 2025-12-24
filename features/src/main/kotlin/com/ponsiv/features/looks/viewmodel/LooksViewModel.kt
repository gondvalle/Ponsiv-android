package com.ponsiv.features.looks.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.ponsiv.core.model.Look
import com.ponsiv.core.repository.LookRepository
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
    private val lookRepository: LookRepository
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
            val look = Look(
                id = UUID.randomUUID().toString(),
                title = title,
                description = description,
                authorId = "u-1",
                productIds = productIds
            )
            lookRepository.save(look)
            refresh()
        }
    }
}
