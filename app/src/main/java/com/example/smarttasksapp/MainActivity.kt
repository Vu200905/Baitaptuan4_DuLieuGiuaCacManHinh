package com.example.smarttasksapp // Sửa lại cho đúng package của bạn

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.ui.Modifier

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            // Chủ đề của ứng dụng (mặc định)
            // Bạn có thể tùy chỉnh theme trong file ui/theme/Theme.kt
            Surface(
                modifier = Modifier.fillMaxSize(),
                color = MaterialTheme.colorScheme.background
            ) {
                // Gọi AppNavigation, đây là nơi chứa toàn bộ ứng dụng của chúng ta
                AppNavigation()
            }
        }
    }
}
