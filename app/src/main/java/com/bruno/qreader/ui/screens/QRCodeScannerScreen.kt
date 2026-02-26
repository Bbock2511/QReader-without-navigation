package com.bruno.qreader.ui.screens

import androidx.camera.compose.CameraXViewfinder
import androidx.camera.core.Camera
import androidx.camera.core.CameraSelector
import androidx.camera.core.CameraState
import androidx.camera.core.ImageAnalysis
import androidx.camera.core.Preview
import androidx.camera.core.SurfaceRequest
import androidx.camera.lifecycle.ProcessCameraProvider
import androidx.camera.lifecycle.awaitInstance
import androidx.camera.mlkit.vision.MlKitAnalyzer
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonColors
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.bruno.qreader.R
import com.google.mlkit.vision.barcode.BarcodeScannerOptions
import com.google.mlkit.vision.barcode.BarcodeScanning
import com.google.mlkit.vision.barcode.common.Barcode

@Composable
fun QRCodeScannerScreen(onResult: (String) -> Unit) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current

    var camera by remember { mutableStateOf<Camera?>(null) }
    var flashOn by remember { mutableStateOf(false) }
    var isCameraReady by remember { mutableStateOf(false) }

    var surfaceRequest by remember { mutableStateOf<SurfaceRequest?>(null) }

    val options = BarcodeScannerOptions.Builder()
        .setBarcodeFormats(Barcode.FORMAT_QR_CODE)
        .build()

    val scanner = remember { BarcodeScanning.getClient(options) }

    LaunchedEffect(flashOn, camera) {
        camera?.cameraControl?.enableTorch(flashOn)
    }

    LaunchedEffect(lifecycleOwner, scanner) {
        val cameraProvider = ProcessCameraProvider.awaitInstance(context)

        val preview = Preview.Builder().build().apply {
            setSurfaceProvider { request -> surfaceRequest = request }
        }

        val cameraSelector = CameraSelector.DEFAULT_BACK_CAMERA

        val imageAnalysis = ImageAnalysis.Builder()
            .setBackpressureStrategy(ImageAnalysis.STRATEGY_KEEP_ONLY_LATEST)
            .build()
            .apply {
                setAnalyzer(
                    ContextCompat.getMainExecutor(context),
                    MlKitAnalyzer(
                        listOf(scanner),
                        ImageAnalysis.COORDINATE_SYSTEM_ORIGINAL,
                        ContextCompat.getMainExecutor(context)
                    ) { result ->
                        val codes = result.getValue(scanner)

                        if (!codes.isNullOrEmpty()) {
                            for (code in codes) {
                                code.rawValue?.let { value ->
                                    onResult(value)
                                    camera?.cameraControl?.enableTorch(false)
                                    cameraProvider.unbindAll()
                                }
                            }
                        }
                    }
                )
            }


        try {
            cameraProvider.unbindAll()
            camera = cameraProvider.bindToLifecycle(
                lifecycleOwner,
                cameraSelector,
                preview,
                imageAnalysis
            )

            camera!!.cameraInfo.cameraState.observe(lifecycleOwner) { state ->
                isCameraReady = when(state.type) {
                    CameraState.Type.OPENING, CameraState.Type.PENDING_OPEN -> false
                    CameraState.Type.OPEN -> true
                    CameraState.Type.CLOSED, CameraState.Type.CLOSING -> false
                }
                if (state.error != null) {
                    camera = cameraProvider.bindToLifecycle(
                        lifecycleOwner,
                        cameraSelector,
                        preview,
                        imageAnalysis
                    )
                }
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    if (surfaceRequest != null) {
        Box {
            CameraXViewfinder(
                surfaceRequest = surfaceRequest!!,
                modifier = Modifier.fillMaxSize()
            )
            if (isCameraReady) {
                Button(
                    onClick = { flashOn = !flashOn },
                    modifier = Modifier.align(Alignment.BottomCenter)
                        .safeDrawingPadding()
                        .padding(20.dp)
                        .size(70.dp),
                    colors = ButtonColors(
                        containerColor = Color.DarkGray,
                        contentColor = Color.White,
                        disabledContainerColor = Color.DarkGray,
                        disabledContentColor = Color.DarkGray,
                    ),
                    contentPadding = PaddingValues(0.dp)
                ) {
                    Icon(
                        painter = if (flashOn) painterResource(R.drawable.outline_flashlight_off_24) else painterResource(R.drawable.baseline_flashlight_on_24),
                        contentDescription = "Alternar flash",
                        modifier = Modifier.size(35.dp)
                    )
                }
            }
        }
    } else {
        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            CircularProgressIndicator()
        }
    }

}