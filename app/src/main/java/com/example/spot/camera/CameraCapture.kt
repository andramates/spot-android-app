package com.example.spot.camera

import androidx.camera.core.*
import androidx.camera.lifecycle.ProcessCameraProvider
import androidx.camera.view.PreviewView
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import androidx.lifecycle.compose.LocalLifecycleOwner
import java.io.File

@Composable
fun CameraCapture(
    onImageFile: (File) -> Unit
) {

    RequirePermissions {

        val context = LocalContext.current
        val lifecycleOwner = LocalLifecycleOwner.current

        val executor = remember(context) {
            ContextCompat.getMainExecutor(context)
        }

        // Alegem camera din spate sau camera frontala
        var lensFacing by remember {
            mutableIntStateOf(CameraSelector.LENS_FACING_BACK)
        }

        var ready by remember { mutableStateOf(false) }
        var loading by remember { mutableStateOf(false) }
        var error by remember { mutableStateOf<String?>(null) }

        val previewView = remember(context) {
            PreviewView(context).apply {

                implementationMode =
                    PreviewView.ImplementationMode.COMPATIBLE

                scaleType = PreviewView.ScaleType.FIT_CENTER
            }
        }

        val preview = remember(lensFacing) {
            Preview.Builder().build()
        }

        val imageCapture = remember(lensFacing) {

            ImageCapture.Builder()
                .setCaptureMode(
                    ImageCapture.CAPTURE_MODE_MAXIMIZE_QUALITY
                )
                .build()
        }

        // Reconectam camera cand utilizatorul schimba camera
        DisposableEffect(lifecycleOwner, lensFacing) {

            ready = false
            error = null

            val future = ProcessCameraProvider.getInstance(context)

            var provider: ProcessCameraProvider? = null
            var disposed = false

            future.addListener({

                if (!disposed) {

                    try {

                        provider = future.get()

                        val selector = CameraSelector.Builder()
                            .requireLensFacing(lensFacing)
                            .build()

                        if (provider?.hasCamera(selector) != true) {

                            error = "This camera is unavailable"

                        } else {

                            preview.setSurfaceProvider(
                                previewView.surfaceProvider
                            )

                            provider?.bindToLifecycle(
                                lifecycleOwner,
                                selector,
                                preview,
                                imageCapture
                            )

                            ready = true
                        }

                    } catch (e: Exception) {

                        error = e.message ?: "Camera unavailable"
                    }
                }

            }, executor)

            onDispose {

                disposed = true
                provider?.unbind(preview, imageCapture)
            }
        }

        Column(
            modifier = Modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {

            Text(
                text = if (
                    lensFacing == CameraSelector.LENS_FACING_BACK
                ) {
                    "Back camera"
                } else {
                    "Front camera"
                },
                style = MaterialTheme.typography.bodyMedium
            )

            // Imaginea live este separata de text si butoane
            CameraPreview(
                previewView = previewView,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(300.dp)
                    .clip(RoundedCornerShape(16.dp))
            )

            // Schimbam camera frontala / spate
            OutlinedButton(

                enabled = !loading,

                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp),

                onClick = {

                    ready = false

                    lensFacing = if (
                        lensFacing == CameraSelector.LENS_FACING_BACK
                    ) {
                        CameraSelector.LENS_FACING_FRONT
                    } else {
                        CameraSelector.LENS_FACING_BACK
                    }
                }

            ) {
                Text("Switch Camera")
            }

            Button(

                enabled = ready && !loading,

                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp),

                onClick = {

                    loading = true
                    error = null

                    val file = File.createTempFile(
                        "spot_",
                        ".jpg",
                        context.cacheDir
                    )

                    val options =
                        ImageCapture.OutputFileOptions.Builder(
                            file
                        ).build()

                    imageCapture.takePicture(

                        options,
                        executor,

                        object : ImageCapture.OnImageSavedCallback {

                            override fun onImageSaved(
                                results: ImageCapture.OutputFileResults
                            ) {

                                loading = false
                                onImageFile(file)
                            }

                            override fun onError(
                                exception: ImageCaptureException
                            ) {

                                file.delete()
                                loading = false
                                error = exception.message
                            }
                        }
                    )
                }

            ) {

                Text(
                    if (loading) "Taking photo..."
                    else "Take Photo"
                )
            }

            error?.let {

                Text(
                    it,
                    color = MaterialTheme.colorScheme.error
                )
            }
        }
    }
}
