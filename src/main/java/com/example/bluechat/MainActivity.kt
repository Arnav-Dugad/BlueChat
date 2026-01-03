package com.example.bluechat

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.runtime.*
import com.google.firebase.auth.FirebaseAuth

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            var isLoggedIn by remember { mutableStateOf(false) }

            // Screens: "home", "chat", "users_list", "create_group", "profile", "settings"
            var currentScreen by remember { mutableStateOf("home") }
            var currentChatId by remember { mutableStateOf("") }
            var currentChatName by remember { mutableStateOf("") }

            DisposableEffect(Unit) {
                val auth = FirebaseAuth.getInstance()
                val listener = FirebaseAuth.AuthStateListener { firebaseAuth ->
                    isLoggedIn = (firebaseAuth.currentUser != null)
                }
                auth.addAuthStateListener(listener)
                onDispose { auth.removeAuthStateListener(listener) }
            }

            if (isLoggedIn) {
                when (currentScreen) {
                    "home" -> {
                        HomeScreen(
                            onOpenChat = { chatId, chatName ->
                                currentChatId = chatId
                                currentChatName = chatName
                                currentScreen = "chat"
                            },
                            onOpenUserList = { currentScreen = "users_list" },
                            onOpenCreateGroup = { currentScreen = "create_group" },
                            onOpenProfile = { currentScreen = "profile" },
                            onOpenSettings = { currentScreen = "settings" } // NEW
                        )
                    }
                    "settings" -> {
                        SettingsScreen(onBack = { currentScreen = "home" })
                    }
                    "profile" -> {
                        ProfileScreen(
                            onBack = { currentScreen = "home" },
                            onLogout = { /* Listener handles logic */ }
                        )
                    }
                    "chat" -> {
                        ChatScreen(
                            chatId = currentChatId,
                            chatName = currentChatName,
                            onBack = { currentScreen = "home" }
                        )
                    }
                    "users_list" -> {
                        UsersScreen(
                            onBack = { currentScreen = "home" },
                            onUserClick = { chatId ->
                                currentChatId = chatId
                                currentChatName = "New Chat"
                                currentScreen = "chat"
                            }
                        )
                    }
                    "create_group" -> {
                        CreateGroupScreen(
                            onBack = { currentScreen = "home" },
                            onGroupCreated = { currentScreen = "home" }
                        )
                    }
                }
            } else {
                LoginScreen()
            }
        }
    }
}