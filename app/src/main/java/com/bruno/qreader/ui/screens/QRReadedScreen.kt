package com.bruno.qreader.ui.screens

import android.content.ClipData
import android.content.Intent
import android.graphics.Bitmap
import android.net.http.SslError
import android.util.Log
import android.view.ViewGroup
import android.webkit.SslErrorHandler
import android.webkit.WebResourceError
import android.webkit.WebResourceRequest
import android.webkit.WebView
import android.webkit.WebViewClient
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonColors
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.ClipEntry
import androidx.compose.ui.platform.LocalClipboard
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.net.toUri
import com.bruno.qreader.R
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

@Composable
fun QRReadedScreen(link: String?, onBackPress: () -> Unit) {
    val context = LocalContext.current
    val clipboardManager = LocalClipboard.current

    val scope = rememberCoroutineScope()

    var isLoading by remember { mutableStateOf(true) }
    var hasError by remember { mutableStateOf(false) }
    val currentLink by rememberUpdatedState(link ?: "https://www.google.com")

    var allowWebViewCreation by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) {
        delay(150)
        allowWebViewCreation = true
    }

    suspend fun copyToClipboard() {
        val clipData = ClipData.newPlainText("link", link)
        val clipEntry = ClipEntry(clipData)
        clipboardManager.setClipEntry(clipEntry = clipEntry)
    }

    BackHandler {
        onBackPress()
    }

    Box(
        Modifier.fillMaxSize().safeDrawingPadding(),
        contentAlignment = Alignment.TopCenter
    ) {
        Column (
            modifier = Modifier.fillMaxSize(),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Button(
                onClick = { onBackPress() },
                modifier = Modifier.align(Alignment.Start)
                    .padding(horizontal = 10.dp, vertical = 5.dp),
            ) {
                Icon(
                    Icons.AutoMirrored.Filled.ArrowBack,
                    contentDescription = "Voltar",
                    modifier = Modifier.size(24.dp))
            }
            Card(
                modifier = Modifier
                    .fillMaxWidth(0.98f)
                    .height(50.dp),
                elevation = CardDefaults.cardElevation(defaultElevation = 6.dp),
                ) {
                Row(
                    modifier = Modifier.fillMaxSize(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = link!!,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier
                            .padding(horizontal = 10.dp)
                            .fillMaxWidth(0.8f),
                        fontSize = 16.sp,
                    )
                    Button(
                        onClick = {
                            scope.launch {
                                copyToClipboard()
                            }
                        },
                        colors = ButtonColors(
                            containerColor = Color.Transparent,
                            contentColor = Color.Gray,
                            disabledContainerColor = Color.LightGray,
                            disabledContentColor = Color.DarkGray
                        ),
                        modifier = Modifier.fillMaxHeight(),
                        elevation = ButtonDefaults.buttonElevation(defaultElevation = 1.dp),
                        shape = RoundedCornerShape(
                            topStart = 0.dp,
                            topEnd = 12.dp,
                            bottomEnd = 12.dp
                        )
                    ) {
                        Icon(
                            painter = painterResource(R.drawable.baseline_file_copy_24),
                            contentDescription = "Copiar"
                        )
                    }
                }
            }

            Row (horizontalArrangement = Arrangement.SpaceEvenly, modifier = Modifier.fillMaxWidth().padding(top = 5.dp)) {
                Column (horizontalAlignment = Alignment.CenterHorizontally) {
                    Button(
                        onClick = {
                            val openBrowserIntent: Intent = Intent().apply {
                                action = Intent.ACTION_VIEW
                                data = currentLink.toUri()
                            }

                            context.startActivity(openBrowserIntent)
                        }
                    ) {
                        Column {
                            Icon(
                                painter = painterResource(R.drawable.baseline_language_24),
                                contentDescription = "Abrir no navegador"
                            )
                        }
                    }
                    Text("Abrir no navegador", textAlign = TextAlign.Center)
                }
                Column (horizontalAlignment = Alignment.CenterHorizontally) {
                    Button(
                        onClick = {
                            val shareIntent: Intent = Intent().apply {
                                action = Intent.ACTION_SEND
                                putExtra(Intent.EXTRA_TEXT, currentLink)
                                type = "text/plain"
                            }

                            val shareLink = Intent.createChooser(shareIntent, "Compartilhar Link")
                            context.startActivity(shareLink)
                        }
                    ) {
                        Icon(
                            Icons.Default.Share,
                            contentDescription = "Compartilhar"
                        )
                    }
                    Text("Compartilhar", textAlign = TextAlign.Center)
                }
            }
            Box(modifier = Modifier.weight(1f).fillMaxWidth()) {

                if (!allowWebViewCreation) {
                    // Durante os primeiros 150ms, mostramos o Loading. A tela NÃO vai congelar.
                    Box(Modifier.fillMaxSize(), Alignment.Center) { CircularProgressIndicator() }
                } else {
                    AndroidView(
                        modifier = Modifier.fillMaxSize().alpha(if (isLoading || hasError) 0f else 1f).padding(top = 10.dp),
                        factory = { context ->
                            WebView(context).apply {
                                layoutParams = ViewGroup.LayoutParams(
                                    ViewGroup.LayoutParams.MATCH_PARENT,
                                    ViewGroup.LayoutParams.MATCH_PARENT
                                )
                                settings.javaScriptEnabled = true
                                settings.loadWithOverviewMode = true
                                settings.useWideViewPort = true
                                settings.setSupportZoom(true)

                                settings.domStorageEnabled = true
                                settings.mediaPlaybackRequiresUserGesture = false
                                settings.mixedContentMode = android.webkit.WebSettings.MIXED_CONTENT_COMPATIBILITY_MODE

                                settings.allowFileAccess = false
                                settings.allowContentAccess = false

                                webViewClient = object : WebViewClient() {
                                    override fun onPageStarted(view: WebView?, url: String?, favicon: Bitmap?) {
                                        isLoading = true
                                        hasError = false
                                        super.onPageStarted(view, url, favicon)
                                    }

                                    override fun onPageFinished(view: WebView?, url: String?) {
                                        isLoading = false
                                        super.onPageFinished(view, url)
                                    }

                                    override fun onReceivedError(
                                        view: WebView?,
                                        request: WebResourceRequest?,
                                        error: WebResourceError?
                                    ) {
                                        hasError = true
                                        isLoading = false
                                        Log.e("QReader Error", "Código: ${error?.errorCode} | Motivo: ${error?.description}")
                                        super.onReceivedError(view, request, error)
                                    }
                                    override fun onReceivedSslError(view: WebView?, handler: SslErrorHandler?, error: SslError?) {
                                        handler?.cancel()
                                        hasError = true; isLoading = false
                                    }
                                    override fun shouldOverrideUrlLoading(view: WebView?, request: WebResourceRequest?): Boolean {
                                        val urlCarregada = request?.url.toString()
                                        return !(urlCarregada.startsWith("http://") || urlCarregada.startsWith("https://"))
                                    }
                                }
                            }
                        },
                        update = {
                            it.loadUrl(currentLink)
                        }
                    )
                }

                if (isLoading && !hasError) {
                    CircularProgressIndicator(
                        modifier = Modifier.align(Alignment.Center)
                    )
                }

                if (hasError) {
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(MaterialTheme.colorScheme.background),
                        verticalArrangement = Arrangement.Center,
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Icon(
                            Icons.Default.Warning,
                            contentDescription = "Erro",
                            modifier = Modifier.size(64.dp),
                            tint = MaterialTheme.colorScheme.error
                        )
                        Spacer(modifier = Modifier.height(16.dp))
                        Text(
                            text = "Não foi possível carregar a página",
                            fontSize = 18.sp,
                            color = MaterialTheme.colorScheme.onBackground
                        )
                        Text(
                            text = "O link pode estar quebrado ou você está offline.",
                            color = Color.Gray,
                            textAlign = TextAlign.Center,
                            modifier = Modifier.padding(horizontal = 32.dp, vertical = 8.dp)
                        )
                    }
                }
            }
        }
    }
}