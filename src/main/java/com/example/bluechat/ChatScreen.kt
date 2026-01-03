package com.example.bluechat

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Send
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.bluechat.ui.theme.*
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.Query
import com.google.firebase.firestore.SetOptions
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

// Updated Data Model
data class Message(
    val id: String = "",
    val text: String = "",
    val senderId: String = "",
    val timestamp: Long = 0,
    val read: Boolean = false // New Field!
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ChatScreen(
    chatId: String,
    chatName: String,
    onBack: () -> Unit
) {
    val auth = FirebaseAuth.getInstance()
    val firestore = FirebaseFirestore.getInstance()
    val currentUser = auth.currentUser

    var messages by remember { mutableStateOf(listOf<Message>()) }
    var messageText by remember { mutableStateOf("") }
    var isOtherUserTyping by remember { mutableStateOf(false) }

    // ---------------------------------------------------------
    // 1. MESSAGES LISTENER (Reads messages & Marks them as Read)
    // ---------------------------------------------------------
    LaunchedEffect(chatId) {
        firestore.collection("chats")
            .document(chatId)
            .collection("messages")
            .orderBy("timestamp", Query.Direction.DESCENDING)
            .addSnapshotListener { snapshot, _ ->
                if (snapshot != null) {
                    messages = snapshot.documents.map { doc ->
                        Message(
                            id = doc.id,
                            text = doc.getString("text") ?: "",
                            senderId = doc.getString("senderId") ?: "",
                            timestamp = doc.getLong("timestamp") ?: 0L,
                            read = doc.getBoolean("read") ?: false
                        )
                    }

                    // READ RECEIPT LOGIC:
                    // If I see a message from someone else that is NOT read, mark it read.
                    snapshot.documents.forEach { doc ->
                        val senderId = doc.getString("senderId")
                        val isRead = doc.getBoolean("read") ?: false
                        if (senderId != currentUser?.uid && !isRead) {
                            firestore.collection("chats")
                                .document(chatId)
                                .collection("messages")
                                .document(doc.id)
                                .update("read", true)
                        }
                    }
                }
            }
    }

    // ---------------------------------------------------------
    // 2. TYPING INDICATOR LISTENER (Who is typing?)
    // ---------------------------------------------------------
    LaunchedEffect(chatId) {
        firestore.collection("chats").document(chatId)
            .addSnapshotListener { snapshot, _ ->
                if (snapshot != null && snapshot.exists()) {
                    val typingMap = snapshot.get("typing") as? Map<String, Boolean>
                    // Check if anyone OTHER than me is typing
                    var someoneElseTyping = false
                    typingMap?.forEach { (userId, isTyping) ->
                        if (userId != currentUser?.uid && isTyping) {
                            someoneElseTyping = true
                        }
                    }
                    isOtherUserTyping = someoneElseTyping
                }
            }
    }

    // Helper to update MY typing status in the database
    // We use a Coroutine to "debounce" (don't spam the database)
    val scope = rememberCoroutineScope()
    fun updateMyTypingStatus(isTyping: Boolean) {
        if (currentUser == null) return
        val updates = hashMapOf<String, Any>(
            "typing.${currentUser.uid}" to isTyping
        )
        firestore.collection("chats").document(chatId).update(updates)
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text(chatName, color = TextWhite, fontWeight = FontWeight.Bold, fontSize = 20.sp)
                        // SHOW TYPING INDICATOR
                        if (isOtherUserTyping) {
                            Text(
                                "typing...",
                                color = VibrantBlue,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Back", tint = TextWhite)
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = PlayStationBlue)
            )
        },
        containerColor = DarkBackground
    ) { paddingValues ->

        Column(
            modifier = Modifier.fillMaxSize().padding(paddingValues)
        ) {
            LazyColumn(
                modifier = Modifier.weight(1f).padding(horizontal = 8.dp),
                reverseLayout = true
            ) {
                items(messages) { message ->
                    val isMe = message.senderId == currentUser?.uid

                    Column(
                        modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
                        horizontalAlignment = if (isMe) Alignment.End else Alignment.Start
                    ) {
                        // Pass the new data to the Bubble
                        MessageBubble(
                            messageText = message.text,
                            isMe = isMe,
                            timestamp = message.timestamp,
                            isRead = message.read
                        )
                    }
                }
            }

            // Input Area
            Row(
                modifier = Modifier.fillMaxWidth().padding(16.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                OutlinedTextField(
                    value = messageText,
                    onValueChange = {
                        messageText = it
                        // TRIGGER TYPING START
                        if (it.isNotEmpty()) {
                            updateMyTypingStatus(true)

                            // Auto-stop typing after 2 seconds of inactivity
                            scope.launch {
                                delay(2000)
                                updateMyTypingStatus(false)
                            }
                        } else {
                            updateMyTypingStatus(false)
                        }
                    },
                    placeholder = { Text("Message...", color = TextGray) },
                    shape = RoundedCornerShape(50),
                    colors = TextFieldDefaults.colors(
                        focusedContainerColor = SurfaceGray,
                        unfocusedContainerColor = SurfaceGray,
                        focusedIndicatorColor = Color.Transparent,
                        unfocusedIndicatorColor = Color.Transparent,
                        focusedTextColor = TextWhite,
                        unfocusedTextColor = TextWhite
                    ),
                    modifier = Modifier.weight(1f)
                )

                Spacer(modifier = Modifier.width(8.dp))

                FloatingActionButton(
                    onClick = {
                        if (messageText.isNotEmpty() && currentUser != null) {
                            // Stop typing immediately
                            updateMyTypingStatus(false)

                            val newMessage = hashMapOf(
                                "text" to messageText,
                                "senderId" to currentUser.uid,
                                "timestamp" to System.currentTimeMillis(),
                                "read" to false // Start as unread
                            )
                            firestore.collection("chats").document(chatId).collection("messages").add(newMessage)
                            messageText = ""
                        }
                    },
                    containerColor = VibrantBlue,
                    contentColor = TextWhite,
                    shape = CircleShape
                ) {
                    Icon(Icons.Default.Send, contentDescription = "Send")
                }
            }
        }
    }
}