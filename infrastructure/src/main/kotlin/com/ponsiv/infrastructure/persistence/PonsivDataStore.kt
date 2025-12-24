package com.ponsiv.infrastructure.persistence

import com.ponsiv.core.model.*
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
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import java.math.BigDecimal
import java.util.UUID

/**
 * Simple in-memory store that mimics the iOS PonsivDataStore behavior.
 * This keeps the project buildable while wiring UI and repositories.
 */
class PonsivDataStore :
    ProductRepository,
    EngagementRepository,
    UserRepository,
    SessionRepository,
    CartRepository,
    LookRepository,
    OrderRepository,
    CommentRepository,
    SocialGraphRepository,
    MessagingRepository {

    private val mutex = Mutex()

    // Core data
    private val productList = mutableListOf<Product>().apply { addAll(seedProducts()) }
    private val lookList = mutableListOf<Look>().apply { addAll(seedLooks()) }
    private val orders = mutableListOf<Order>()
    private val followers = mutableMapOf<String, MutableSet<String>>()
    private val cartByUser = mutableMapOf<String, CartState>()
    private val commentsByResource = mutableMapOf<String, MutableList<Comment>>()
    private val threads = mutableListOf<MessageThread>()
    private val messagesByThread = mutableMapOf<String, MutableList<DirectMessage>>()
    private val likesByUser = mutableMapOf<String, MutableSet<String>>()
    private val wardrobesByUser = mutableMapOf<String, MutableList<Wardrobe>>()

    private var currentUser: User? = seedUser()
    private var sessionID: String? = UUID.randomUUID().toString()

    override suspend fun loadProducts(): List<Product> = mutex.withLock { productList.toList() }

    override suspend fun likeCounts(): Map<String, Int> = mutex.withLock {
        productList.associate { product ->
            product.id to likesByUser.values.count { it.contains(product.id) }
        }
    }

    override suspend fun isLiked(productID: String, userID: String): Boolean = mutex.withLock {
        likesByUser[userID]?.contains(productID) == true
    }

    override suspend fun toggleLike(productID: String, userID: String): Boolean = mutex.withLock {
        val set = likesByUser.getOrPut(userID) { mutableSetOf() }
        val liked = if (set.contains(productID)) {
            set.remove(productID)
            false
        } else {
            set.add(productID)
            true
        }
        liked
    }

    override suspend fun likedIDs(userID: String): List<String> = mutex.withLock {
        likesByUser[userID]?.toList() ?: emptyList()
    }

    override suspend fun isInWardrobe(productID: String, userID: String): Boolean = mutex.withLock {
        wardrobesByUser[userID]?.any { it.productIds.contains(productID) } == true
    }

    override suspend fun toggleWardrobe(productID: String, userID: String): Boolean = mutex.withLock {
        val wardrobes = wardrobesByUser.getOrPut(userID) { mutableListOf(seedWardrobe()) }
        val wardrobe = wardrobes.first()
        val updated = if (wardrobe.productIds.contains(productID)) {
            wardrobe.copy(productIds = wardrobe.productIds - productID)
        } else {
            wardrobe.copy(productIds = wardrobe.productIds + productID)
        }
        wardrobes[0] = updated
        wardrobesByUser[userID] = wardrobes
        updated.productIds.contains(productID)
    }

    override suspend fun wardrobeIDs(userID: String): List<String> = mutex.withLock {
        wardrobesByUser[userID]?.map { it.id } ?: emptyList()
    }

    override suspend fun wardrobes(userID: String): List<Wardrobe> = mutex.withLock {
        wardrobesByUser[userID]?.toList() ?: listOf(seedWardrobe())
    }

    override suspend fun createWardrobe(
        name: String,
        userID: String,
        initialProductIDs: List<String>
    ): Wardrobe = mutex.withLock {
        val wardrobe = Wardrobe(id = UUID.randomUUID().toString(), name = name, productIds = initialProductIDs)
        val wardrobes = wardrobesByUser.getOrPut(userID) { mutableListOf() }
        wardrobes.add(wardrobe)
        wardrobe
    }

    override suspend fun updateWardrobeMembership(
        productID: String,
        wardrobeIDs: List<String>,
        userID: String
    ): List<Wardrobe> = mutex.withLock {
        val wardrobes = wardrobesByUser.getOrPut(userID) { mutableListOf(seedWardrobe()) }
        val updated = wardrobes.map { wardrobe ->
            if (wardrobeIDs.contains(wardrobe.id)) {
                wardrobe.copy(productIds = (wardrobe.productIds + productID).distinct())
            } else {
                wardrobe.copy(productIds = wardrobe.productIds - productID)
            }
        }
        wardrobesByUser[userID] = updated.toMutableList()
        updated
    }

    override suspend fun removeProductFromAllWardrobes(productID: String, userID: String) {
        mutex.withLock {
            val wardrobes = wardrobesByUser[userID] ?: return
            wardrobesByUser[userID] = wardrobes.map { it.copy(productIds = it.productIds - productID) }.toMutableList()
        }
    }

    override suspend fun updateWardrobe(wardrobe: Wardrobe, userID: String): Wardrobe = mutex.withLock {
        val wardrobes = wardrobesByUser.getOrPut(userID) { mutableListOf(seedWardrobe()) }
        val idx = wardrobes.indexOfFirst { it.id == wardrobe.id }
        if (idx >= 0) wardrobes[idx] = wardrobe else wardrobes.add(wardrobe)
        wardrobe
    }

    override suspend fun deleteWardrobe(id: String, userID: String) {
        mutex.withLock { wardrobesByUser[userID]?.removeAll { it.id == id } }
    }

    override suspend fun setWardrobeCover(
        wardrobeID: String,
        productID: String?,
        imagePath: String?,
        userID: String
    ): Wardrobe {
        val wardrobes = wardrobesByUser.getOrPut(userID) { mutableListOf(seedWardrobe()) }
        val idx = wardrobes.indexOfFirst { it.id == wardrobeID }
        val updated = if (idx >= 0) {
            wardrobes[idx].copy(coverImagePath = imagePath ?: wardrobes[idx].coverImagePath)
        } else {
            Wardrobe(id = wardrobeID, name = "Wardrobe", productIds = emptyList(), coverImagePath = imagePath)
        }
        if (idx >= 0) wardrobes[idx] = updated else wardrobes.add(updated)
        wardrobesByUser[userID] = wardrobes
        return updated
    }

    override suspend fun createUser(request: CreateUserRequest): User = mutex.withLock {
        val newUser = User(
            id = UUID.randomUUID().toString(),
            name = request.name,
            username = request.handle,
            email = request.email,
            avatarPath = request.avatarPath,
            bio = request.bio
        )
        currentUser = newUser
        newUser
    }

    override suspend fun authenticate(email: String, password: String): User {
        return currentUser ?: seedUser()
    }

    override suspend fun currentUser(): User? = currentUser

    override suspend fun updateCurrentUser(update: (User) -> User): User = mutex.withLock {
        val updated = update(currentUser ?: seedUser())
        currentUser = updated
        updated
    }

    override suspend fun logout() {
        currentUser = null
    }

    override suspend fun setCurrentUser(user: User?) {
        currentUser = user
    }

    override suspend fun allUsers(): List<User> = listOfNotNull(currentUser ?: seedUser())

    override suspend fun loadSession(): String? = sessionID

    override suspend fun persistSession(id: String?) {
        sessionID = id
    }

    override suspend fun loadCart(userID: String): CartState = mutex.withLock {
        cartByUser.getOrPut(userID) { CartState() }
    }

    override suspend fun saveCart(cart: CartState, userID: String) {
        mutex.withLock { cartByUser[userID] = cart }
    }

    override suspend fun clearCart(userID: String) {
        mutex.withLock { cartByUser[userID] = CartState() }
    }

    override suspend fun loadLooks(): List<Look> = mutex.withLock { lookList.toList() }

    override suspend fun save(look: Look) {
        mutex.withLock {
            lookList.add(look)
        }
    }

    override suspend fun update(look: Look) {
        mutex.withLock {
            val idx = lookList.indexOfFirst { it.id == look.id }
            if (idx >= 0) lookList[idx] = look else lookList.add(look)
        }
    }

    override suspend fun delete(lookID: String) {
        mutex.withLock { lookList.removeAll { it.id == lookID } }
    }

    override suspend fun loadOrders(userID: String): List<Order> = mutex.withLock {
        orders.filter { it.userId == userID }
    }

    override suspend fun save(orders: List<Order>, userID: String) {
        mutex.withLock {
            this.orders.removeAll { it.userId == userID }
            this.orders.addAll(orders)
        }
    }

    override suspend fun loadComments(resourceID: String, resourceType: Comment.ResourceType): List<Comment> =
        mutex.withLock {
            commentsByResource[resourceID]?.toList() ?: emptyList()
        }

    override suspend fun createComment(
        resourceID: String,
        resourceType: Comment.ResourceType,
        author: Comment.Author,
        message: String,
        parentID: String?
    ): Comment = mutex.withLock {
        val newComment = Comment(
            id = UUID.randomUUID().toString(),
            resourceID = resourceID,
            resourceType = resourceType,
            author = author,
            message = message,
            parentID = parentID
        )
        val list = commentsByResource.getOrPut(resourceID) { mutableListOf() }
        list.add(newComment)
        newComment
    }

    override suspend fun deleteComment(
        commentID: String,
        resourceID: String,
        resourceType: Comment.ResourceType,
        requestingUserID: String
    ) {
        mutex.withLock {
            commentsByResource[resourceID]?.removeAll { it.id == commentID }
        }
    }

    override suspend fun followers(userID: String): List<String> = mutex.withLock {
        followers[userID]?.map { it }?.toList() ?: emptyList()
    }

    override suspend fun following(userID: String): List<String> = mutex.withLock {
        followers.filterValues { it.contains(userID) }.keys.toList()
    }

    override suspend fun follow(userID: String, targetUserID: String) {
        mutex.withLock {
            val set = followers.getOrPut(targetUserID) { mutableSetOf() }
            set.add(userID)
        }
    }

    override suspend fun unfollow(userID: String, targetUserID: String) {
        mutex.withLock {
            followers[targetUserID]?.remove(userID)
        }
    }

    override suspend fun loadThreads(userID: String): List<MessageThread> = mutex.withLock {
        threads.filter { it.participantIds.contains(userID) }
    }

    override suspend fun loadThread(userID: String, otherUserID: String): MessageThread? = mutex.withLock {
        threads.firstOrNull { thread ->
            !thread.isGroup && thread.participantIds.toSet() == setOf(userID, otherUserID)
        }
    }

    override suspend fun loadThread(id: String): MessageThread? = mutex.withLock {
        threads.firstOrNull { it.id == id }
    }

    override suspend fun createThread(participantIDs: List<String>, name: String?, createdBy: String): MessageThread =
        mutex.withLock {
            val thread = MessageThread(
                id = UUID.randomUUID().toString(),
                participantIds = participantIDs,
                name = name,
                isGroup = participantIDs.size > 2
            )
            threads.add(thread)
            thread
        }

    override suspend fun sendMessage(
        senderID: String,
        recipientID: String,
        text: String?,
        productID: String?,
        lookID: String?,
        imageData: ByteArray?,
        isSystemMessage: Boolean
    ): DirectMessage {
        val thread = loadThread(senderID, recipientID) ?: createThread(
            participantIDs = listOf(senderID, recipientID),
            name = null,
            createdBy = senderID
        )
        return sendMessage(thread.id, senderID, text, productID, lookID, imageData, isSystemMessage)
    }

    override suspend fun sendMessage(
        threadID: String,
        senderID: String,
        text: String?,
        productID: String?,
        lookID: String?,
        imageData: ByteArray?,
        isSystemMessage: Boolean
    ): DirectMessage = mutex.withLock {
        val message = DirectMessage(
            id = UUID.randomUUID().toString(),
            threadId = threadID,
            senderId = senderID,
            content = text ?: "",
            productIds = productID?.let { listOf(it) } ?: emptyList(),
            lookIds = lookID?.let { listOf(it) } ?: emptyList()
        )
        val list = messagesByThread.getOrPut(threadID) { mutableListOf() }
        list.add(message)
        val idx = threads.indexOfFirst { it.id == threadID }
        if (idx >= 0) {
            val existing = threads[idx]
            threads[idx] = existing.copy(lastMessage = message, unreadCount = existing.unreadCount + 1)
        }
        message
    }

    override suspend fun markThreadAsRead(threadID: String, userID: String) {
        mutex.withLock {
            val idx = threads.indexOfFirst { it.id == threadID }
            if (idx >= 0) {
                threads[idx] = threads[idx].copy(unreadCount = 0)
            }
        }
    }

    override suspend fun updateThread(
        id: String,
        name: String?,
        avatarKey: String?,
        participantIDs: List<String>?
    ): MessageThread = mutex.withLock {
        val idx = threads.indexOfFirst { it.id == id }
        val current = threads.getOrNull(idx) ?: MessageThread(id, participantIDs ?: emptyList())
        val updated = current.copy(
            name = name ?: current.name,
            participantIds = participantIDs ?: current.participantIds
        )
        if (idx >= 0) threads[idx] = updated else threads.add(updated)
        updated
    }

    override suspend fun deleteMessage(
        messageID: String,
        threadID: String,
        requestingUserID: String
    ) {
        mutex.withLock {
            messagesByThread[threadID]?.removeAll { it.id == messageID }
        }
    }

    override suspend fun threads(): List<MessageThread> = mutex.withLock { threads.toList() }

    override suspend fun thread(id: String): MessageThread? = loadThread(id)

    override suspend fun messages(threadId: String): List<DirectMessage> = mutex.withLock {
        messagesByThread[threadId]?.toList() ?: emptyList()
    }

    // ---- Seed helpers ----
    private fun seedProducts(): List<Product> = listOf(
        Product(
            id = "p-1",
            brand = "Ponsiv",
            title = "Chaqueta bomber",
            price = BigDecimal("149.99"),
            sizes = listOf("S", "M", "L"),
            imagePaths = listOf("assets/images/jacket.png"),
            logoPath = "assets/logos/ponsiv.png",
            category = "Chaquetas",
            color = "Negro",
            style = "Casual",
            material = "Algodón",
            season = "Invierno",
            targetAudience = "Unisex"
        )
    )

    private fun seedLooks(): List<Look> = listOf(
        Look(
            id = "l-1",
            title = "Invierno minimal",
            description = "Look cálido con bomber negra",
            authorId = seedUser().id,
            productIds = seedProducts().map { it.id },
            coverImagePath = "assets/images/jacket.png"
        )
    )

    private fun seedWardrobe(): Wardrobe = Wardrobe(
        id = "w-1",
        name = "Favoritos",
        productIds = seedProducts().map { it.id },
        coverImagePath = seedProducts().firstOrNull()?.imagePaths?.firstOrNull()
    )

    private fun seedUser(): User = User(
        id = "u-1",
        name = "Ponsiv Demo",
        username = "demo",
        email = "demo@ponsiv.com",
        avatarPath = "assets/logos/ponsiv.png",
        bio = "Ponsiv demo user"
    )
}
