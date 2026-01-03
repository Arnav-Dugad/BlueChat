package com.example.bluechat

import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Check
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.bluechat.ui.theme.*
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CreateGroupScreen(
    onBack: () -> Unit,
    onGroupCreated: () -> Unit
) {
    val context = LocalContext.current
    val firestore = FirebaseFirestore.getInstance()
    val auth = FirebaseAuth.getInstance()
    val currentUser = auth.currentUser

    var groupName by remember { mutableStateOf("") }
    var allUsers by remember { mutableStateOf(listOf<BlueUser>()) }
    // This list holds the IDs of people we selected
    var selectedUserIds by remember { mutableStateOf(setOf<String>()) }

    // Fetch users
    LaunchedEffect(Unit) {
        firestore.collection("users").get().addOnSuccessListener { result ->
            allUsers = result.documents.mapNotNull { doc ->
                val uid = doc.getString("uid")
                val email = doc.getString("email")
                if (uid != null && email != null && uid != currentUser?.uid) {
                    BlueUser(uid, email)
                } else null
            }
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Create Group", color = TextWhite, fontWeight = FontWeight.Bold) },
                navigationIcon = {
                    IconButton(onClick = onBack) { Icon(Icons.Default.ArrowBack, contentDescription = "Back", tint = TextWhite) }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = PlayStationBlue)
            )
        },
        containerColor = DarkBackground
    ) { paddingValues ->
        Column(modifier = Modifier.padding(paddingValues).padding(16.dp)) {

            // Group Name Input
            OutlinedTextField(
                value = groupName,
                onValueChange = { groupName = it },
                label = { Text("Group Name", color = TextGray) },
                colors = TextFieldDefaults.colors(
                    focusedContainerColor = SurfaceGray,
                    unfocusedContainerColor = SurfaceGray,
                    focusedTextColor = TextWhite,
                    unfocusedTextColor = TextWhite
                ),
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(modifier = Modifier.height(16.dp))
            Text("Select Members:", color = TextWhite, fontWeight = FontWeight.Bold)
            Spacer(modifier = Modifier.height(8.dp))

            // List of users with Checkboxes
            LazyColumn(modifier = Modifier.weight(1f)) {
                items(allUsers) { user ->
                    val isSelected = selectedUserIds.contains(user.uid)
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 4.dp)
                            .background(if (isSelected) VibrantBlue.copy(alpha = 0.3f) else SurfaceGray, RoundedCornerShape(8.dp))
                            .clickable {
                                // Toggle selection logic
                                selectedUserIds = if (isSelected) {
                                    selectedUserIds - user.uid
                                } else {
                                    selectedUserIds + user.uid
                                }
                            }
                            .padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(user.email, color = TextWhite, modifier = Modifier.weight(1f))
                        if (isSelected) {
                            Icon(Icons.Default.Check, contentDescription = "Selected", tint = VibrantBlue)
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Create Button
            Button(
                onClick = {
                    if (groupName.isNotEmpty() && selectedUserIds.isNotEmpty()) {
                        val participants = selectedUserIds.toMutableList()
                        currentUser?.uid?.let { participants.add(it) } // Add myself

                        val newGroup = hashMapOf(
                            "name" to groupName,
                            "type" to "group",
                            "participants" to participants,
                            "lastUpdated" to System.currentTimeMillis()
                        )

                        // Add to Firestore (Let Firestore generate the ID)
                        firestore.collection("chats").add(newGroup)
                            .addOnSuccessListener {
                                Toast.makeText(context, "Group Created!", Toast.LENGTH_SHORT).show()
                                onGroupCreated()
                            }
                    } else {
                        Toast.makeText(context, "Enter name and select members", Toast.LENGTH_SHORT).show()
                    }
                },
                colors = ButtonDefaults.buttonColors(containerColor = PlayStationBlue),
                modifier = Modifier.fillMaxWidth().height(50.dp)
            ) {
                Text("Create Group")
            }
        }
    }
}