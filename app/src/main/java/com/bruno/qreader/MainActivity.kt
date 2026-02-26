package com.bruno.qreader

import android.Manifest
import android.content.pm.PackageManager
import android.os.Bundle
import android.util.Log
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.tooling.preview.Preview
import androidx.core.content.ContextCompat
import com.bruno.qreader.ui.screens.QRCodeScannerScreen
import com.bruno.qreader.ui.screens.QRReadedScreen
import com.bruno.qreader.ui.theme.QReaderTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            QReaderTheme {
                Scaffold(modifier = Modifier.fillMaxSize()) { innerPadding ->
                    Content(
                        modifier = Modifier.padding(innerPadding)
                    )
                }
            }
        }
    }
}

@Composable
fun Content(modifier: Modifier = Modifier) {
    val context = LocalContext.current
    val permission = Manifest.permission.CAMERA
    val granted = remember { mutableStateOf(false) }
    val scanned = remember { mutableStateOf(false) }
    var link by remember { mutableStateOf<String?>(null) }

    val launcher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { isGranted ->
        if (isGranted) {
            granted.value = true
        } else {
            Toast.makeText(context, "Para usar é necessário permitir utilização da câmera", Toast.LENGTH_SHORT).show()
        }
    }

    LaunchedEffect(Unit) {
        val permissionCheck = ContextCompat.checkSelfPermission(context, permission)

        if (permissionCheck != PackageManager.PERMISSION_GRANTED) {
            launcher.launch(permission)
        } else {
            granted.value = true
        }
    }

    fun onQrReaded(linked: String) {
        scanned.value = true
        link = linked
    }

    fun onBackPress() {
        scanned.value = false
        link = null
    }

    if (granted.value && !scanned.value && link == null) {
        QRCodeScannerScreen { result -> onQrReaded(result) }
    }
    else if (link != null) {
        QRReadedScreen(link!!) { onBackPress() }
    }
    else {
        Box(
            modifier = Modifier.fillMaxSize().background(Color.White)
        )
    }
}

@Preview(showBackground = true)
@Composable
fun GreetingPreview() {
    QReaderTheme {
        Content()
    }
}