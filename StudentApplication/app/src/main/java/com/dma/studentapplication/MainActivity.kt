package com.dma.studentapplication

import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.Composable
import com.dma.studentapplication.ui.theme.StudentApplicationTheme
import com.dma.studentapplication.ui.topics.TopicsScreen

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            StudentApplicationTheme(dynamicColor = false) {
                StudentApplication()
            }
        }
    }
}

@Composable
fun StudentApplication() {
    val context = androidx.compose.ui.platform.LocalContext.current
    TopicsScreen(
        onTopicSelected = { topic ->
            Toast.makeText(context, "Selected: ${topic.displayName}", Toast.LENGTH_SHORT).show()
        }
    )
}
