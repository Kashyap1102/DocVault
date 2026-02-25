package com.example.docvault.ui.permissions

import android.Manifest
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.runtime.*

@Composable
fun rememberCameraPermissionState(
    onPermissionGranted: () -> Unit,
    onPermissionDenied: () -> Unit
): () -> Unit {

    val launcher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) onPermissionGranted()
        else onPermissionDenied()
    }

    return {
        launcher.launch(Manifest.permission.CAMERA)
    }
}
@Composable
fun rememberNotificationPermissionState(
    onPermissionGranted: () -> Unit,
    onPermissionDenied: () -> Unit
): () -> Unit {

    if (Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU) {
        // Permission not required
        onPermissionGranted()
        return {}
    }

    val launcher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) onPermissionGranted()
        else onPermissionDenied()
    }

    return {
        launcher.launch(Manifest.permission.POST_NOTIFICATIONS)
    }
}
