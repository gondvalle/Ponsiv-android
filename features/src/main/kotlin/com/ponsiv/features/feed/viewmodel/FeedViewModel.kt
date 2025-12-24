package com.ponsiv.features.feed.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.ponsiv.core.model.Product
import com.ponsiv.core.repository.EngagementRepository
import com.ponsiv.core.repository.ProductRepository
import com.ponsiv.core.repository.UserRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

data class FeedUiState(
    val products: List<Product> = emptyList(),
    val likedIds: Set<String> = emptySet()
)

@HiltViewModel
class FeedViewModel @Inject constructor(
    private val productRepository: ProductRepository,
    private val engagementRepository: EngagementRepository,
    private val userRepository: UserRepository
) : ViewModel() {

    private val _state = MutableStateFlow(FeedUiState())
    val state: StateFlow<FeedUiState> = _state

    init {
        refresh()
    }

    fun refresh() {
        viewModelScope.launch {
            val user = userRepository.currentUser()
            val liked = user?.let { engagementRepository.likedIDs(it.id).toSet() } ?: emptySet()
            val products = productRepository.loadProducts()
            _state.value = FeedUiState(products = products, likedIds = liked)
        }
    }

    fun toggleLike(productId: String) {
        viewModelScope.launch {
            val currentUser = userRepository.currentUser() ?: return@launch
            engagementRepository.toggleLike(productId, currentUser.id)
            refresh()
        }
    }
}
