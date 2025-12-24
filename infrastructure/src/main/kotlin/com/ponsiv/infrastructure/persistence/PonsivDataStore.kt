package com.ponsiv.infrastructure.persistence

import android.content.Context
import com.ponsiv.core.model.*
import com.ponsiv.core.repository.*
import com.ponsiv.core.util.AppError
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext
import kotlinx.datetime.Clock
import kotlinx.datetime.Instant
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json
import java.io.File
import java.math.BigDecimal
import java.util.UUID
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class PonsivDataStore @Inject constructor(
    @ApplicationContext private val context: Context
) : ProductRepository,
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
    private val json = Json { encodeDefaults = true; ignoreUnknownKeys = true }
    private val stateFile = File(context.filesDir, "ponsiv_state.json")

    private var cachedProducts: List<Product>? = null
    private var state: PersistedState = loadState()

    @Serializable
    private data class PersistedUser(
        val id: @Serializable(with = UUIDSerializer::class) UUID,
        val email: String,
        val passwordHash: String,
        val name: String,
        val handle: String,
        val avatarPath: String? = null,
        val age: Int? = null,
        val city: String? = null,
        val bio: String? = null,
        val sex: String? = null,
        @Serializable(with = InstantSerializer::class)
        val createdAt: Instant = Clock.System.now()
    ) {
        fun toUser(): User = User(
            id = id,
            email = email,
            passwordHash = passwordHash,
            name = name,
            handle = handle,
            avatarPath = avatarPath,
            age = age,
            city = city,
            bio = bio,
            sex = sex,
            createdAt = createdAt
        )
    }

    @Serializable
    private data class PersistedWardrobe(
        val id: @Serializable(with = UUIDSerializer::class) UUID,
        val name: String,
        val productIDs: List<String>,
        @Serializable(with = InstantSerializer::class)
        val createdAt: Instant = Clock.System.now(),
        val coverProductID: String? = null,
        val coverImagePath: String? = null
    ) {
        fun toWardrobe(): Wardrobe = Wardrobe(
            id = id,
            name = name,
            productIDs = productIDs,
            createdAt = createdAt,
            coverProductID = coverProductID,
            coverImagePath = coverImagePath
        )
    }

    @Serializable
    private data class PersistedMessage(
        val id: @Serializable(with = UUIDSerializer::class) UUID,
        val threadID: String,
        val senderID: @Serializable(with = UUIDSerializer::class) UUID,
        val recipientIDs: List<@Serializable(with = UUIDSerializer::class) UUID>,
        val text: String,
        val productID: String? = null,
        val lookID: String? = null,
        val imageKey: String? = null,
        @Serializable(with = InstantSerializer::class)
        val createdAt: Instant = Clock.System.now(),
        val readBy: List<@Serializable(with = UUIDSerializer::class) UUID> = emptyList(),
        val isSystemMessage: Boolean = false
    ) {
        fun toMessage(): DirectMessage = DirectMessage(
            id = id,
            threadID = threadID,
            senderID = senderID,
            recipientIDs = recipientIDs.ifEmpty { listOf(senderID) },
            text = text,
            productID = productID,
            lookID = lookID,
            imageKey = imageKey,
            createdAt = createdAt,
            readBy = readBy,
            isSystemMessage = isSystemMessage
        )

        companion object {
            fun from(message: DirectMessage): PersistedMessage = PersistedMessage(
                id = message.id,
                threadID = message.threadID,
                senderID = message.senderID,
                recipientIDs = message.recipientIDs,
                text = message.text,
                productID = message.productID,
                lookID = message.lookID,
                imageKey = message.imageKey,
                createdAt = message.createdAt,
                readBy = message.readBy,
                isSystemMessage = message.isSystemMessage
            )
        }
    }

    @Serializable
    private data class PersistedThread(
        val id: String,
        val participantIDs: List<@Serializable(with = UUIDSerializer::class) UUID>,
        val name: String? = null,
        val avatarKey: String? = null,
        val createdBy: @Serializable(with = UUIDSerializer::class) UUID,
        @Serializable(with = InstantSerializer::class)
        val createdAt: Instant = Clock.System.now()
    ) {
        fun toThread(messages: List<DirectMessage>): MessageThread = MessageThread(
            id = id,
            participantIDs = participantIDs,
            name = name,
            avatarKey = avatarKey,
            messages = messages.sortedBy { it.createdAt }
        )
    }

    @Serializable
    private data class PersistedState(
        val users: List<PersistedUser> = emptyList(),
        val sessionUserID: @Serializable(with = UUIDSerializer::class) UUID? = null,
        val carts: Map<String, Map<String, Int>> = emptyMap(),
        val likes: Map<String, List<String>> = emptyMap(),
        val wardrobe: Map<String, List<String>> = emptyMap(),
        val wardrobeCollections: Map<String, List<PersistedWardrobe>> = emptyMap(),
        val orders: Map<String, List<Order>> = emptyMap(),
        val looks: List<Look> = emptyList(),
        val comments: Map<String, List<Comment>> = emptyMap(),
        val commentLikes: Map<String, List<String>> = emptyMap(),
        val followers: Map<String, List<String>> = emptyMap(),
        val following: Map<String, List<String>> = emptyMap(),
        val messages: Map<String, List<PersistedMessage>> = emptyMap(),
        val threads: Map<String, PersistedThread> = emptyMap()
    )

    // MARK: - ProductRepository

    override suspend fun loadProducts(): List<Product> = mutex.withLock {
        cachedProducts?.let { return it }
        val products = decodeProducts()
        cachedProducts = products
        return products
    }

    override suspend fun likeCounts(): Map<String, Int> = mutex.withLock {
        val tally = mutableMapOf<String, Int>()
        for (ids in state.likes.values) {
            ids.forEach { id -> tally[id] = (tally[id] ?: 0) + 1 }
        }
        tally
    }

    // MARK: - EngagementRepository

    override suspend fun likedIDs(userID: UUID): List<String> = mutex.withLock {
        state.likes[userID.toString()] ?: emptyList()
    }

    override suspend fun wardrobeIDs(userID: UUID): List<String> = mutex.withLock {
        state.wardrobe[userID.toString()] ?: emptyList()
    }

    override suspend fun isLiked(productID: String, userID: UUID): Boolean = mutex.withLock {
        state.likes[userID.toString()]?.contains(productID) == true
    }

    override suspend fun isInWardrobe(productID: String, userID: UUID): Boolean = mutex.withLock {
        state.wardrobe[userID.toString()]?.contains(productID) == true
    }

    override suspend fun toggleLike(productID: String, userID: UUID): Boolean = mutex.withLock {
        val key = userID.toString()
        val array = state.likes[key]?.toMutableList() ?: mutableListOf()
        val liked = if (array.contains(productID)) {
            array.remove(productID)
            false
        } else {
            array.add(0, productID)
            true
        }
        state = state.copy(likes = state.likes + (key to array))
        persist()
        liked
    }

    override suspend fun toggleWardrobe(productID: String, userID: UUID): Boolean = mutex.withLock {
        val key = userID.toString()
        val array = state.wardrobe[key]?.toMutableList() ?: mutableListOf()
        val added = if (array.contains(productID)) {
            array.remove(productID)
            false
        } else {
            array.add(0, productID)
            true
        }
        var collections = state.wardrobeCollections[key] ?: emptyList()
        if (!added) {
            collections = collections.map {
                it.copy(productIDs = it.productIDs.filterNot { id -> id == productID })
            }
        }
        state = state.copy(
            wardrobe = state.wardrobe + (key to array),
            wardrobeCollections = state.wardrobeCollections + (key to collections)
        )
        persist()
        added
    }

    override suspend fun wardrobes(userID: UUID): List<Wardrobe> = mutex.withLock {
        val key = userID.toString()
        (state.wardrobeCollections[key] ?: emptyList())
            .map { it.toWardrobe() }
            .sortedByDescending { it.createdAt }
    }

    override suspend fun createWardrobe(
        name: String,
        userID: UUID,
        initialProductIDs: List<String>
    ): Wardrobe = mutex.withLock {
        val key = userID.toString()
        val trimmed = name.trim()
        val wardrobe = Wardrobe(
            id = UUID.randomUUID(),
            name = trimmed,
            productIDs = initialProductIDs,
            createdAt = Clock.System.now(),
            coverProductID = initialProductIDs.firstOrNull(),
            coverImagePath = null
        )
        val existing = state.wardrobeCollections[key]?.toMutableList() ?: mutableListOf()
        existing.add(0, PersistedWardrobe(
            id = wardrobe.id,
            name = wardrobe.name,
            productIDs = wardrobe.productIDs,
            createdAt = wardrobe.createdAt,
            coverProductID = wardrobe.coverProductID,
            coverImagePath = wardrobe.coverImagePath
        ))
        var global = state.wardrobe[key]?.toMutableList() ?: mutableListOf()
        initialProductIDs.reversed().forEach { id ->
            global.remove(id)
            global.add(0, id)
        }
        state = state.copy(
            wardrobeCollections = state.wardrobeCollections + (key to existing),
            wardrobe = state.wardrobe + (key to global)
        )
        persist()
        wardrobe
    }

    override suspend fun updateWardrobeMembership(
        productID: String,
        wardrobeIDs: List<UUID>,
        userID: UUID
    ): List<Wardrobe> = mutex.withLock {
        val key = userID.toString()
        val ids = wardrobeIDs.map { it.toString() }.toSet()
        val collections = (state.wardrobeCollections[key] ?: emptyList()).map { collection ->
            val has = ids.contains(collection.id.toString())
            val updatedProducts = if (has) {
                (listOf(productID) + collection.productIDs.filterNot { it == productID })
            } else {
                collection.productIDs.filterNot { it == productID }
            }
            val cover = if (collection.coverProductID == productID && !updatedProducts.contains(productID)) {
                updatedProducts.firstOrNull()
            } else {
                collection.coverProductID
            }
            collection.copy(productIDs = updatedProducts, coverProductID = cover)
        }
        state = state.copy(wardrobeCollections = state.wardrobeCollections + (key to collections))
        persist()
        collections.map { it.toWardrobe() }.sortedByDescending { it.createdAt }
    }

    override suspend fun removeProductFromAllWardrobes(productID: String, userID: UUID) {
        val key = userID.toString()
        mutex.withLock {
            val collections = (state.wardrobeCollections[key] ?: emptyList()).map { collection ->
                val updated = collection.productIDs.filterNot { it == productID }
                val cover = if (collection.coverProductID == productID) updated.firstOrNull() else collection.coverProductID
                collection.copy(productIDs = updated, coverProductID = cover)
            }
            state = state.copy(wardrobeCollections = state.wardrobeCollections + (key to collections))
            persist()
        }
    }

    override suspend fun updateWardrobe(wardrobe: Wardrobe, userID: UUID): Wardrobe = mutex.withLock {
        val key = userID.toString()
        val collections = state.wardrobeCollections[key]?.toMutableList() ?: throw AppError.NotFound
        val idx = collections.indexOfFirst { it.id == wardrobe.id }
        if (idx == -1) throw AppError.NotFound
        collections[idx] = PersistedWardrobe(
            id = wardrobe.id,
            name = wardrobe.name,
            productIDs = wardrobe.productIDs,
            createdAt = wardrobe.createdAt,
            coverProductID = wardrobe.coverProductID,
            coverImagePath = wardrobe.coverImagePath
        )
        state = state.copy(wardrobeCollections = state.wardrobeCollections + (key to collections))
        persist()
        wardrobe
    }

    override suspend fun deleteWardrobe(id: UUID, userID: UUID) {
        val key = userID.toString()
        mutex.withLock {
            val collections = (state.wardrobeCollections[key] ?: emptyList()).filterNot { it.id == id }
            state = state.copy(wardrobeCollections = state.wardrobeCollections + (key to collections))
            persist()
        }
    }

    override suspend fun setWardrobeCover(
        wardrobeID: UUID,
        productID: String?,
        imagePath: String?,
        userID: UUID
    ): Wardrobe = mutex.withLock {
        val key = userID.toString()
        val collections = state.wardrobeCollections[key]?.toMutableList() ?: throw AppError.NotFound
        val idx = collections.indexOfFirst { it.id == wardrobeID }
        if (idx == -1) throw AppError.NotFound
        val updated = collections[idx].copy(coverProductID = productID, coverImagePath = imagePath)
        collections[idx] = updated
        state = state.copy(wardrobeCollections = state.wardrobeCollections + (key to collections))
        persist()
        updated.toWardrobe()
    }

    // MARK: - UserRepository

    override suspend fun createUser(request: CreateUserRequest): User = mutex.withLock {
        if (state.users.any { it.email == request.email.lowercase() }) {
            throw AppError.EmailAlreadyUsed
        }
        val hashed = hashPassword(request.password)
        val user = User(
            email = request.email.lowercase(),
            passwordHash = hashed,
            name = request.name,
            handle = request.handle,
            avatarPath = request.avatarPath,
            age = request.age,
            city = request.city,
            bio = request.bio,
            sex = request.sex
        )
        val updatedUsers = state.users + PersistedUser(
            id = user.id,
            email = user.email,
            passwordHash = user.passwordHash,
            name = user.name,
            handle = user.handle,
            avatarPath = user.avatarPath,
            age = user.age,
            city = user.city,
            bio = user.bio,
            sex = user.sex,
            createdAt = user.createdAt
        )
        state = state.copy(users = updatedUsers, sessionUserID = user.id)
        persist()
        user
    }

    override suspend fun authenticate(email: String, password: String): User = mutex.withLock {
        val persisted = state.users.firstOrNull { it.email == email.lowercase() }
            ?: throw AppError.InvalidCredentials
        val hashed = hashPassword(password)
        if (hashed != persisted.passwordHash) throw AppError.InvalidCredentials
        state = state.copy(sessionUserID = persisted.id)
        persist()
        persisted.toUser()
    }

    override suspend fun currentUser(): User? = mutex.withLock {
        val id = state.sessionUserID ?: return null
        state.users.firstOrNull { it.id == id }?.toUser()
    }

    override suspend fun updateCurrentUser(update: (User) -> Unit): User = mutex.withLock {
        val id = state.sessionUserID ?: throw AppError.MissingSession
        val idx = state.users.indexOfFirst { it.id == id }
        if (idx == -1) throw AppError.MissingUser
        val mutable = state.users[idx].toUser()
        update(mutable)
        val updatedUsers = state.users.toMutableList()
        updatedUsers[idx] = PersistedUser(
            id = mutable.id,
            email = mutable.email,
            passwordHash = mutable.passwordHash,
            name = mutable.name,
            handle = mutable.handle,
            avatarPath = mutable.avatarPath,
            age = mutable.age,
            city = mutable.city,
            bio = mutable.bio,
            sex = mutable.sex,
            createdAt = mutable.createdAt
        )
        state = state.copy(users = updatedUsers)
        persist()
        mutable
    }

    override suspend fun logout() {
        mutex.withLock {
            state = state.copy(sessionUserID = null)
            persist()
        }
    }

    override suspend fun setCurrentUser(user: User?) {
        mutex.withLock {
            state = state.copy(sessionUserID = user?.id)
            persist()
        }
    }

    override suspend fun allUsers(): List<User> = mutex.withLock {
        state.users.map { it.toUser() }
    }

    // MARK: - SessionRepository

    override suspend fun loadSession(): UUID? = mutex.withLock { state.sessionUserID }

    override suspend fun persistSession(id: UUID?) {
        mutex.withLock {
            state = state.copy(sessionUserID = id)
            persist()
        }
    }

    // MARK: - CartRepository

    override suspend fun loadCart(forUserID: UUID): CartState = mutex.withLock {
        val quantities = state.carts[forUserID.toString()] ?: emptyMap()
        CartState(quantities)
    }

    override suspend fun saveCart(cart: CartState, forUserID: UUID) {
        mutex.withLock {
            state = state.copy(carts = state.carts + (forUserID.toString() to cart.quantities))
            persist()
        }
    }

    override suspend fun clearCart(forUserID: UUID) {
        mutex.withLock {
            state = state.copy(carts = state.carts + (forUserID.toString() to emptyMap()))
            persist()
        }
    }

    // MARK: - OrderRepository

    override suspend fun loadOrders(forUserID: UUID): List<Order> = mutex.withLock {
        state.orders[forUserID.toString()] ?: emptyList()
    }

    override suspend fun save(orders: List<Order>, forUserID: UUID) {
        mutex.withLock {
            state = state.copy(orders = state.orders + (forUserID.toString() to orders))
            persist()
        }
    }

    // MARK: - SocialGraphRepository

    override suspend fun followers(ofUserID: UUID): List<UUID> = mutex.withLock {
        (state.followers[ofUserID.toString()] ?: emptyList()).map { UUID.fromString(it) }
    }

    override suspend fun following(ofUserID: UUID): List<UUID> = mutex.withLock {
        (state.following[ofUserID.toString()] ?: emptyList()).map { UUID.fromString(it) }
    }

    override suspend fun follow(userID: UUID, targetUserID: UUID) {
        mutex.withLock {
            val followers = (state.followers[targetUserID.toString()] ?: emptyList()).toMutableList()
            if (!followers.contains(userID.toString())) followers.add(0, userID.toString())
            val following = (state.following[userID.toString()] ?: emptyList()).toMutableList()
            if (!following.contains(targetUserID.toString())) following.add(0, targetUserID.toString())
            state = state.copy(
                followers = state.followers + (targetUserID.toString() to followers),
                following = state.following + (userID.toString() to following)
            )
            persist()
        }
    }

    override suspend fun unfollow(userID: UUID, targetUserID: UUID) {
        mutex.withLock {
            val followers = (state.followers[targetUserID.toString()] ?: emptyList())
                .filterNot { it == userID.toString() }
            val following = (state.following[userID.toString()] ?: emptyList())
                .filterNot { it == targetUserID.toString() }
            state = state.copy(
                followers = state.followers + (targetUserID.toString() to followers),
                following = state.following + (userID.toString() to following)
            )
            persist()
        }
    }

    // MARK: - LookRepository

    override suspend fun loadLooks(): List<Look> = mutex.withLock {
        state.looks.sortedByDescending { it.createdAt }
    }

    override suspend fun save(look: Look) {
        mutex.withLock {
            state = state.copy(looks = state.looks + look)
            persist()
        }
    }

    override suspend fun update(look: Look) {
        mutex.withLock {
            val updated = state.looks.map { existing -> if (existing.id == look.id) look else existing }
            state = state.copy(looks = updated)
            persist()
        }
    }

    override suspend fun delete(lookID: String) {
        mutex.withLock {
            val updated = state.looks.filterNot { it.id == lookID }
            val comments = state.comments - commentThreadKey(lookID, Comment.ResourceType.LOOK)
            val likes = state.likes.mapValues { (_, ids) -> ids.filterNot { it == lookID } }
            state = state.copy(looks = updated, comments = comments, likes = likes)
            persist()
        }
    }

    // MARK: - CommentRepository

    override suspend fun loadComments(resourceID: String, resourceType: Comment.ResourceType): List<Comment> = mutex.withLock {
        state.comments[commentThreadKey(resourceID, resourceType)] ?: emptyList()
    }

    override suspend fun createComment(
        resourceID: String,
        resourceType: Comment.ResourceType,
        author: Comment.Author,
        message: String,
        parentID: UUID?
    ): Comment = mutex.withLock {
        val comment = Comment(
            resourceID = resourceID,
            resourceType = resourceType,
            author = author,
            parentID = parentID,
            message = message
        )
        val key = commentThreadKey(resourceID, resourceType)
        val thread = (state.comments[key] ?: emptyList()) + comment
        state = state.copy(comments = state.comments + (key to thread))
        persist()
        comment
    }

    override suspend fun deleteComment(
        commentID: UUID,
        resourceID: String,
        resourceType: Comment.ResourceType,
        requestingUserID: UUID
    ) {
        mutex.withLock {
            val key = commentThreadKey(resourceID, resourceType)
            val thread = state.comments[key] ?: return@withLock
            val updated = thread.filterNot { it.id == commentID || it.parentID == commentID }
            val updatedLikes = state.commentLikes.mapValues { (_, ids) ->
                ids.filterNot { it == commentID.toString() }
            }
            state = state.copy(comments = state.comments + (key to updated))
            state = state.copy(commentLikes = updatedLikes)
            persist()
        }
    }

    override suspend fun toggleLike(commentID: UUID, userID: UUID): Boolean = mutex.withLock {
        val key = userID.toString()
        val array = state.commentLikes[key]?.toMutableList() ?: mutableListOf()
        val liked = if (array.contains(commentID.toString())) {
            array.remove(commentID.toString())
            false
        } else {
            array.add(0, commentID.toString())
            true
        }
        state = state.copy(commentLikes = state.commentLikes + (key to array))
        persist()
        liked
    }

    override suspend fun likedCommentIDs(userID: UUID): List<UUID> = mutex.withLock {
        state.commentLikes[userID.toString()]
            ?.mapNotNull { runCatching { UUID.fromString(it) }.getOrNull() }
            ?: emptyList()
    }

    override suspend fun likeCounts(commentIDs: List<UUID>): Map<UUID, Int> = mutex.withLock {
        val tally = mutableMapOf<UUID, Int>()
        val ids = commentIDs.map { it.toString() }.toSet()
        for (liked in state.commentLikes.values) {
            liked.filter { ids.contains(it) }.forEach { id ->
                val uuid = runCatching { UUID.fromString(id) }.getOrNull() ?: return@forEach
                tally[uuid] = (tally[uuid] ?: 0) + 1
            }
        }
        tally
    }

    // MARK: - MessagingRepository

    override suspend fun loadThreads(forUserID: UUID): List<MessageThread> = mutex.withLock {
        val allThreadIDs = state.messages.keys + state.threads.keys
        val threads = allThreadIDs.mapNotNull { id ->
            val metadata = state.threads[id]
            val messages = state.messages[id]?.map { it.toMessage() } ?: emptyList()
            metadata?.toThread(messages) ?: buildThreadMetadataIfNeeded(id, messages)?.toThread(messages)
        }
        threads.filter { it.participantIDs.contains(forUserID) }
    }

    override suspend fun loadThread(betweenUserID: UUID, andOtherUserID: UUID): MessageThread? = mutex.withLock {
        val id = directThreadID(betweenUserID, andOtherUserID)
        loadThread(id)
    }

    override suspend fun loadThread(id: String): MessageThread? = mutex.withLock {
        val metadata = state.threads[id] ?: return@withLock null
        val messages = state.messages[id]?.map { it.toMessage() } ?: emptyList()
        metadata.toThread(messages)
    }

    override suspend fun createThread(participantIDs: List<UUID>, name: String?, createdBy: UUID): MessageThread = mutex.withLock {
        val id = "grp#${UUID.randomUUID()}"
        val metadata = PersistedThread(
            id = id,
            participantIDs = participantIDs,
            name = name,
            avatarKey = null,
            createdBy = createdBy
        )
        state = state.copy(
            threads = state.threads + (id to metadata),
            messages = state.messages + (id to emptyList())
        )
        persist()
        metadata.toThread(emptyList())
    }

    override suspend fun sendMessage(
        senderID: UUID,
        recipientID: UUID,
        text: String?,
        productID: String?,
        lookID: String?,
        imageData: ByteArray?,
        isSystemMessage: Boolean
    ): DirectMessage {
        val threadID = directThreadID(senderID, recipientID)
        return sendMessage(threadID, senderID, text, productID, lookID, imageData, isSystemMessage)
    }

    override suspend fun sendMessage(
        threadID: String,
        senderID: UUID,
        text: String?,
        productID: String?,
        lookID: String?,
        imageData: ByteArray?,
        isSystemMessage: Boolean
    ): DirectMessage = mutex.withLock {
        val resolvedText = text ?: ""
        val participants = state.threads[threadID]?.participantIDs ?: run {
            buildThreadMetadataIfNeeded(threadID, emptyList())?.participantIDs ?: listOf(senderID)
        }
        val recipients = participants.filterNot { it == senderID }
        val message = DirectMessage(
            threadID = threadID,
            senderID = senderID,
            recipientIDs = recipients.ifEmpty { listOf(senderID) },
            text = resolvedText,
            productID = productID,
            lookID = lookID,
            imageKey = null,
            isSystemMessage = isSystemMessage
        )
        val stored = (state.messages[threadID] ?: emptyList()).toMutableList()
        stored.add(PersistedMessage.from(message))
        val metadata = state.threads[threadID] ?: PersistedThread(
            id = threadID,
            participantIDs = listOf(senderID),
            name = null,
            avatarKey = null,
            createdBy = senderID
        )
        state = state.copy(
            messages = state.messages + (threadID to stored),
            threads = state.threads + (threadID to metadata)
        )
        persist()
        message
    }

    override suspend fun markThreadAsRead(threadID: String, userID: UUID) {
        mutex.withLock {
            val stored = state.messages[threadID] ?: return@withLock
            val updated = stored.map { msg ->
                if (msg.readBy.contains(userID)) msg
                else msg.copy(readBy = msg.readBy + userID)
            }
            state = state.copy(messages = state.messages + (threadID to updated))
            persist()
        }
    }

    override suspend fun updateThread(
        id: String,
        name: String?,
        avatarKey: String?,
        participantIDs: List<UUID>?
    ): MessageThread = mutex.withLock {
        val existing = state.threads[id] ?: throw AppError.NotFound
        val updated = existing.copy(
            name = name ?: existing.name,
            avatarKey = avatarKey ?: existing.avatarKey,
            participantIDs = participantIDs ?: existing.participantIDs
        )
        state = state.copy(threads = state.threads + (id to updated))
        persist()
        updated.toThread(state.messages[id]?.map { it.toMessage() } ?: emptyList())
    }

    override suspend fun deleteMessage(messageID: UUID, threadID: String, requestingUserID: UUID) {
        mutex.withLock {
            val stored = state.messages[threadID] ?: return@withLock
            val updated = stored.filterNot { it.id == messageID }
            state = state.copy(messages = state.messages + (threadID to updated))
            persist()
        }
    }

    // MARK: - Helpers

    private fun directThreadID(userA: UUID, userB: UUID): String {
        val sorted = listOf(userA.toString(), userB.toString()).sorted()
        return "dm#${sorted[0]}#${sorted[1]}"
    }

    private fun commentThreadKey(resourceID: String, type: Comment.ResourceType): String {
        return "${type.name}#$resourceID"
    }

    private fun buildThreadMetadataIfNeeded(threadID: String, messages: List<DirectMessage>): PersistedThread? {
        if (threadID.startsWith("dm#")) {
            val parts = threadID.removePrefix("dm#").split("#")
            if (parts.size == 2) {
                return PersistedThread(
                    id = threadID,
                    participantIDs = parts.map { UUID.fromString(it) },
                    name = null,
                    avatarKey = null,
                    createdBy = UUID.fromString(parts[0])
                )
            }
        }
        return null
    }

    private fun loadState(): PersistedState {
        return runCatching {
            if (!stateFile.exists()) return@runCatching PersistedState()
            val text = stateFile.readText()
            json.decodeFromString(PersistedState.serializer(), text)
        }.getOrElse { PersistedState() }
    }

    private suspend fun persist() {
        withContext(Dispatchers.IO) {
            runCatching {
                val data = json.encodeToString(PersistedState.serializer(), state)
                stateFile.writeText(data)
            }
        }
    }

    private fun hashPassword(plain: String): String {
        val digest = java.security.MessageDigest.getInstance("SHA-256")
        val bytes = digest.digest(plain.toByteArray())
        return bytes.joinToString("") { "%02x".format(it) }
    }

    // MARK: - Product decoding from assets

    @Serializable
    private data class ProductInfo(
        val nombre: String? = null,
        val marca: String? = null,
        val precio: Double? = null,
        val tallas: List<String>? = null,
        val categoria: String? = null,
        val subcategoria: String? = null,
        val descripcion: String? = null,
        val relacionados: List<String>? = null,
        val color: String? = null,
        val estilo: String? = null,
        val material: String? = null,
        val temporada: String? = null,
        val publico_objetivo: String? = null
    )

    private fun decodeProducts(): List<Product> {
        val base = "productos"
        val assetManager = context.assets
        val brands = assetManager.list(base)?.toList() ?: emptyList()
        val logos = loadLogos()
        val products = mutableListOf<Product>()

        for (brand in brands) {
            val productDirs = assetManager.list("$base/$brand") ?: continue
            for (productDir in productDirs) {
                val infoPath = "$base/$brand/$productDir/info.json"
                val infoJson = runCatching { assetManager.open(infoPath).bufferedReader().use { it.readText() } }.getOrNull()
                    ?: continue
                val info = json.decodeFromString(ProductInfo.serializer(), infoJson)
                val resolvedBrand = info.marca ?: brand
                val title = info.nombre ?: productDir
                val price = BigDecimal.valueOf(info.precio ?: 0.0)
                val sizes = info.tallas ?: emptyList()
                val imagePaths = imageRelativePaths("$base/$brand/$productDir/fotos")
                val logoPath = logos[resolvedBrand] ?: logos[brand]

                val product = Product(
                    id = productDir,
                    brand = resolvedBrand,
                    title = title,
                    price = price,
                    sizes = sizes,
                    imagePaths = imagePaths,
                    logoPath = logoPath,
                    category = info.categoria,
                    subcategory = info.subcategoria,
                    description = info.descripcion,
                    relatedProductIDs = info.relacionados ?: emptyList(),
                    color = info.color,
                    style = info.estilo,
                    material = info.material,
                    season = info.temporada,
                    targetAudience = info.publico_objetivo
                )
                products.add(product)
            }
        }

        return products.sortedWith(compareBy({ it.brand.lowercase() }, { it.title.lowercase() }))
    }

    private fun imageRelativePaths(dir: String): List<String> {
        val assetManager = context.assets
        val files = assetManager.list(dir)?.toList() ?: emptyList()
        return files.filter { name ->
            val ext = name.substringAfterLast('.', "").lowercase()
            ext in listOf("jpg", "jpeg", "png", "webp")
        }.sorted().map { name -> "$dir/$name" }
    }

    private fun loadLogos(): Map<String, String> {
        val assetManager = context.assets
        val files = assetManager.list("logos")?.toList() ?: emptyList()
        return files.associate { file ->
            val stem = file.substringBeforeLast('.')
            stem to "logos/$file"
        }
    }
}
