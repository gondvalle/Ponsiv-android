package com.ponsiv.app.ui.navigation

sealed class AppDestination(val route: String) {
    object Feed : AppDestination("feed")
    object Explore : AppDestination("explore")
    object Looks : AppDestination("looks")
    object Profile : AppDestination("profile")
    object Cart : AppDestination("cart")
    object Messages : AppDestination("messages")
    object CreateLook : AppDestination("createLook")
    object SharedProducts : AppDestination("sharedProducts")
    object SharedPhotos : AppDestination("sharedPhotos")
    object EditProfile : AppDestination("editProfile")

    data class Product(val id: String) : AppDestination("product/$id")
    data class LookDetail(val lookId: String, val fromProfile: Boolean) :
        AppDestination("lookDetail/$lookId?fromProfile=$fromProfile")
    data class LookInfo(val lookId: String) : AppDestination("lookInfo/$lookId")
    data class LookEdit(val lookId: String) : AppDestination("lookEdit/$lookId")
    data class UserProfile(val id: String) : AppDestination("userProfile/$id")
    data class BrandProfile(val brand: String) : AppDestination("brandProfile/$brand")
    data class FollowList(val kind: String, val userId: String) :
        AppDestination("followList/$kind/$userId")
    data class Conversation(val threadId: String) : AppDestination("conversation/$threadId")
    data class GroupDetail(val threadId: String) : AppDestination("groupDetail/$threadId")
    data class DirectConversationDetail(val threadId: String) : AppDestination("directConversationDetail/$threadId")
    data class LooksFeed(val lookId: String, val fromProfile: Boolean) :
        AppDestination("looksFeed/$lookId?fromProfile=$fromProfile")
    data class LikedFeed(val ownerId: String, val startId: String) :
        AppDestination("likedFeed/$ownerId/$startId")
    data class GroupParticipants(val threadId: String) :
        AppDestination("groupParticipants/$threadId")
    data class Wardrobe(val wardrobeId: String, val isAll: Boolean) :
        AppDestination("wardrobe/$wardrobeId?isAll=$isAll")
    data class EditWardrobe(val wardrobeId: String, val isAll: Boolean) :
        AppDestination("editWardrobe/$wardrobeId?isAll=$isAll")
    data class ProfileShare(val userId: String) : AppDestination("profileShare/$userId")
    data class Comments(val targetId: String, val type: String) :
        AppDestination("comments/$targetId/$type")

    companion object {
        const val PRODUCT_ARG = "productId"
        const val LOOK_ARG = "lookId"
        const val THREAD_ARG = "threadId"
        const val COMMENT_TARGET_ARG = "targetId"
        const val COMMENT_TYPE_ARG = "type"
        const val USER_ARG = "userId"
        const val BRAND_ARG = "brand"
        const val FOLLOW_KIND_ARG = "kind"
        const val OWNER_ARG = "ownerId"
        const val START_ARG = "startId"
        const val WARDROBE_ARG = "wardrobeId"
        const val FROM_PROFILE_ARG = "fromProfile"
        const val IS_ALL_ARG = "isAll"
    }
}
