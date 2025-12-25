package com.example.googlesigninapp.navigation

import androidx.compose.animation.*
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.runtime.Composable
import androidx.navigation.NavHostController
import androidx.navigation.compose.rememberNavController
import com.example.googlesigninapp.ui.theme.screens.MessageScreen
import com.example.googlesigninapp.ui.theme.screens.SignInScreen
import com.google.android.gms.auth.api.signin.GoogleSignInClient
import com.google.firebase.auth.FirebaseAuth
import com.google.accompanist.navigation.animation.AnimatedNavHost
import com.google.accompanist.navigation.animation.composable

@OptIn(ExperimentalAnimationApi::class)
@Composable
fun AppNavigation(
    auth: FirebaseAuth,
    googleSignInClient: GoogleSignInClient,
    startDestination: String
) {
    val navController: NavHostController = rememberNavController()

    AnimatedNavHost(
        navController = navController,
        startDestination = startDestination,
        enterTransition = {
            slideInHorizontally(
                initialOffsetX = { it },
                animationSpec = tween(500)
            ) + fadeIn(animationSpec = tween(500))
        },
        exitTransition = {
            slideOutHorizontally(
                targetOffsetX = { -it },
                animationSpec = tween(500)
            ) + fadeOut(animationSpec = tween(500))
        },
        popEnterTransition = {
            slideInHorizontally(
                initialOffsetX = { -it },
                animationSpec = tween(500)
            ) + fadeIn(animationSpec = tween(500))
        },
        popExitTransition = {
            slideOutHorizontally(
                targetOffsetX = { it },
                animationSpec = tween(500)
            ) + fadeOut(animationSpec = tween(500))
        }
    ) {
        composable(Screen.SignIn.route) {
            SignInScreen(
                googleSignInClient = googleSignInClient,
                auth = auth,
                navController = navController
            )
        }
        composable(Screen.Message.route) {
            val user = auth.currentUser
            if (user != null) {
                MessageScreen(
                    userId = user.uid,
                    auth = auth,
                    googleSignInClient = googleSignInClient,
                    navController = navController
                )
            }
        }
    }
}