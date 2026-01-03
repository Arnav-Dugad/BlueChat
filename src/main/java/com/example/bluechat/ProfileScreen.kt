package com.example.bluechat

import android.widget.Toast
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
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
fun ProfileScreen(
    onBack: () -> Unit,
    onLogout: () -> Unit
) {
    val context = LocalContext.current
    val auth = FirebaseAuth.getInstance()
    val firestore = FirebaseFirestore.getInstance()
    val currentUser = auth.currentUser

    var name by remember { mutableStateOf("") }
    var status by remember { mutableStateOf("") }
    var email by remember { mutableStateOf("") }

    // Fetch data
    LaunchedEffect(Unit) {
        if (currentUser != null) {
            email = currentUser.email ?: ""
            firestore.collection("users").document(currentUser.uid).get()
                .addOnSuccessListener { doc ->
                    if (doc.exists()) {
                        name = doc.getString("name") ?: ""
                        status = doc.getString("status") ?: "Available"
                    }
                }
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("My Profile", color = TextWhite, fontWeight = FontWeight.Bold) },
                navigationIcon = {
                    IconButton(onClick = onBack) { Icon(Icons.Default.ArrowBack, contentDescription = "Back", tint = TextWhite) }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = PlayStationBlue)
            )
        },
        containerColor = DarkBackground
    ) { paddingValues ->
        Column(
            modifier = Modifier.fillMaxSize().padding(paddingValues).padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Avatar
            Box(modifier = Modifier.size(100.dp).clip(CircleShape).background(VibrantBlue), contentAlignment = Alignment.Center) {
                Text(text = name.take(1).uppercase(), fontSize = 40.sp, fontWeight = FontWeight.Bold, color = TextWhite)
            }
            Spacer(modifier = Modifier.height(32.dp))

            // Inputs
            OutlinedTextField(
                value = name, onValueChange = { name = it }, label = { Text("Display Name", color = TextGray) },
                shape = RoundedCornerShape(16.dp), colors = TextFieldDefaults.colors(focusedTextColor = TextWhite, unfocusedTextColor = TextWhite, focusedContainerColor = SurfaceGray, unfocusedContainerColor = SurfaceGray), modifier = Modifier.fillMaxWidth()
            )
            Spacer(modifier = Modifier.height(16.dp))
            OutlinedTextField(
                value = status, onValueChange = { status = it }, label = { Text("Status", color = TextGray) },
                shape = RoundedCornerShape(16.dp), colors = TextFieldDefaults.colors(focusedTextColor = TextWhite, unfocusedTextColor = TextWhite, focusedContainerColor = SurfaceGray, unfocusedContainerColor = SurfaceGray), modifier = Modifier.fillMaxWidth()
            )
            Spacer(modifier = Modifier.height(16.dp))
            Text("Email: $email", color = TextGray, fontSize = 14.sp)
            Spacer(modifier = Modifier.height(32.dp))

            // Save Button
            Button(
                onClick = {
                    currentUser?.let {
                        firestore.collection("users").document(it.uid).set(mapOf("name" to name, "status" to status), SetOptions.merge())
                            .addOnSuccessListener { Toast.makeText(context, "Saved!", Toast.LENGTH_SHORT).show() }
                    }
                },
                colors = ButtonDefaults.buttonColors(containerColor = VibrantBlue),
                modifier = Modifier.fillMaxWidth().height(50.dp),
                shape = RoundedCornerShape(50)
            ) { Text("Save Changes", color = TextWhite) }

            Spacer(modifier = Modifier.weight(1f))

            // DELETE ACCOUNT BUTTON
            OutlinedButton(
                onClick = {
                    currentUser?.delete()?.addOnSuccessListener {
                        Toast.makeText(context, "Account Deleted.", Toast.LENGTH_SHORT).show()
                        onLogout()
                    }?.addOnFailureListener {
                        Toast.makeText(context, "Login again to delete account.", Toast.LENGTH_LONG).show()
                    }
                },
                colors = ButtonDefaults.outlinedButtonColors(contentColor = Color.Red),
                border = BorderStroke(1.dp, Color.Red),
                modifier = Modifier.fillMaxWidth().height(50.dp),
                shape = RoundedCornerShape(50)
            ) { Text("Delete Account") }

            Spacer(modifier = Modifier.height(16.dp))

            // Log Out
            Button(
                onClick = { auth.signOut(); onLogout() },
                colors = ButtonDefaults.buttonColors(containerColor = SurfaceGray),
                modifier = Modifier.fillMaxWidth().height(50.dp),
                shape = RoundedCornerShape(50)
            ) { Text("Log Out", color = TextWhite) }
        }
    }
}