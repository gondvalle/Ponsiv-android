package com.ponsiv.infrastructure.di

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
import com.ponsiv.core.util.RecommendationsApi
import com.ponsiv.infrastructure.network.RecommendationsApiImpl
import com.ponsiv.infrastructure.persistence.PonsivDataStore
import dagger.Binds
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton
import android.content.Context

@Module
@InstallIn(SingletonComponent::class)
abstract class InfrastructureBindings {
    @Binds
    @Singleton
    abstract fun bindProductRepository(store: PonsivDataStore): ProductRepository

    @Binds
    @Singleton
    abstract fun bindEngagementRepository(store: PonsivDataStore): EngagementRepository

    @Binds
    @Singleton
    abstract fun bindUserRepository(store: PonsivDataStore): UserRepository

    @Binds
    @Singleton
    abstract fun bindSessionRepository(store: PonsivDataStore): SessionRepository

    @Binds
    @Singleton
    abstract fun bindCartRepository(store: PonsivDataStore): CartRepository

    @Binds
    @Singleton
    abstract fun bindLookRepository(store: PonsivDataStore): LookRepository

    @Binds
    @Singleton
    abstract fun bindOrderRepository(store: PonsivDataStore): OrderRepository

    @Binds
    @Singleton
    abstract fun bindCommentRepository(store: PonsivDataStore): CommentRepository

    @Binds
    @Singleton
    abstract fun bindSocialGraphRepository(store: PonsivDataStore): SocialGraphRepository

    @Binds
    @Singleton
    abstract fun bindMessagingRepository(store: PonsivDataStore): MessagingRepository
}

@Module
@InstallIn(SingletonComponent::class)
object InfrastructureModule {
    @Provides
    @Singleton
    fun provideDataStore(@ApplicationContext context: Context): PonsivDataStore = PonsivDataStore(context)

    @Provides
    @Singleton
    fun provideRecommendationsApi(): RecommendationsApi = RecommendationsApiImpl()
}
