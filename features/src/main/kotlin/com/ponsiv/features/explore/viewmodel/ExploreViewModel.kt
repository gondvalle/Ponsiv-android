package com.ponsiv.features.explore.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.ponsiv.core.model.Product
import com.ponsiv.core.repository.ProductRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

data class ExploreUiState(
    val products: List<Product> = emptyList(),
    val query: String = ""
)

@HiltViewModel
class ExploreViewModel @Inject constructor(
    private val productRepository: ProductRepository
) : ViewModel() {
    private val _state = MutableStateFlow(ExploreUiState())
    val state: StateFlow<ExploreUiState> = _state

    init {
        refresh()
    }

    fun onQueryChange(query: String) {
        _state.value = _state.value.copy(query = query)
        refresh()
    }

    private fun refresh() {
        viewModelScope.launch {
            val allProducts = productRepository.loadProducts()
            val filtered = if (_state.value.query.isBlank()) {
                allProducts
            } else {
                allProducts.filter {
                    it.title.contains(_state.value.query, ignoreCase = true) ||
                        it.brand.contains(_state.value.query, ignoreCase = true)
                }
            }
            _state.value = _state.value.copy(products = filtered)
        }
    }
}
