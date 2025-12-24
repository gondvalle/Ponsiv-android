package com.ponsiv.features.shared

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.ponsiv.core.model.CartItem
import com.ponsiv.core.model.Comment
import com.ponsiv.core.model.Look
import com.ponsiv.core.model.MessageThread
import com.ponsiv.core.model.Product
import com.ponsiv.core.model.User
import com.ponsiv.core.repository.CartRepository
import com.ponsiv.core.repository.CommentRepository
import com.ponsiv.core.repository.EngagementRepository
import com.ponsiv.core.repository.LookRepository
import com.ponsiv.core.repository.MessagingRepository
import com.ponsiv.core.repository.ProductRepository
import com.ponsiv.core.repository.SessionRepository
import com.ponsiv.core.repository.SocialGraphRepository
import com.ponsiv.core.repository.UserRepository
import com.ponsiv.core.util.RecommendationsApi
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class AppViewModel @Inject constructor(
    private val productRepository: ProductRepository,
    private val engagementRepository: EngagementRepository,
    private val userRepository: UserRepository,
    private val sessionRepository: SessionRepository,
    private val cartRepository: CartRepository,
    private val lookRepository: LookRepository,
    private val commentRepository: CommentRepository,
    private val socialGraphRepository: SocialGraphRepository,
    private val messagingRepository: MessagingRepository,
    private val recommendationsApi: RecommendationsApi
) : ViewModel() {

    private val _state = MutableStateFlow(AppState())
    val state: StateFlow<AppState> = _state.asStateFlow()

    init {
        bootstrap()
    }

    fun bootstrap() {
        viewModelScope.launch {
            try {
                val user = userRepository.currentUser()
                if (user == null) {
                    _state.value = _state.value.copy(phase = AppPhase.NEEDS_AUTHENTICATION)
                    return@launch
                }
                val products = productRepository.loadProducts()
                val looks = lookRepository.loadLooks()
                val cart = cartRepository.loadCart(user.id)
                val threads = messagingRepository.loadThreads(user.id)
                _state.value = _state.value.copy(
                    phase = AppPhase.READY,
                    user = user,
                    products = products,
                    looks = looks,
                    cart = cart,
                    threads = threads,
                    errorMessage = null
                )
            } catch (t: Throwable) {
                _state.value = _state.value.copy(
                    phase = AppPhase.FAILED,
                    errorMessage = t.message ?: "Error al iniciar"
                )
            }
        }
    }

    fun login(email: String, password: String) {
        viewModelScope.launch {
            runCatching { userRepository.authenticate(email, password) }
                .onSuccess { user ->
                    _state.value = _state.value.copy(phase = AppPhase.READY, user = user)
                    bootstrap()
                }
                .onFailure { t ->
                    _state.value = _state.value.copy(
                        phase = AppPhase.FAILED,
                        errorMessage = t.message ?: "Error de autenticación"
                    )
                }
        }
    }

    fun toggleLike(productId: String) {
        val userID = state.value.user?.id ?: return
        viewModelScope.launch {
            engagementRepository.toggleLike(productId, userID)
            val liked = engagementRepository.likedIDs(userID).toSet()
            val updatedProducts = state.value.products.map {
                if (it.id == productId) it.copy() else it
            }
            _state.value = _state.value.copy(products = updatedProducts)
        }
    }

    fun addToCart(product: Product, size: String? = null) {
        val userID = state.value.user?.id ?: return
        viewModelScope.launch {
            val cart = cartRepository.loadCart(userID)
            val updated = cart.update(product.id, 1)
            cartRepository.saveCart(updated, userID)
            _state.value = _state.value.copy(cart = updated)
        }
    }

    fun placeOrder() {
        // Placeholder hook for checkout flow
    }

    fun createLook(look: Look) {
        viewModelScope.launch {
            lookRepository.save(look)
            _state.value = _state.value.copy(looks = lookRepository.loadLooks())
        }
    }

    fun sendMessage(thread: MessageThread, content: String) {
        val userID = state.value.user?.id ?: return
        viewModelScope.launch {
            messagingRepository.sendMessage(
                threadID = thread.id,
                senderID = userID,
                text = content
            )
            _state.value = _state.value.copy(threads = messagingRepository.loadThreads(userID))
        }
    }

    fun addComment(targetId: String, type: Comment.ResourceType, text: String) {
        val user = state.value.user ?: return
        viewModelScope.launch {
            commentRepository.createComment(
                resourceID = targetId,
                resourceType = type,
                author = Comment.Author(user.id, user.name, user.avatarPath),
                message = text
            )
        }
    }
}
