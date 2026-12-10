package com.example.spot.camera

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier

@Composable
fun GallerySelect(
    enabled: Boolean,
    onImageUri: (Uri) -> Unit
) {

    val launcher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri ->

        if (uri != null) {
            onImageUri(uri)
        }
    }

    OutlinedButton(

        enabled = enabled,

        modifier = Modifier.fillMaxWidth(),

        onClick = {
            launcher.launch("image/*")
        }

    ) {
        Text("Choose from Gallery")
    }
}
