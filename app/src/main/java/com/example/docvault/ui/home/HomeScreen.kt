package com.example.docvault.ui.home

import androidx.compose.material3.*
import androidx.compose.runtime.*
import com.example.docvault.ui.permissions.rememberCameraPermissionState

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(
    onScanAllowed: () -> Unit
) {
    val requestCameraPermission = rememberCameraPermissionState(
        onPermissionGranted = {
            onScanAllowed() // launch ML Kit scanner
        },
        onPermissionDenied = {
            // show snackbar / toast
        }
    )

    Scaffold(
        topBar = {
            TopAppBar(title = { Text("DocVault") })
        }
    ) { padding ->
        Button(
            onClick = { requestCameraPermission() }
        ) {
            Text("Scan Document")
        }
    }
}
