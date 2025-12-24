package com.ponsiv.features.cart.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.ponsiv.core.model.CartState
import com.ponsiv.core.repository.CartRepository
import com.ponsiv.core.repository.ProductRepository
import com.ponsiv.core.repository.UserRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

data class CartUiState(
    val cart: CartState = CartState()
)

@HiltViewModel
class CartViewModel @Inject constructor(
    private val cartRepository: CartRepository,
    private val userRepository: UserRepository,
    private val productRepository: ProductRepository
) : ViewModel() {

    private val _state = MutableStateFlow(CartUiState())
    val state: StateFlow<CartUiState> = _state

    init {
        refresh()
    }

    fun refresh() {
        viewModelScope.launch {
            val user = userRepository.currentUser() ?: return@launch
            _state.value = CartUiState(cartRepository.loadCart(user.id))
        }
    }

    fun increment(productId: String) {
        updateCart(productId, 1)
    }

    fun decrement(productId: String) {
        updateCart(productId, -1)
    }

    private fun updateCart(productId: String, delta: Int) {
        viewModelScope.launch {
            val user = userRepository.currentUser() ?: return@launch
            val cart = cartRepository.loadCart(user.id).update(productId, delta)
            cartRepository.saveCart(cart, user.id)
            _state.value = CartUiState(cart)
        }
    }
}
