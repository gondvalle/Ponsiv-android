package com.ponsiv.infrastructure.persistence.database

import androidx.room.Database
import androidx.room.RoomDatabase
import androidx.room.TypeConverters
import com.ponsiv.infrastructure.persistence.database.dao.*
import com.ponsiv.infrastructure.persistence.database.entity.*

@Database(
    entities = [
        UserEntity::class,
        ProductEntity::class,
        LookEntity::class,
        OrderEntity::class,
        WardrobeEntity::class,
        CommentEntity::class,
        MessageEntity::class,
        ThreadEntity::class,
        LikeEntity::class,
        WardrobeProductEntity::class,
        FollowEntity::class,
        CartItemEntity::class
    ],
    version = 1,
    exportSchema = false
)
@TypeConverters(Converters::class)
abstract class PonsivDatabase : RoomDatabase() {
    abstract fun userDao(): UserDao
    abstract fun productDao(): ProductDao
    abstract fun lookDao(): LookDao
    abstract fun orderDao(): OrderDao
    abstract fun wardrobeDao(): WardrobeDao
    abstract fun commentDao(): CommentDao
    abstract fun messageDao(): MessageDao
    abstract fun threadDao(): ThreadDao
    abstract fun engagementDao(): EngagementDao
    abstract fun socialGraphDao(): SocialGraphDao
    abstract fun cartDao(): CartDao

    companion object {
        const val DATABASE_NAME = "ponsiv_database"
    }
}
