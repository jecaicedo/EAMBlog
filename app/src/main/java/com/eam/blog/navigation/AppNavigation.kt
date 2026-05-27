package com.eam.blog.navigation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.navArgument
import com.eam.blog.screens.CreatePostScreen
import com.eam.blog.screens.EditPostScreen
import com.eam.blog.screens.HomeScreen
import com.eam.blog.screens.LoginScreen
import com.eam.blog.screens.PostDetailScreen
import com.eam.blog.screens.WelcomeScreen
import com.eam.blog.viewmodel.PostViewModel
import com.eam.blog.viewmodel.PostsUiState
import com.eam.blog.viewmodel.UserViewModel

@Composable
fun AppNavigation(navController: NavHostController) {

    val postViewModel: PostViewModel = viewModel()
    val userViewModel: UserViewModel = viewModel()

    val postsUiState by postViewModel.uiState.collectAsState()
    val currentUser  by userViewModel.currentUser.collectAsState()

    NavHost(
        navController    = navController,
        startDestination = Screen.Welcome.route
    ) {

        composable(Screen.Welcome.route) {
            WelcomeScreen(
                onContinue = {
                    navController.navigate(Screen.Login.route) {
                        popUpTo(Screen.Welcome.route) { inclusive = true }
                    }
                }
            )
        }

        composable(Screen.Login.route) {
            LoginScreen(
                onLoginSuccess = { user ->
                    userViewModel.login(user)
                    navController.navigate(Screen.Home.route) {
                        popUpTo(Screen.Login.route) { inclusive = true }
                    }
                }
            )
        }

        composable(Screen.Home.route) {
            HomeScreen(
                currentUser  = currentUser,
                postsUiState = postsUiState,
                onCreatePost = { navController.navigate(Screen.CreatePost.route) },
                onPostClick  = { post ->
                    navController.navigate(Screen.PostDetail.createRoute(post.id))
                },
                onLogout = {
                    userViewModel.logout()
                    navController.navigate(Screen.Welcome.route) {
                        popUpTo(0) { inclusive = true }
                    }
                }
            )
        }

        composable(Screen.CreatePost.route) {
            CreatePostScreen(
                currentUser = currentUser,
                onPostCreated = { newPost ->
                    postViewModel.createPost(newPost)
                    navController.popBackStack()
                },
                onCancel = { navController.popBackStack() }
            )
        }

        composable(
            route     = Screen.PostDetail.route,
            arguments = listOf(navArgument("postId") { type = NavType.StringType })
        ) { backStackEntry ->
            val postId = backStackEntry.arguments?.getString("postId")
            val posts  = (postsUiState as? PostsUiState.Success)?.posts ?: emptyList()
            val post   = posts.find { it.id == postId }

            PostDetailScreen(
                post        = post,
                currentUser = currentUser,
                onBackClick = { navController.popBackStack() },
                onEditClick = {
                    post?.let { navController.navigate(Screen.EditPost.createRoute(it.id)) }
                },
                onDeleteClick = {
                    post?.let { postViewModel.deletePost(it.id, it.imageUrl) }
                    navController.popBackStack()
                },
                onLikeUpdate = { id, likes ->
                    postViewModel.updateLikes(id, likes)
                }
            )
        }

        composable(
            route     = Screen.EditPost.route,
            arguments = listOf(navArgument("postId") { type = NavType.StringType })
        ) { backStackEntry ->
            val postId = backStackEntry.arguments?.getString("postId")
            val posts  = (postsUiState as? PostsUiState.Success)?.posts ?: emptyList()
            val post   = posts.find { it.id == postId }

            EditPostScreen(
                post        = post,
                onSaveClick = { newTitle, newContent, newImageUrl ->
                    post?.let { postViewModel.updatePost(it.id, newTitle, newContent, newImageUrl) }
                    navController.popBackStack()
                },
                onCancel = { navController.popBackStack() }
            )
        }
    }
}
