package com.example.webviewgrandcamerapermissionissue

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.webviewgrandcamerapermissionissue.ui.theme.WebViewGrandCameraPermissionIssueTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            WebViewGrandCameraPermissionIssueTheme {
                Scaffold(modifier = Modifier.fillMaxSize()) { innerPadding ->
                    MainScreen(
                        modifier = Modifier.padding(innerPadding),
                        onTestBugClick = {
                            // Launch WebView test activity
                            startActivity(Intent(this, WebViewTestActivity::class.java))
                        },
                        onSapBarcodeClick = {
                            // Launch SAP Barcode Scanner activity
                            startActivity(Intent(this, SapBarcodeActivity::class.java))
                        }
                    )
                }
            }
        }
    }
}

@Composable
fun MainScreen(modifier: Modifier = Modifier, onTestBugClick: () -> Unit, onSapBarcodeClick: () -> Unit) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(24.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = "WebView Permissions API Bug Demo",
            style = MaterialTheme.typography.headlineMedium,
            textAlign = TextAlign.Center
        )

        Spacer(modifier = Modifier.height(16.dp))

        Text(
            text = "This app demonstrates a bug in Android WebView where " +
                    "navigator.permissions.query() returns incorrect state after " +
                    "granting camera permission.",
            style = MaterialTheme.typography.bodyMedium,
            textAlign = TextAlign.Center
        )

        Spacer(modifier = Modifier.height(32.dp))

        Button(onClick = onTestBugClick) {
            Text("Test WebView Permissions Bug")
        }

        Spacer(modifier = Modifier.height(16.dp))

        Button(onClick = onSapBarcodeClick) {
            Text("Open SAP UI5 Barcode Scanner")
        }

        Spacer(modifier = Modifier.height(16.dp))

        Text(
            text = "Expected: After granting permission, state should be 'granted'\n" +
                    "Actual: State remains 'prompt' (BUG)",
            style = MaterialTheme.typography.bodySmall,
            textAlign = TextAlign.Center,
            color = MaterialTheme.colorScheme.error
        )
    }
}
