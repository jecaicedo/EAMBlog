package com.eam.blog.navigation

sealed class Screen(val route: String) {
    object Welcome    : Screen("welcome")
    object Login      : Screen("login")
    object Home       : Screen("home")
    object CreatePost : Screen("create_post")

    object PostDetail : Screen("post_detail/{postId}") {
        fun createRoute(postId: String) = "post_detail/$postId"
    }

    object EditPost : Screen("edit_post/{postId}") {
        fun createRoute(postId: String) = "edit_post/$postId"
    }
}
