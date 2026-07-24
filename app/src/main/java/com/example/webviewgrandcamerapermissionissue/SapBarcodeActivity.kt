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
 * Activity to demonstrate SAP UI5 Barcode Scanner in WebView with camera permission handling.
 */
class SapBarcodeActivity : ComponentActivity() {

    private var permissionRequest: PermissionRequest? = null

    private val permissionResultLauncher = registerForActivityResult(
        ActivityResultContracts.RequestMultiplePermissions(),
    ) { permissions ->
        val grantedPermissions = permissions.filterValues { it }.keys
        if (grantedPermissions.isNotEmpty()) {
            permissionRequest?.let {
                // Grant the WebView permission
                it.grant(it.resources)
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
            SapBarcodeWebView()
        }
    }

    @Composable
    fun SapBarcodeWebView() {
        AndroidView(
            modifier = Modifier.fillMaxSize(),
            factory = { context ->
                WebView(context).apply {
                    settings.javaScriptEnabled = true
                    settings.domStorageEnabled = true
                    settings.mediaPlaybackRequiresUserGesture = false
                    settings.allowFileAccess = true
                    settings.allowContentAccess = true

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
                                this@SapBarcodeActivity.checkSelfPermission(it) !=
                                        PackageManager.PERMISSION_GRANTED
                            }

                            if (permissionsToRequest.isNotEmpty()) {
                                this@SapBarcodeActivity.permissionRequest = request
                                permissionResultLauncher.launch(permissionsToRequest.toTypedArray())
                            } else {
                                // Permission already granted at Android level
                                request.grant(request.resources)
                            }
                        }
                    }

                    // Load SAP UI5 Barcode Scanner demo
                    loadUrl("https://sapui5.hana.ondemand.com/sdk/resources/sap/ui/documentation/sdk/index.html?sap-ui-xx-sample-id=sap.ndc.sample.BarcodeScannerButton&sap-ui-xx-sample-lib=sap.ndc&sap-ui-xx-sample-origin=.&sap-ui-xx-dk-origin=https://sapui5.hana.ondemand.com?sap-locale=en&sap-theme=")
                }
            }
        )
    }
}
