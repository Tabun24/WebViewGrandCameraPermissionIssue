package com.example.webviewgrandcamerapermissionissue

import android.Manifest
import android.annotation.SuppressLint
import android.content.pm.PackageManager
import android.os.Bundle
import android.webkit.PermissionRequest
import android.webkit.WebChromeClient
import android.webkit.WebView
import android.webkit.WebViewClient
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.viewinterop.AndroidView

/**
 * WebView Activity that demonstrates the Permissions API bug.
 *
 * BUG: After granting camera permission via request.grant(), the JavaScript
 * navigator.permissions.query() still returns state: 'prompt' instead of 'granted'.
 */
class WebViewTestActivity : ComponentActivity() {

    private var permissionRequest: PermissionRequest? = null

    private val permissionResultLauncher = registerForActivityResult(
        ActivityResultContracts.RequestMultiplePermissions(),
    ) { permissions ->
        val grantedPermissions = permissions.filterValues { it }.keys
        if (grantedPermissions.isNotEmpty()) {
            permissionRequest?.let {
                // Grant the WebView permission
                it.grant(it.resources)
                // BUG: At this point, JavaScript's navigator.permissions.query()
                // will still return state: 'prompt' instead of 'granted'
            }
        } else {
            permissionRequest?.deny()
        }
        permissionRequest = null
    }

    @SuppressLint("SetJavaScriptEnabled")
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        setContent {
            WebViewScreen()
        }
    }

    @Composable
    fun WebViewScreen() {
        AndroidView(
            modifier = Modifier.fillMaxSize(),
            factory = { context ->
                WebView(context).apply {
                    settings.javaScriptEnabled = true
                    settings.domStorageEnabled = true
                    settings.mediaPlaybackRequiresUserGesture = false

                    webViewClient = WebViewClient()

                    webChromeClient = object : WebChromeClient() {
                        override fun onPermissionRequest(request: PermissionRequest) {
                            val permissions = request.resources?.mapNotNull {
                                when (it) {
                                    PermissionRequest.RESOURCE_VIDEO_CAPTURE -> Manifest.permission.CAMERA
                                    PermissionRequest.RESOURCE_AUDIO_CAPTURE -> Manifest.permission.RECORD_AUDIO
                                    else -> null
                                }
                            }.orEmpty()

                            val permissionsToRequest = permissions.filter {
                                this@WebViewTestActivity.checkSelfPermission(it) !=
                                        PackageManager.PERMISSION_GRANTED
                            }

                            if (permissionsToRequest.isNotEmpty()) {
                                this@WebViewTestActivity.permissionRequest = request
                                permissionResultLauncher.launch(permissionsToRequest.toTypedArray())
                            } else {
                                // Permission already granted at Android level
                                request.grant(request.resources)
                            }
                        }
                    }

                    // Load the test page from assets
                    loadUrl("file:///android_asset/webview-permissions-bug-test.html")
                }
            }
        )
    }
}
