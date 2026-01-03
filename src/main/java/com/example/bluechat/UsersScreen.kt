package com.example.bluechat

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.bluechat.ui.theme.*
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.SetOptions

// Added 'status' to the data model
data class BlueUser(
    val uid: String = "",
    val email: String = "",
    val name: String = "",
    val status: String = ""
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun UsersScreen(
    onBack: () -> Unit,
    onUserClick: (String) -> Unit
) {
    val firestore = FirebaseFirestore.getInstance()
    val auth = FirebaseAuth.getInstance()
    val currentUser = auth.currentUser

    var users by remember { mutableStateOf(listOf<BlueUser>()) }
    var myName by remember { mutableStateOf("") }

    LaunchedEffect(Unit) {
        if (currentUser != null) {
            firestore.collection("users").document(currentUser.uid).get().addOnSuccessListener { doc ->
                myName = doc.getString("name") ?: "Unknown"
            }
        }
        firestore.collection("users").get().addOnSuccessListener { result ->
            users = result.documents.mapNotNull { doc ->
                val uid = doc.getString("uid")
                val email = doc.getString("email")
                val name = doc.getString("name") ?: "No Name"
                val status = doc.getString("status") ?: "Available" // Default if empty

                if (uid != null && email != null && uid != currentUser?.uid) {
                    BlueUser(uid, email, name, status)
                } else null
            }
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Select Contact", color = TextWhite, fontWeight = FontWeight.Bold) },
                navigationIcon = {
                    IconButton(onClick = onBack) { Icon(Icons.Default.ArrowBack, contentDescription = "Back", tint = TextWhite) }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = PlayStationBlue)
            )
        },
        containerColor = DarkBackground
    ) { paddingValues ->
        LazyColumn(modifier = Modifier.padding(paddingValues)) {
            items(users) { user ->
                UserItem(user = user, onClick = {
                    val myId = currentUser?.uid ?: ""
                    val otherId = user.uid
                    val chatId = if (myId < otherId) "${myId}_${otherId}" else "${otherId}_${myId}"

                    val nameMap = mapOf(myId to myName, otherId to user.name)
                    val chatData = hashMapOf(
                        "participants" to listOf(myId, otherId),
                        "participantNames" to nameMap,
                        "type" to "private",
                        "lastUpdated" to System.currentTimeMillis()
                    )
                    firestore.collection("chats").document(chatId)
                        .set(chatData, SetOptions.merge())
                        .addOnSuccessListener { onUserClick(chatId) }
                })
            }
        }
    }
}

@Composable
fun UserItem(user: BlueUser, onClick: () -> Unit) {
    Surface(
        color = SurfaceGray,
        modifier = Modifier.fillMaxWidth().padding(vertical = 1.dp).clickable { onClick() }
    ) {
        Row(modifier = Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
            Box(modifier = Modifier.size(40.dp).clip(CircleShape).background(VibrantBlue), contentAlignment = Alignment.Center) {
                Text(user.name.take(1).uppercase(), color = TextWhite, fontWeight = FontWeight.Bold)
            }
            Spacer(modifier = Modifier.width(16.dp))
            Column {
                Text(text = user.name, color = TextWhite, fontSize = 16.sp, fontWeight = FontWeight.Bold)
                // SHOW STATUS HERE
                Text(text = user.status, color = TextGray, fontSize = 12.sp)
            }
        }
    }
}