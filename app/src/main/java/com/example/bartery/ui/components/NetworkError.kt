package com.example.bartery.ui.components

import android.util.Log
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CloudOff
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.bartery.ui.theme.BarteryGreen
import com.example.bartery.ui.theme.BarteryTextMuted
import com.example.bartery.ui.theme.BarteryTextPrimary

private const val TAG = "NetworkError"

/**
 * Reusable composable for displaying network error with a beautiful icon
 * Detailed error messages are logged but not shown to users
 */
@Composable
fun NetworkError(
    message: String? = null,
    onRetry: (() -> Unit)? = null,
    modifier: Modifier = Modifier,
) {
    // Log the detailed error for debugging
    if (message != null) {
        Log.e(TAG, "Network error: $message")
    }
    
    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(32.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
    ) {
        // Beautiful cloud off icon for network error
        Icon(
            imageVector = Icons.Default.CloudOff,
            contentDescription = "Network error",
            modifier = Modifier.size(80.dp),
            tint = BarteryGreen.copy(alpha = 0.7f),
        )
        
        Spacer(modifier = Modifier.height(16.dp))
        
        Text(
            text = "Ошибка сети",
            style = MaterialTheme.typography.headlineSmall.copy(
                fontSize = 20.sp,
                fontWeight = FontWeight.SemiBold,
            ),
            color = BarteryTextPrimary,
            textAlign = TextAlign.Center,
        )
        
        Spacer(modifier = Modifier.height(8.dp))
        
        Text(
            text = "Проверьте подключение к интернету и попробуйте снова",
            style = MaterialTheme.typography.bodyMedium,
            color = BarteryTextMuted,
            textAlign = TextAlign.Center,
        )
        
        if (onRetry != null) {
            Spacer(modifier = Modifier.height(24.dp))
            
            Button(
                onClick = onRetry,
                colors = ButtonDefaults.buttonColors(
                    containerColor = BarteryGreen,
                ),
            ) {
                Icon(
                    imageVector = Icons.Default.Refresh,
                    contentDescription = "Retry",
                    modifier = Modifier.size(18.dp),
                )
                Spacer(modifier = Modifier.size(ButtonDefaults.IconSpacing))
                Text("Попробовать снова")
            }
        }
    }
}

/**
 * Compact version for inline error display
 * Detailed error messages are logged but not shown to users
 */
@Composable
fun NetworkErrorCompact(
    message: String? = null,
    onRetry: (() -> Unit)? = null,
    modifier: Modifier = Modifier,
) {
    // Log the detailed error for debugging
    if (message != null) {
        Log.e(TAG, "Network error (compact): $message")
    }
    
    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
    ) {
        Icon(
            imageVector = Icons.Default.CloudOff,
            contentDescription = "Network error",
            modifier = Modifier.size(48.dp),
            tint = BarteryTextMuted,
        )
        
        Spacer(modifier = Modifier.height(8.dp))
        
        Text(
            text = "Ошибка загрузки",
            style = MaterialTheme.typography.bodyMedium,
            color = BarteryTextMuted,
            textAlign = TextAlign.Center,
        )
        
        if (onRetry != null) {
            Spacer(modifier = Modifier.height(12.dp))
            
            Button(
                onClick = onRetry,
                colors = ButtonDefaults.buttonColors(
                    containerColor = BarteryGreen,
                ),
            ) {
                Icon(
                    imageVector = Icons.Default.Refresh,
                    contentDescription = "Retry",
                    modifier = Modifier.size(16.dp),
                )
                Spacer(modifier = Modifier.size(ButtonDefaults.IconSpacing))
                Text("Обновить")
            }
        }
    }
}
