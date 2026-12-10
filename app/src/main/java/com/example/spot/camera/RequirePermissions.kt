package com.example.spot.camera

import android.Manifest
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp
import com.google.accompanist.permissions.*

@OptIn(ExperimentalPermissionsApi::class)
@Composable
fun RequirePermissions(
    content: @Composable () -> Unit
) {

    val permission = rememberPermissionState(
        Manifest.permission.CAMERA
    )

    if (permission.status.isGranted) {

        content()

    } else {

        Column(
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {

            Text("Camera permission is required.")

            Button(
                onClick = {
                    permission.launchPermissionRequest()
                }
            ) {
                Text("Allow Camera")
            }
        }
    }
}
