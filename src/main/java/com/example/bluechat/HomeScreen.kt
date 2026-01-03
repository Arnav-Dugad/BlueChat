package com.example.bluechat

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.bluechat.ui.theme.*
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore

data class ChatItem(val id: String, val name: String, val type: String)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(
    onOpenChat: (String, String) -> Unit,
    onOpenCreateGroup: () -> Unit,
    onOpenUserList: () -> Unit,
    onOpenProfile: () -> Unit,
    onOpenSettings: () -> Unit // NEW NAV PARAMETER
) {
    val auth = FirebaseAuth.getInstance()
    val firestore = FirebaseFirestore.getInstance()
    val currentUser = auth.currentUser

    var myChats by remember { mutableStateOf(listOf<ChatItem>()) }
    var searchQuery by remember { mutableStateOf("") } // Search State

    // Filter Logic
    val filteredChats = if (searchQuery.isEmpty()) {
        myChats
    } else {
        myChats.filter { it.name.contains(searchQuery, ignoreCase = true) }
    }

    LaunchedEffect(Unit) {
        if (currentUser != null) {
            firestore.collection("chats")
                .whereArrayContains("participants", currentUser.uid)
                .addSnapshotListener { snapshot, _ ->
                    if (snapshot != null) {
                        myChats = snapshot.documents.map { doc ->
                            val type = doc.getString("type") ?: "private"
                            var finalName = "Chat"
                            if (type == "group") {
                                finalName = doc.getString("name") ?: "Group Chat"
                            } else {
                                val namesMap = doc.get("participantNames") as? Map<String, String>
                                if (namesMap != null) {
                                    for ((uid, name) in namesMap) {
                                        if (uid != currentUser.uid) finalName = name
                                    }
                                }
                            }
                            ChatItem(id = doc.id, name = finalName, type = type)
                        }
                    }
                }
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("BlueChat", color = TextWhite, fontWeight = FontWeight.Bold) },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = PlayStationBlue),
                actions = {
                    // SETTINGS BUTTON
                    IconButton(onClick = onOpenSettings) {
                        Icon(Icons.Default.Settings, contentDescription = "Settings", tint = TextWhite)
                    }
                    // PROFILE BUTTON
                    IconButton(onClick = onOpenProfile) {
                        Icon(Icons.Default.AccountCircle, contentDescription = "Profile", tint = TextWhite)
                    }
                }
            )
        },
        floatingActionButton = {
            Column(horizontalAlignment = Alignment.End) {
                // Better Group Icon (List/Stack look)
                SmallFloatingActionButton(
                    onClick = onOpenCreateGroup,
                    containerColor = SurfaceGray,
                    contentColor = TextWhite,
                    modifier = Modifier.padding(bottom = 16.dp)
                ) { Icon(Icons.Default.List, contentDescription = "Create Group") }

                ExtendedFloatingActionButton(
                    onClick = onOpenUserList,
                    containerColor = VibrantBlue,
                    contentColor = TextWhite,
                    icon = { Icon(Icons.Default.Edit, contentDescription = null) },
                    text = { Text("New Chat") }
                )
            }
        },
        containerColor = DarkBackground
    ) { paddingValues ->
        Column(modifier = Modifier.fillMaxSize().padding(paddingValues)) {

            // SEARCH BAR
            OutlinedTextField(
                value = searchQuery,
                onValueChange = { searchQuery = it },
                placeholder = { Text("Search chats...", color = TextGray) },
                leadingIcon = { Icon(Icons.Default.Search, contentDescription = null, tint = TextGray) },
                modifier = Modifier.fillMaxWidth().padding(16.dp),
                shape = RoundedCornerShape(50),
                colors = TextFieldDefaults.colors(
                    focusedContainerColor = SurfaceGray,
                    unfocusedContainerColor = SurfaceGray,
                    focusedIndicatorColor = Color.Transparent,
                    unfocusedIndicatorColor = Color.Transparent,
                    focusedTextColor = TextWhite,
                    unfocusedTextColor = TextWhite
                )
            )

            // Chat List
            LazyColumn {
                // Always show Global Chat if searching "Global" or query is empty
                if (searchQuery.isEmpty() || "Global".contains(searchQuery, ignoreCase = true)) {
                    item {
                        ChatRow(name = "Global Public Chat", isGroup = true) { onOpenChat("global_demo", "Global Public Chat") }
                        Divider(color = SurfaceGray, thickness = 0.5.dp)
                    }
                }

                items(filteredChats) { chat ->
                    ChatRow(name = chat.name, isGroup = (chat.type == "group")) { onOpenChat(chat.id, chat.name) }
                }
            }
        }
    }
}

@Composable
fun ChatRow(name: String, isGroup: Boolean, onClick: () -> Unit) {
    Surface(color = Color.Transparent, modifier = Modifier.fillMaxWidth().clickable { onClick() }) {
        Row(modifier = Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
            Box(
                modifier = Modifier.size(50.dp).clip(CircleShape).background(if (isGroup) PlayStationBlue else VibrantBlue),
                contentAlignment = Alignment.Center
            ) {
                Text(name.take(1).uppercase(), color = TextWhite, fontWeight = FontWeight.Bold, fontSize = 20.sp)
            }
            Spacer(modifier = Modifier.width(16.dp))
            Text(text = name, color = TextWhite, fontWeight = FontWeight.Bold, fontSize = 16.sp)
        }
    }
}