package com.ponsiv.features.auth.viewmodel

import androidx.lifecycle.ViewModel
import com.ponsiv.core.util.Validation
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import javax.inject.Inject

enum class AuthMode {
    LOGIN,
    SIGNUP
}

data class AuthState(
    val mode: AuthMode = AuthMode.LOGIN,
    val email: String = "",
    val password: String = "",
    val name: String = "",
    val handle: String = "",
    val isSubmitting: Boolean = false,
    val showPassword: Boolean = false,
    val errorMessage: String? = null
) {
    val canSubmit: Boolean
        get() = when (mode) {
            AuthMode.LOGIN -> {
                Validation.isValidEmail(email) && Validation.isValidPassword(password)
            }
            AuthMode.SIGNUP -> {
                Validation.isValidEmail(email) &&
                Validation.isValidPassword(password) &&
                Validation.isValidName(name) &&
                Validation.isValidHandle(handle)
            }
        } && !isSubmitting
}

@HiltViewModel
class AuthViewModel @Inject constructor() : ViewModel() {

    private val _state = MutableStateFlow(AuthState())
    val state: StateFlow<AuthState> = _state.asStateFlow()

    fun updateEmail(email: String) {
        _state.update { it.copy(email = email, errorMessage = null) }
    }

    fun updatePassword(password: String) {
        _state.update { it.copy(password = password, errorMessage = null) }
    }

    fun updateName(name: String) {
        _state.update { it.copy(name = name, errorMessage = null) }
    }

    fun updateHandle(handle: String) {
        _state.update { it.copy(handle = handle.lowercase().replace(" ", "_"), errorMessage = null) }
    }

    fun togglePasswordVisibility() {
        _state.update { it.copy(showPassword = !it.showPassword) }
    }

    fun toggleMode() {
        _state.update {
            it.copy(
                mode = if (it.mode == AuthMode.LOGIN) AuthMode.SIGNUP else AuthMode.LOGIN,
                errorMessage = null
            )
        }
    }

    fun setSubmitting(isSubmitting: Boolean) {
        _state.update { it.copy(isSubmitting = isSubmitting) }
    }

    fun setError(message: String?) {
        _state.update { it.copy(errorMessage = message, isSubmitting = false) }
    }

    fun clearError() {
        _state.update { it.copy(errorMessage = null) }
    }
}
