package com.example.bluechat

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Done
import androidx.compose.material.icons.filled.DoneAll
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.bluechat.ui.theme.VibrantBlue
import com.example.bluechat.ui.theme.SurfaceGray
import com.example.bluechat.ui.theme.TextWhite
import com.example.bluechat.ui.theme.TextGray
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun MessageBubble(
    messageText: String,
    isMe: Boolean,
    timestamp: Long,
    isRead: Boolean
) {
    // 1. Format the Time (e.g., "10:30 AM")
    val formattedTime = try {
        val sdf = SimpleDateFormat("h:mm a", Locale.getDefault())
        sdf.format(Date(timestamp))
    } catch (e: Exception) { "" }

    val bubbleColor = if (isMe) VibrantBlue else SurfaceGray
    val bubbleShape = if (isMe) {
        RoundedCornerShape(topStart = 20.dp, topEnd = 20.dp, bottomStart = 20.dp, bottomEnd = 4.dp)
    } else {
        RoundedCornerShape(topStart = 20.dp, topEnd = 20.dp, bottomEnd = 20.dp, bottomStart = 4.dp)
    }

    Surface(
        color = bubbleColor,
        shape = bubbleShape,
        modifier = Modifier.padding(vertical = 4.dp, horizontal = 8.dp)
    ) {
        Column(
            modifier = Modifier.padding(12.dp),
            horizontalAlignment = Alignment.End // Align time to the right inside the bubble
        ) {
            // The Message Text
            Text(
                text = messageText,
                color = TextWhite,
                fontSize = 16.sp,
                modifier = Modifier.align(Alignment.Start) // Text stays left-aligned
            )

            Spacer(modifier = Modifier.height(4.dp))

            // The Metadata Row (Time + Ticks)
            Row(verticalAlignment = Alignment.CenterVertically) {
                // Time
                Text(
                    text = formattedTime,
                    color = if (isMe) Color.LightGray else TextGray,
                    fontSize = 10.sp
                )

                // Read Receipt (Only if sent by ME)
                if (isMe) {
                    Spacer(modifier = Modifier.width(4.dp))
                    Icon(
                        // If read -> Double Tick. If sent -> Single Tick.
                        imageVector = if (isRead) Icons.Default.DoneAll else Icons.Default.Done,
                        contentDescription = "Read Status",
                        // If read -> Cyan/Blue. If sent -> Gray.
                        tint = if (isRead) Color(0xFF00E5FF) else Color.LightGray,
                        modifier = Modifier.size(14.dp)
                    )
                }
            }
        }
    }
}