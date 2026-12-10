package com.example.spot

import android.net.Uri
import androidx.compose.animation.*
import androidx.compose.animation.core.tween
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.compose.*
import com.example.spot.auth.LoginScreen
import com.example.spot.spot.ui.items.SpotsScreen
import com.example.spot.spot.ui.item.SpotScreen
import kotlinx.coroutines.launch

@Composable
fun SpotNavHost() {

    val auth = AppContainer.authRepository
    val session by auth.state.collectAsStateWithLifecycle()
    var restored by remember { mutableStateOf(false) }
    val scope = rememberCoroutineScope()

    LaunchedEffect(Unit) {
        try {
            auth.restoreSession()
        } finally {
            restored = true
        }
    }

    Surface(
        modifier = Modifier.fillMaxSize(),
        color = MaterialTheme.colorScheme.background
    ) {

        if (!restored) {

            Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.Center
            ) {
                CircularProgressIndicator()
            }

        } else if (session == null) {

            LoginScreen()

        } else key(session!!.owner) {

            val nav = rememberNavController()

            NavHost(
                navController = nav,
                startDestination = "spots",

                enterTransition = {
                    fadeIn(tween(250)) +
                            slideInHorizontally(tween(250)) { it / 5 }
                },

                exitTransition = {
                    fadeOut(tween(200))
                },

                popEnterTransition = {
                    fadeIn(tween(250))
                },

                popExitTransition = {
                    fadeOut(tween(200)) +
                            slideOutHorizontally(tween(250)) { it / 5 }
                }
            ) {

                composable("spots") {

                    SpotsScreen(
                        onItem = {
                            nav.navigate("spots/" + Uri.encode(it))
                        },
                        onAdd = {
                            nav.navigate("new")
                        },
                        onLogout = {
                            scope.launch {
                                auth.logout()
                            }
                        }
                    )
                }

                composable("spots/{id}") { entry ->

                    SpotScreen(
                        id = entry.arguments?.getString("id"),
                        onClose = {
                            nav.popBackStack()
                        }
                    )
                }

                composable("new") {

                    SpotScreen(
                        id = null,
                        onClose = {
                            nav.popBackStack()
                        }
                    )
                }
            }
        }
    }
}