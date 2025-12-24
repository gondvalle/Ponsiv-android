package com.ponsiv.features.shared

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.ponsiv.core.model.Comment
import com.ponsiv.core.model.Look
import com.ponsiv.core.model.MessageThread
import com.ponsiv.core.model.Order
import com.ponsiv.core.model.Status
import com.ponsiv.core.model.Product
import com.ponsiv.core.model.User
import com.ponsiv.core.model.Wardrobe
import com.ponsiv.core.repository.CartRepository
import com.ponsiv.core.repository.CommentRepository
import com.ponsiv.core.repository.EngagementRepository
import com.ponsiv.core.repository.LookRepository
import com.ponsiv.core.repository.MessagingRepository
import com.ponsiv.core.repository.OrderRepository
import com.ponsiv.core.repository.ProductRepository
import com.ponsiv.core.repository.SessionRepository
import com.ponsiv.core.repository.SocialGraphRepository
import com.ponsiv.core.repository.UserRepository
import com.ponsiv.core.util.AppError
import com.ponsiv.infrastructure.network.MessagingRealtimeClient
import com.ponsiv.infrastructure.support.AssetService
import com.ponsiv.infrastructure.support.NotificationHelper
import com.ponsiv.infrastructure.support.PhotoStorage
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.Job
import android.content.Context
import android.net.Uri
import java.io.File
import java.util.UUID
import javax.inject.Inject

