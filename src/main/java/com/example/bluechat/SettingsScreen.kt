package com.example.bluechat

import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.bluechat.ui.theme.*
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.SetOptions

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsScreen(onBack: () -> Unit) {
    val context = LocalContext.current
    val auth = FirebaseAuth.getInstance()
    val firestore = FirebaseFirestore.getInstance()
    val currentUser = auth.currentUser

    // State for toggles
    var notificationsEnabled by remember { mutableStateOf(true) }
    var readReceiptsEnabled by remember { mutableStateOf(true) }

    // Load current settings
    LaunchedEffect(Unit) {
        if (currentUser != null) {
            firestore.collection("users").document(currentUser.uid).get()
                .addOnSuccessListener { doc ->
                    if (doc.exists()) {
                        notificationsEnabled = doc.getBoolean("notificationsEnabled") ?: true
                        readReceiptsEnabled = doc.getBoolean("readReceiptsEnabled") ?: true
                    }
                }
        }
    }

    // Function to save settings
    fun saveSetting(field: String, value: Boolean) {
        if (currentUser != null) {
            firestore.collection("users").document(currentUser.uid)
                .set(mapOf(field to value), SetOptions.merge())
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Settings", color = TextWhite, fontWeight = FontWeight.Bold) },
                navigationIcon = {
                    IconButton(onClick = onBack) { Icon(Icons.Default.ArrowBack, contentDescription = "Back", tint = TextWhite) }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = PlayStationBlue)
            )
        },
        containerColor = DarkBackground
    ) { paddingValues ->
        Column(modifier = Modifier.padding(paddingValues).padding(16.dp)) {

            Text("Privacy & Notifications", color = VibrantBlue, fontWeight = FontWeight.Bold, fontSize = 18.sp)
            Spacer(modifier = Modifier.height(16.dp))

            // Toggle 1: Notifications
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text("Notifications", color = TextWhite, fontSize = 16.sp)
                    Text("Receive alerts for messages", color = TextGray, fontSize = 12.sp)
                }
                Switch(
                    checked = notificationsEnabled,
                    onCheckedChange = {
                        notificationsEnabled = it
                        saveSetting("notificationsEnabled", it)
                    },
                    colors = SwitchDefaults.colors(checkedThumbColor = VibrantBlue, checkedTrackColor = SurfaceGray)
                )
            }

            Divider(color = SurfaceGray, modifier = Modifier.padding(vertical = 16.dp))

            // Toggle 2: Read Receipts
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text("Read Receipts", color = TextWhite, fontSize = 16.sp)
                    Text("Let others see when you've read messages", color = TextGray, fontSize = 12.sp)
                }
                Switch(
                    checked = readReceiptsEnabled,
                    onCheckedChange = {
                        readReceiptsEnabled = it
                        saveSetting("readReceiptsEnabled", it)
                    },
                    colors = SwitchDefaults.colors(checkedThumbColor = VibrantBlue, checkedTrackColor = SurfaceGray)
                )
            }
        }
    }
}