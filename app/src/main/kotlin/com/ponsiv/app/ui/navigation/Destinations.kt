package com.ponsiv.app.ui.navigation

sealed class AppDestination(val route: String) {
    object Feed : AppDestination("feed")
    object Explore : AppDestination("explore")
    object Looks : AppDestination("looks")
    object Profile : AppDestination("profile")
    object Cart : AppDestination("cart")
    object Messages : AppDestination("messages")
    data class Product(val id: String) : AppDestination("product/$id")
    data class Conversation(val threadId: String) : AppDestination("conversation/$threadId")
    data class Comments(val targetId: String, val type: String) :
        AppDestination("comments/$targetId/$type")

    companion object {
        const val PRODUCT_ARG = "productId"
        const val THREAD_ARG = "threadId"
        const val COMMENT_TARGET_ARG = "targetId"
        const val COMMENT_TYPE_ARG = "type"
    }
}
