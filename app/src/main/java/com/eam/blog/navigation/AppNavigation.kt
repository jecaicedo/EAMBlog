package com.eam.blog.navigation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.navArgument
import com.eam.blog.models.Post
import com.eam.blog.models.User
import com.eam.blog.models.UserRole
import com.eam.blog.screens.WelcomeScreen
import com.eam.blog.screens.LoginScreen
import com.eam.blog.screens.HomeScreen
import com.eam.blog.screens.CreatePostScreen
import com.eam.blog.screens.PostDetailScreen

@Composable
fun AppNavigation(navController: NavHostController) {

    val currentUser = remember { mutableStateOf<User?>(null) }

    val posts = remember {
        mutableStateListOf(
            Post(
                id = "1",
                title = "Bienvenidos al nuevo semestre",
                content = "Esperamos que este semestre sea lleno de aprendizajes y nuevas experiencias. ¡Éxitos a todos!",
                author = User(
                    id = "teacher1",
                    name = "Prof. María García",
                    email = "m.garcia@eam.edu.co",
                    role = UserRole.TEACHER
                ),
                timestamp = System.currentTimeMillis() - 3600000,
                likes = 15,
                commentsCount = 3
            ),
            Post(
                id = "2",
                title = "Proyecto de Investigación",
                content = "Estoy buscando compañeros para un proyecto de investigación sobre inteligencia artificial. ¿Alguien interesado?",
                author = User(
                    id = "student1",
                    name = "Carlos Rodríguez",
                    email = "c.rodriguez@estudiantes.eam.edu.co",
                    role = UserRole.STUDENT
                ),
                timestamp = System.currentTimeMillis() - 7200000,
                likes = 8,
                commentsCount = 5
            ),
            Post(
                id = "3",
                title = "Recordatorio: Fechas de exámenes",
                content = "Les recordamos revisar el calendario académico para las próximas fechas de evaluación. Pueden consultarlo en el portal estudiantil.",
                author = User(
                    id = "admin1",
                    name = "Admin EAM",
                    email = "admin@eam.edu.co",
                    role = UserRole.ADMIN
                ),
                timestamp = System.currentTimeMillis() - 10800000,
                likes = 25,
                commentsCount = 0
            )
        )
    }

    NavHost(
        navController = navController,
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
                    currentUser.value = user
                    navController.navigate(Screen.Home.route) {
                        popUpTo(Screen.Login.route) { inclusive = true }
                    }
                }
            )
        }

        composable(Screen.Home.route) {
            HomeScreen(
                currentUser = currentUser.value,
                posts = posts,
                onCreatePost = {
                    navController.navigate(Screen.CreatePost.route)
                },
                onPostClick = { post ->
                    navController.navigate(Screen.PostDetail.createRoute(post.id))
                },
                onLogout = {
                    currentUser.value = null
                    navController.navigate(Screen.Welcome.route) {
                        popUpTo(0) { inclusive = true }
                    }
                }
            )
        }

        composable(Screen.CreatePost.route) {
            CreatePostScreen(
                currentUser = currentUser.value,
                onPostCreated = { newPost ->
                    posts.add(0, newPost)
                    navController.popBackStack()
                },
                onCancel = {
                    navController.popBackStack()
                }
            )
        }

        composable(
            route = Screen.PostDetail.route,
            arguments = listOf(
                navArgument("postId") { type = NavType.StringType }
            )
        ) { backStackEntry ->
            val postId = backStackEntry.arguments?.getString("postId")
            val post = posts.find { it.id == postId }

            PostDetailScreen(
                post = post,
                currentUser = currentUser.value,
                onBackClick = {
                    navController.popBackStack()
                },
                onEditClick = {
                    // TODO: Implementar edición
                },
                onDeleteClick = {
                    post?.let { posts.remove(it) }
                    navController.popBackStack()
                }
            )
        }
    }
}