@HiltViewModel
class AppViewModel @Inject constructor(
    private val productRepository: ProductRepository,
    private val engagementRepository: EngagementRepository,
    private val userRepository: UserRepository,
    private val sessionRepository: SessionRepository,
    private val cartRepository: CartRepository,
    private val lookRepository: LookRepository,
    private val orderRepository: OrderRepository,
    private val commentRepository: CommentRepository,
    private val socialGraphRepository: SocialGraphRepository,
    private val messagingRepository: MessagingRepository,
    private val assetService: AssetService,
    private val photoStorage: PhotoStorage,
    private val notificationHelper: NotificationHelper,
    private val realtimeClient: MessagingRealtimeClient
) : ViewModel() {

    private val _state = MutableStateFlow(AppState())
    val state: StateFlow<AppState> = _state.asStateFlow()
    private var realtimeJob: Job? = null
    private val notifiedMessageIds = mutableSetOf<UUID>()

    init {
        bootstrap()
    }

    fun bootstrap() {
        _state.value = _state.value.copy(phase = AppPhase.LOADING)
        viewModelScope.launch {
            try {
                val products = productRepository.loadProducts()
                val likeCounts = productRepository.likeCounts()
                val user = userRepository.currentUser()

                if (user == null) {
                    _state.value = _state.value.copy(
                        phase = AppPhase.NEEDS_AUTHENTICATION,
                        products = products,
                        likeCounts = likeCounts
                    )
                    return@launch
                }

                establishSession(user, likeCounts)
            } catch (t: Throwable) {
                _state.value = _state.value.copy(
                    phase = AppPhase.FAILED,
                    errorMessage = t.message ?: "Error al iniciar"
                )
            }
        }
    }

    private suspend fun establishSession(user: User, likeCounts: Map<String, Int>) {
        val cart = cartRepository.loadCart(user.id)
        val looks = lookRepository.loadLooks()
        val likedIDs = engagementRepository.likedIDs(user.id)
        val wardrobeIDs = engagementRepository.wardrobeIDs(user.id)
        val wardrobes = engagementRepository.wardrobes(user.id)
        val orders = orderRepository.loadOrders(user.id)
        val users = userRepository.allUsers()
        val followers = socialGraphRepository.followers(user.id)
        val following = socialGraphRepository.following(user.id)
        val threads = messagingRepository.loadThreads(user.id)

        _state.value = _state.value.copy(
            phase = AppPhase.READY,
            user = user,
            products = state.value.products.ifEmpty { productRepository.loadProducts() },
            looks = looks,
            cart = cart,
            likedProductIDs = likedIDs,
            wardrobeProductIDs = wardrobeIDs,
            likedProductIDsByUser = state.value.likedProductIDsByUser + (user.id to likedIDs),
            wardrobeProductIDsByUser = state.value.wardrobeProductIDsByUser + (user.id to wardrobeIDs),
            wardrobesByUser = state.value.wardrobesByUser + (user.id to wardrobes),
            orders = orders,
            likeCounts = likeCounts,
            users = users,
            followersByUser = state.value.followersByUser + (user.id to followers),
            followingByUser = state.value.followingByUser + (user.id to following),
            messageThreads = threads,
            unreadThreadIDs = recalculateUnreadThreads(user.id, threads),
            brandSession = null
        )
        startRealtime(user.id)
    }

    fun login(email: String, password: String) {
        viewModelScope.launch {
            val identifier = email.trim()
            val secret = password.trim()
            try {
                val user = userRepository.authenticate(identifier, secret)
                establishSession(user, productRepository.likeCounts())
            } catch (t: Throwable) {
                // intento login de marca
                if (brandCredentialsMatch(identifier, secret)) {
                    runCatching { establishBrandSession(identifier) }
                        .onFailure { error ->
                            _state.value = _state.value.copy(
                                phase = AppPhase.FAILED,
                                errorMessage = error.message
                            )
                        }
                } else {
                    _state.value = _state.value.copy(
                        phase = AppPhase.FAILED,
                        errorMessage = AppError.InvalidCredentials.message
                    )
                }
            }
        }
    }

    private suspend fun establishBrandSession(rawName: String) {
        val canonical = canonicalBrandName(rawName)
        _state.value = _state.value.copy(
            user = null,
            cart = CartState(),
            likedProductIDs = emptyList(),
            wardrobeProductIDs = emptyList(),
            likedProductIDsByUser = emptyMap(),
            wardrobeProductIDsByUser = emptyMap(),
            wardrobesByUser = emptyMap(),
            orders = syntheticOrders(canonical),
            looks = lookRepository.loadLooks(),
            brandSession = BrandSession(canonical),
            phase = AppPhase.READY
        )
    }

    private suspend fun canonicalBrandName(rawName: String): String {
        val normalized = rawName.trim()
        val products = productRepository.loadProducts()
        val product = products.firstOrNull { it.brand.equals(normalized, ignoreCase = true) }
            ?: throw AppError.BrandNotFound
        return product.brand
    }

    private fun brandCredentialsMatch(identifier: String, password: String): Boolean {
        if (identifier.isBlank() || password.isBlank()) return false
        return identifier.equals(password, ignoreCase = true)
    }

    private fun syntheticOrders(brand: String): List<Order> {
        val products = state.value.products.filter { it.brand.equals(brand, ignoreCase = true) }
        return products.flatMap { product ->
            listOf(
                Order(productID = product.id, brand = product.brand, title = product.title, size = product.sizes.firstOrNull() ?: "M", status = Status.Delivered),
                Order(productID = product.id, brand = product.brand, title = product.title, size = product.sizes.firstOrNull() ?: "M", status = Status.Shipped)
            )
        }
    }

    fun signUp(request: com.ponsiv.core.model.CreateUserRequest) {
        viewModelScope.launch {
            runCatching { userRepository.createUser(request) }
                .onSuccess { user ->
                    establishSession(user, productRepository.likeCounts())
                }
                .onFailure { error ->
                    _state.value = _state.value.copy(
                        phase = AppPhase.FAILED,
                        errorMessage = error.message
                    )
                }
        }
    }

    fun logout() {
        viewModelScope.launch {
            if (state.value.brandSession != null) {
                resetSessionState()
            } else {
                runCatching { userRepository.logout() }
                resetSessionState()
            }
        }
    }

    fun updateProfile(name: String, bio: String?): Boolean {
        val trimmedName = name.trim()
        if (trimmedName.isBlank()) return false
        val sanitizedBio = bio?.trim().orEmpty()
        viewModelScope.launch {
            val updated = userRepository.updateCurrentUser { user ->
                user.name = trimmedName
                user.bio = if (sanitizedBio.isBlank()) null else sanitizedBio
            }
            _state.value = state.value.copy(
                user = updated,
                users = state.value.users.map { if (it.id == updated.id) updated else it }
            )
        }
        return true
    }

    fun updatePreferences(update: (UserPreferences) -> UserPreferences) {
        _state.value = state.value.copy(userPreferences = update(state.value.userPreferences))
    }

    fun isBrandFollowed(brand: String): Boolean {
        return state.value.userPreferences.followedBrands.contains(brand)
    }

    fun toggleBrandFollow(brand: String) {
        updatePreferences { current ->
            val next = current.followedBrands.toMutableList()
            if (next.contains(brand)) {
                next.removeAll { it == brand }
            } else {
                next.add(0, brand)
            }
            current.copy(followedBrands = next.distinct())
        }
    }

    fun isLiked(productId: String): Boolean = state.value.likedProductIDs.contains(productId)

    fun isInWardrobe(productId: String): Boolean = state.value.wardrobeProductIDs.contains(productId)

    fun isLookLiked(lookId: String): Boolean = state.value.likedProductIDs.contains(lookId)

    private fun resetSessionState() {
        realtimeJob?.cancel()
        realtimeJob = null
        notifiedMessageIds.clear()
        _state.value = AppState(phase = AppPhase.NEEDS_AUTHENTICATION)
    }

    fun toggleLike(product: Product) {
        val user = state.value.user ?: return
        viewModelScope.launch {
            val liked = engagementRepository.toggleLike(product.id, user.id)
            val updated = state.value.likedProductIDs.toMutableList().apply {
                remove(product.id)
                if (liked) add(0, product.id)
            }
            _state.value = state.value.copy(
                likedProductIDs = updated,
                likedProductIDsByUser = state.value.likedProductIDsByUser + (user.id to updated)
            )
        }
    }

    fun toggleLookLike(look: Look) {
        val user = state.value.user ?: return
        viewModelScope.launch {
            val liked = engagementRepository.toggleLike(look.id, user.id)
            val updated = state.value.likedProductIDs.toMutableList().apply {
                remove(look.id)
                if (liked) add(0, look.id)
            }
            _state.value = state.value.copy(
                likedProductIDs = updated,
                likedProductIDsByUser = state.value.likedProductIDsByUser + (user.id to updated)
            )
        }
    }

    fun toggleWardrobe(product: Product) {
        val user = state.value.user ?: return
        viewModelScope.launch {
            val added = engagementRepository.toggleWardrobe(product.id, user.id)
            val updated = state.value.wardrobeProductIDs.toMutableList().apply {
                remove(product.id)
                if (added) add(0, product.id)
            }
            _state.value = state.value.copy(
                wardrobeProductIDs = updated,
                wardrobeProductIDsByUser = state.value.wardrobeProductIDsByUser + (user.id to updated)
            )
        }
    }

    fun addToCart(productID: String, quantity: Int = 1) {
        val user = state.value.user ?: return
        val updated = state.value.cart.update(productID, quantity)
        _state.value = state.value.copy(cart = updated)
        viewModelScope.launch { cartRepository.saveCart(updated, user.id) }
    }

    fun removeFromCart(productID: String, quantity: Int = 1) {
        addToCart(productID, -quantity)
    }

    fun clearCart() {
        val user = state.value.user ?: return
        val cleared = state.value.cart.clear()
        _state.value = state.value.copy(cart = cleared)
        viewModelScope.launch { cartRepository.saveCart(cleared, user.id) }
    }

    fun placeOrder() {
        val user = state.value.user ?: return
        val items = state.value.cart.quantities
        if (items.isEmpty()) return
        val products = state.value.products.associateBy { it.id }
        val orders = items.flatMap { (id, qty) ->
            val product = products[id] ?: return@flatMap emptyList<Order>()
            List(qty) {
                Order(
                    productID = product.id,
                    brand = product.brand,
                    title = product.title,
                    size = product.sizes.firstOrNull() ?: "M",
                    status = Status.Shipped
                )
            }
        }
        _state.value = state.value.copy(orders = orders)
        viewModelScope.launch {
            orderRepository.save(orders, user.id)
            clearCart()
        }
    }

    fun createLook(look: Look) {
        viewModelScope.launch {
            lookRepository.save(look)
            _state.value = state.value.copy(looks = lookRepository.loadLooks())
        }
    }

    fun updateLook(look: Look) {
        viewModelScope.launch {
            lookRepository.update(look)
            _state.value = state.value.copy(looks = lookRepository.loadLooks())
        }
    }

    fun deleteLook(id: String) {
        viewModelScope.launch {
            lookRepository.delete(id)
            _state.value = state.value.copy(looks = lookRepository.loadLooks())
        }
    }

    fun updateWardrobe(wardrobe: Wardrobe) {
        val user = state.value.user ?: return
        viewModelScope.launch {
            engagementRepository.updateWardrobe(wardrobe, user.id)
            val collections = engagementRepository.wardrobes(user.id)
            _state.value = state.value.copy(wardrobesByUser = state.value.wardrobesByUser + (user.id to collections))
        }
    }

    fun looksFor(userID: UUID): List<Look> = state.value.looks.filter { it.userId == userID.toString() }

    fun userById(id: UUID): User? = state.value.users.firstOrNull { it.id == id }

    fun likedProducts(userID: UUID): List<Product> {
        val ids = state.value.likedProductIDsByUser[userID]
            ?: if (state.value.user?.id == userID) state.value.likedProductIDs else emptyList()
        val map = state.value.products.associateBy { it.id }
        return ids.mapNotNull { map[it] }
    }

    fun likedResources(userID: UUID): List<LikedResource> {
        val ids = state.value.likedProductIDsByUser[userID]
            ?: if (state.value.user?.id == userID) state.value.likedProductIDs else emptyList()
        val productMap = state.value.products.associateBy { it.id }
        val lookMap = state.value.looks.associateBy { it.id }
        return ids.mapNotNull { id ->
            productMap[id]?.let { LikedResource.ProductItem(it) }
                ?: lookMap[id]?.let { LikedResource.LookItem(it) }
        }
    }

    fun wardrobeProducts(userID: UUID): List<Product> {
        val ids = state.value.wardrobeProductIDsByUser[userID] ?: emptyList()
        val map = state.value.products.associateBy { it.id }
        return ids.mapNotNull { map[it] }
    }

    suspend fun ensureDirectThread(withUserID: UUID): MessageThread? {
        val current = state.value.user ?: return null
        val existing = state.value.messageThreads.firstOrNull { thread ->
            thread.participantIDs.toSet() == setOf(current.id, withUserID) && !thread.isGroup
        }
        if (existing != null) return existing
        val loaded = messagingRepository.loadThread(current.id, withUserID)
        if (loaded != null) {
            _state.value = state.value.copy(messageThreads = state.value.messageThreads + loaded)
            return loaded
        }
        val id = directThreadID(current.id, withUserID)
        val placeholder = MessageThread(id, listOf(current.id, withUserID), name = null, avatarKey = null, messages = emptyList())
        _state.value = state.value.copy(messageThreads = state.value.messageThreads + placeholder)
        return placeholder
    }

    fun followersCount(userID: UUID): Int = state.value.followersByUser[userID]?.size ?: 0

    fun followingCount(userID: UUID): Int = state.value.followingByUser[userID]?.size ?: 0

    fun isFollowing(targetID: UUID): Boolean {
        val current = state.value.user ?: return false
        return state.value.followingByUser[current.id]?.contains(targetID) == true
    }

    fun usersFollowers(userID: UUID): List<User> =
        state.value.followersByUser[userID]?.mapNotNull { id -> userById(id) } ?: emptyList()

    fun usersFollowing(userID: UUID): List<User> =
        state.value.followingByUser[userID]?.mapNotNull { id -> userById(id) } ?: emptyList()

    fun brandUUID(brandName: String): UUID {
        val normalized = brandName.trim().lowercase()
        val bytes = java.security.MessageDigest.getInstance("SHA-256").digest(normalized.toByteArray())
        val hex = bytes.take(16).joinToString("") { "%02x".format(it) }
        return UUID.fromString(
            "${hex.substring(0, 8)}-${hex.substring(8, 12)}-${hex.substring(12, 16)}-${hex.substring(16, 20)}-${hex.substring(20, 32)}"
        )
    }

    fun isBrandUser(userID: UUID): Boolean {
        val brands = state.value.products.map { it.brand }.toSet()
        return brands.any { brandUUID(it) == userID }
    }

    fun brandNameFor(userID: UUID): String? {
        val brands = state.value.products.map { it.brand }.toSet()
        return brands.firstOrNull { brandUUID(it) == userID }
    }

    fun loadComments(resourceId: String, type: Comment.ResourceType) {
        viewModelScope.launch {
            val key = commentThreadKey(resourceId, type)
            val comments = commentRepository.loadComments(resourceId, type)
            _state.value = state.value.copy(commentThreads = state.value.commentThreads + (key to comments))
        }
    }

    fun submitComment(resourceId: String, type: Comment.ResourceType, message: String, parentID: UUID? = null) {
        val user = state.value.user ?: return
        viewModelScope.launch {
            val author = Comment.Author(user.id, user.name, user.avatarPath)
            val comment = commentRepository.createComment(resourceId, type, author, message, parentID)
            val key = commentThreadKey(resourceId, type)
            val updated = (state.value.commentThreads[key] ?: emptyList()) + comment
            _state.value = state.value.copy(commentThreads = state.value.commentThreads + (key to updated.sortedBy { it.createdAt }))
        }
    }

    fun deleteComment(commentID: UUID, resourceId: String, type: Comment.ResourceType) {
        val user = state.value.user ?: return
        viewModelScope.launch {
            commentRepository.deleteComment(commentID, resourceId, type, user.id)
            val key = commentThreadKey(resourceId, type)
            val updated = (state.value.commentThreads[key] ?: emptyList())
                .filterNot { it.id == commentID || it.parentID == commentID }
            _state.value = state.value.copy(commentThreads = state.value.commentThreads + (key to updated))
        }
    }

    fun setFollow(follow: Boolean, targetUserID: UUID) {
        val current = state.value.user ?: return
        viewModelScope.launch {
            if (follow) {
                socialGraphRepository.follow(current.id, targetUserID)
            } else {
                socialGraphRepository.unfollow(current.id, targetUserID)
            }
            val followers = socialGraphRepository.followers(targetUserID)
            val following = socialGraphRepository.following(current.id)
            _state.value = state.value.copy(
                followersByUser = state.value.followersByUser + (targetUserID to followers),
                followingByUser = state.value.followingByUser + (current.id to following)
            )
        }
    }

    fun refreshThreads() {
        val current = state.value.user ?: return
        viewModelScope.launch {
            val threads = messagingRepository.loadThreads(current.id)
            _state.value = state.value.copy(
                messageThreads = threads,
                unreadThreadIDs = recalculateUnreadThreads(current.id, threads)
            )
        }
    }

    private fun startRealtime(userId: UUID) {
        if (realtimeJob?.isActive == true) return
        realtimeJob = realtimeClient.connect(viewModelScope, userId) {
            refreshThreadsAndNotify()
        }
    }

    private suspend fun refreshThreadsAndNotify() {
        val current = state.value.user ?: return
        val threads = messagingRepository.loadThreads(current.id)
        val unread = recalculateUnreadThreads(current.id, threads)
        _state.value = state.value.copy(
            messageThreads = threads,
            unreadThreadIDs = unread
        )

        threads.forEach { thread ->
            val last = thread.lastMessage ?: return@forEach
            if (last.senderID == current.id || last.isRead(current.id)) return@forEach
            if (!notifiedMessageIds.add(last.id)) return@forEach
            val title = thread.name ?: "Nuevo mensaje"
            val preview = when {
                last.productID != null -> "Producto compartido"
                last.lookID != null -> "Look compartido"
                last.imageKey != null -> "Foto compartida"
                else -> last.text
            }
            notificationHelper.notifyMessage(title, preview)
        }
    }

    fun sendMessage(threadID: String, text: String) {
        val current = state.value.user ?: return
        viewModelScope.launch {
            messagingRepository.sendMessage(threadID, current.id, text)
            refreshThreads()
        }
    }

    fun sendDirectMessage(recipientID: UUID, text: String, productID: String? = null, lookID: String? = null) {
        val current = state.value.user ?: return
        viewModelScope.launch {
            messagingRepository.sendMessage(current.id, recipientID, text, productID, lookID)
            refreshThreads()
        }
    }

    fun markThreadAsRead(threadID: String) {
        val current = state.value.user ?: return
        viewModelScope.launch {
            messagingRepository.markThreadAsRead(threadID, current.id)
            refreshThreads()
        }
    }

    fun assetURL(key: String?): String? = assetService.url(key)
    fun productImages(product: Product): List<String> = assetService.productImageURLs(product)
    fun productLogo(product: Product): String? = assetService.logoURL(product)
    fun lookCover(look: Look): String? = assetService.coverURL(look)
    fun lookGallery(look: Look): List<String> = assetService.galleryURLs(look)

    fun persistImageFromFile(source: File, preferredName: String): String {
        return photoStorage.persistTemporaryImage(source, preferredName)
    }

    fun importImageFromUri(context: Context, uri: Uri, preferredName: String): String? {
        return runCatching {
            val input = context.contentResolver.openInputStream(uri) ?: return null
            val temp = File.createTempFile("ponsiv_import_", ".jpg", context.cacheDir)
            input.use { stream ->
                temp.outputStream().use { output -> stream.copyTo(output) }
            }
            photoStorage.persistTemporaryImage(temp, preferredName)
        }.getOrNull()
    }

    private fun recalculateUnreadThreads(userID: UUID, threads: List<MessageThread>): Set<String> {
        return threads.filter { thread ->
            thread.messages.any { message -> message.senderID != userID && !message.isRead(userID) }
        }.map { it.id }.toSet()
    }

    private fun commentThreadKey(resourceID: String, type: Comment.ResourceType): String {
        return "${type.name}#$resourceID"
    }

    private fun directThreadID(a: UUID, b: UUID): String {
        val sorted = listOf(a.toString(), b.toString()).sorted()
        return "dm#${sorted[0]}#${sorted[1]}"
    }
}
