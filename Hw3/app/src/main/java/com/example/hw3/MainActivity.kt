package com.example.hw3

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.hw3.ui.theme.Hw3Theme

class MainActivity : ComponentActivity() {

    private var receivedText by mutableStateOf("")

    private val startForResult = registerForActivityResult(
        ActivityResultContracts.StartActivityForResult()
    ) { result ->
        if (result.resultCode == RESULT_OK) {
            val data = result.data
            val reply = data?.getStringExtra("REPLY_TEXT")
            if (!reply.isNullOrEmpty()) {
                receivedText = reply
            }
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            Hw3Theme {
                Scaffold(modifier = Modifier.fillMaxSize()) { innerPadding ->
                    MainScreen(
                        receivedText = receivedText,
                        onNavigateToSec = { messageText ->
                            val intent = Intent(this, SecActivity::class.java).apply {
                                putExtra("MESSAGE_TEXT", messageText)
                            }
                            startForResult.launch(intent)
                        },
                        modifier = Modifier.padding(innerPadding)
                    )
                }
            }
        }
    }
}

@Composable
fun MainScreen(
    receivedText: String,
    onNavigateToSec: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    var messageText by remember { mutableStateOf("This is the text string from the page one") }

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Spacer(modifier = Modifier.height(16.dp))
        Text(
            text = "第一頁",
            fontSize = 20.sp,
            style = MaterialTheme.typography.titleLarge
        )
        Spacer(modifier = Modifier.height(32.dp))
        
        OutlinedTextField(
            value = messageText,
            onValueChange = { messageText = it },
            label = { Text("請輸入要傳送到第二頁的文字") },
            modifier = Modifier.fillMaxWidth(),
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Text)
        )
        
        Spacer(modifier = Modifier.height(24.dp))
        
        Button(
            onClick = { onNavigateToSec(messageText) },
            colors = ButtonDefaults.buttonColors(
                containerColor = MaterialTheme.colorScheme.primary
            )
        ) {
            Text("切換到第二頁")
        }
        
        Spacer(modifier = Modifier.height(32.dp))
        
        Text(
            text = "從第二頁收到的文字：",
            modifier = Modifier.fillMaxWidth(),
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        
        Spacer(modifier = Modifier.height(8.dp))
        
        Text(
            text = receivedText,
            modifier = Modifier.fillMaxWidth(),
            fontSize = 16.sp
        )
    }
}

@Preview(showBackground = true)
@Composable
fun MainScreenPreview() {
    Hw3Theme {
        MainScreen(
            receivedText = "Hello I have received your message",
            onNavigateToSec = {}
        )
    }
}
