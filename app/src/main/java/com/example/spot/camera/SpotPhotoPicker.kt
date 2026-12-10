package com.example.spot.camera

import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.ImageDecoder
import android.os.Build
import android.net.Uri
import android.content.Context
import android.widget.Toast
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File

// Citim fotografia fara sa incarcam inutil memoria
private fun readPhoto(
    context: Context,
    uri: Uri
): Bitmap {

    if (Build.VERSION.SDK_INT >= 28) {

        val source = ImageDecoder.createSource(
            context.contentResolver,
            uri
        )

        return ImageDecoder.decodeBitmap(source) { decoder, info, _ ->

            decoder.allocator = ImageDecoder.ALLOCATOR_SOFTWARE

            val width = info.size.width
            val height = info.size.height

            val scale = minOf(
                1f,
                2048f / maxOf(width, height)
            )

            decoder.setTargetSize(
                (width * scale).toInt().coerceAtLeast(1),
                (height * scale).toInt().coerceAtLeast(1)
            )
        }
    }

    val bounds = BitmapFactory.Options().apply {
        inJustDecodeBounds = true
    }

    context.contentResolver.openInputStream(uri)?.use {
        BitmapFactory.decodeStream(it, null, bounds)
    }

    var sample = 1

    while (
        maxOf(bounds.outWidth, bounds.outHeight) / sample > 2048
    ) {
        sample *= 2
    }

    val options = BitmapFactory.Options().apply {
        inSampleSize = sample
    }

    return context.contentResolver.openInputStream(uri)?.use {
        BitmapFactory.decodeStream(it, null, options)
    } ?: error("Cannot read photo")
}

@Composable
fun SpotPhotoPicker(
    photo: Bitmap?,
    enabled: Boolean,
    onPhoto: (Bitmap) -> Unit
) {

    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    var showCamera by remember { mutableStateOf(false) }
    var loading by remember { mutableStateOf(false) }

    fun loadPhoto(uri: Uri, temporaryFile: File? = null) {

        loading = true

        scope.launch {

            try {

                val bitmap = withContext(Dispatchers.IO) {
                    readPhoto(context, uri)
                }

                onPhoto(bitmap)

            } catch (e: CancellationException) {

                throw e

            } catch (e: Exception) {

                Toast.makeText(
                    context,
                    "Cannot load photo",
                    Toast.LENGTH_SHORT
                ).show()

            } finally {

                temporaryFile?.delete()
                loading = false
            }
        }
    }

    Text(
        "Spot photo",
        style = MaterialTheme.typography.titleMedium
    )

    // Afisam fotografia selectata
    photo?.let {

        Image(
            bitmap = it.asImageBitmap(),
            contentDescription = "Spot photo",
            contentScale = ContentScale.Crop,
            modifier = Modifier
                .fillMaxWidth()
                .height(220.dp)
                .clip(RoundedCornerShape(12.dp))
        )
    }

    OutlinedButton(

        enabled = enabled && !loading,

        modifier = Modifier.fillMaxWidth(),

        onClick = {
            showCamera = true
        }

    ) {

        Text(
            if (photo == null) "Take Photo"
            else "Change Photo"
        )
    }

    GallerySelect(
        enabled = enabled && !loading,
        onImageUri = { uri ->
            loadPhoto(uri)
        }
    )

    if (loading) {

        LinearProgressIndicator(
            modifier = Modifier.fillMaxWidth()
        )
    }

    if (showCamera) {

        Dialog(
            properties = DialogProperties(
                usePlatformDefaultWidth = false
            ),
            onDismissRequest = {
                showCamera = false
            }
        ) {

            Surface(
                shape = RoundedCornerShape(24.dp),
                modifier = Modifier
                    .fillMaxWidth(0.94f)
                    .heightIn(max = 680.dp)
            ) {

                Column(
                    modifier = Modifier
                        .verticalScroll(rememberScrollState())
                        .padding(20.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {

                    Text(
                        "Camera",
                        style = MaterialTheme.typography.titleLarge
                    )

                    CameraCapture(
                        onImageFile = { file ->

                            if (showCamera) {

                                showCamera = false

                                loadPhoto(
                                    Uri.fromFile(file),
                                    file
                                )

                            } else {

                                file.delete()
                            }
                        }
                    )

                    OutlinedButton(
                        onClick = {
                            showCamera = false
                        },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text("Cancel")
                    }
                }
            }
        }
    }
}
