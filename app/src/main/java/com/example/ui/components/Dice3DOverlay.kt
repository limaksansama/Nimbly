package com.example.ui.components

import android.annotation.SuppressLint
import android.content.Context
import android.graphics.Color as AndroidColor
import android.os.Handler
import android.os.Looper
import android.view.MotionEvent
import android.view.View
import android.view.ViewGroup
import android.webkit.JavascriptInterface
import android.webkit.WebResourceRequest
import android.webkit.WebResourceResponse
import android.webkit.WebSettings
import android.webkit.WebView
import android.webkit.WebViewClient
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.compose.ui.zIndex
import com.example.ui.theme.FolioButtonShape
import com.example.ui.theme.LocalFolioPalette
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import kotlinx.coroutines.withTimeoutOrNull
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.intOrNull
import kotlinx.serialization.json.jsonArray
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive
import org.json.JSONObject
import java.io.IOException
import java.util.UUID

private val HEX_COLOR_REGEX = Regex("^#[0-9a-fA-F]{6}$")

private fun sanitizeHexColor(hex: String): String =
    if (HEX_COLOR_REGEX.matches(hex)) hex else "#9e2f1c"

private const val APP_HOST = "appassets.androidplatform.net"
private const val DICE_PAGE_URL = "https://$APP_HOST/assets/dice3d.html"

@Stable
class Dice3DController(
    private val scope: CoroutineScope
) {
    private val mainHandler = Handler(Looper.getMainLooper())

    var overlayVisible by mutableStateOf(false)
        private set

    var isRolling by mutableStateOf(false)
        private set

    var engineFailed by mutableStateOf(false)
        private set

    private var webView: WebView? = null
    private var pageLoaded = false
    private var pendingDeferred: CompletableDeferred<Map<Int, MutableList<Int>>?>? = null
    private var pendingRollId: String? = null
    private var autoHideJob: Job? = null
    private var currentThemeHex: String = "#9e2f1c"

    fun attachWebView(wv: WebView) {
        webView = wv
    }

    fun detachWebView() {
        cancelActiveThrow()
        webView = null
        pageLoaded = false
    }

    fun updateThemeColor(hex: String) {
        val safeHex = sanitizeHexColor(hex)
        currentThemeHex = safeHex
        mainHandler.post {
            if (pageLoaded) {
                val quoted = JSONObject.quote(safeHex)
                webView?.evaluateJavascript("window.AndroidDiceBridge && window.AndroidDiceBridge.setThemeColor($quoted);", null)
            }
        }
    }

    fun dismiss() {
        autoHideJob?.cancel()
        // If still waiting on physics, resolve null immediately so fallback random produces result
        if (isRolling) {
            pendingRollId = null
            pendingDeferred?.complete(null)
            pendingDeferred = null
            isRolling = false
        }
        overlayVisible = false
        mainHandler.post {
            if (pageLoaded) {
                webView?.evaluateJavascript("window.AndroidDiceBridge && window.AndroidDiceBridge.clearDice();", null)
            }
        }
    }

    fun cancelActiveThrow() {
        autoHideJob?.cancel()
        pendingRollId = null
        pendingDeferred?.complete(null)
        pendingDeferred = null
        isRolling = false
        overlayVisible = false
    }

    suspend fun roll3d(notations: List<String>, themeHex: String): Map<Int, MutableList<Int>>? {
        if (notations.isEmpty() || engineFailed) return null
        val wv = webView ?: return null

        val safeHex = sanitizeHexColor(themeHex)
        currentThemeHex = safeHex
        autoHideJob?.cancel()
        pendingDeferred?.complete(null)

        val rollId = UUID.randomUUID().toString()
        val deferred = CompletableDeferred<Map<Int, MutableList<Int>>?>()
        pendingRollId = rollId
        pendingDeferred = deferred
        isRolling = true
        overlayVisible = true

        // Give Compose/AndroidView a couple frames to become View.VISIBLE at IntOffset.Zero before WebGL draw
        delay(48L)

        withContext(Dispatchers.Main) {
            val jsonArg = Json.encodeToString(kotlinx.serialization.builtins.ListSerializer(kotlinx.serialization.serializer<String>()), notations)
            val qRollId = JSONObject.quote(rollId)
            val qJson = JSONObject.quote(jsonArg)
            val qHex = JSONObject.quote(safeHex)
            wv.evaluateJavascript(
                "window.AndroidDiceBridge && window.AndroidDiceBridge.rollNotation($qRollId, $qJson, $qHex);",
                null
            )
        }

        val result = withTimeoutOrNull(9500L) {
            deferred.await()
        }

        if (pendingRollId == rollId) {
            pendingRollId = null
            pendingDeferred = null
            isRolling = false
        }

        if (result == null) {
            // Timed out or failed: hide overlay cleanly and fall back to RNG
            overlayVisible = false
        } else {
            // Keep settled dice visible briefly so user can read the physical throw
            autoHideJob?.cancel()
            autoHideJob = scope.launch {
                delay(3200L)
                if (!isRolling) {
                    overlayVisible = false
                }
            }
        }
        return result
    }

    internal fun onJsPageReady() {
        pageLoaded = true
        updateThemeColor(currentThemeHex)
    }

    internal fun onJsEngineReady() {
        engineFailed = false
    }

    internal fun onJsEngineError() {
        engineFailed = true
        pendingRollId = null
        pendingDeferred?.complete(null)
        pendingDeferred = null
        isRolling = false
        overlayVisible = false
    }

    internal fun onJsRollSettled(rollId: String, payloadJson: String) {
        if (rollId != pendingRollId) return
        val parsed = runCatching {
            val map = mutableMapOf<Int, MutableList<Int>>()
            val arr = Json.parseToJsonElement(payloadJson).jsonArray
            arr.forEach { el ->
                val obj = el.jsonObject
                val sides = obj["sides"]?.jsonPrimitive?.intOrNull ?: 20
                val value = obj["value"]?.jsonPrimitive?.intOrNull ?: 0
                if (value > 0) {
                    map.getOrPut(sides) { mutableListOf() }.add(value)
                }
            }
            map
        }.getOrNull()

        val def = pendingDeferred
        pendingRollId = null
        pendingDeferred = null
        isRolling = false
        def?.complete(parsed)
    }

    internal fun onJsRollFailed(rollId: String) {
        if (rollId != pendingRollId) return
        val def = pendingDeferred
        pendingRollId = null
        pendingDeferred = null
        isRolling = false
        def?.complete(null)
    }
}

private class DiceJsInterface(
    private val controller: Dice3DController
) {
    private val mainHandler = Handler(Looper.getMainLooper())

    @JavascriptInterface
    fun onEngineReady() {
        mainHandler.post { controller.onJsEngineReady() }
    }

    @JavascriptInterface
    fun onEngineError(@Suppress("UNUSED_PARAMETER") reason: String) {
        mainHandler.post { controller.onJsEngineError() }
    }

    @JavascriptInterface
    fun onRollSettled(rollId: String, payloadJson: String) {
        mainHandler.post { controller.onJsRollSettled(rollId, payloadJson) }
    }

    @JavascriptInterface
    fun onRollFailed(rollId: String, @Suppress("UNUSED_PARAMETER") reason: String) {
        mainHandler.post { controller.onJsRollFailed(rollId) }
    }
}

private fun mimeTypeForAsset(path: String): String {
    val lower = path.lowercase()
    return when {
        lower.endsWith(".html") -> "text/html"
        lower.endsWith(".js") || lower.endsWith(".mjs") -> "application/javascript"
        lower.endsWith(".wasm") -> "application/wasm"
        lower.endsWith(".json") -> "application/json"
        lower.endsWith(".png") -> "image/png"
        lower.endsWith(".jpg") || lower.endsWith(".jpeg") -> "image/jpeg"
        lower.endsWith(".svg") -> "image/svg+xml"
        lower.endsWith(".css") -> "text/css"
        else -> "application/octet-stream"
    }
}

private fun openAssetResponse(context: Context, urlPath: String): WebResourceResponse? {
    val cleanPath = urlPath.trimStart('/')
    val candidates = listOf(
        cleanPath.removePrefix("assets/"),
        cleanPath
    ).distinct()

    for (candidate in candidates) {
        if (candidate.isBlank() || candidate.contains("..")) continue
        try {
            val stream = context.assets.open(candidate)
            val mime = mimeTypeForAsset(candidate)
            return WebResourceResponse(mime, "UTF-8", stream)
        } catch (_: IOException) {
            // Try next candidate
        }
    }
    return null
}

@SuppressLint("SetJavaScriptEnabled")
@Composable
fun Dice3DOverlay(
    controller: Dice3DController,
    enabled: Boolean,
    isDark: Boolean,
    modifier: Modifier = Modifier
) {
    if (!enabled) {
        LaunchedEffect(enabled) {
            controller.cancelActiveThrow()
        }
        return
    }

    val context = LocalContext.current
    val p = LocalFolioPalette.current
    val diceColorHex = if (isDark) "#c8452e" else "#9e2f1c"

    LaunchedEffect(diceColorHex) {
        controller.updateThemeColor(diceColorHex)
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .zIndex(if (controller.overlayVisible) 50f else -50f)
    ) {
        // Subtle radial dark vignette veil behind the 3D dice while visible
        AnimatedVisibility(
            visible = controller.overlayVisible,
            enter = fadeIn(),
            exit = fadeOut(),
            modifier = Modifier.fillMaxSize()
        ) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.radialGradient(
                            colors = listOf(
                                Color(0x28080603),
                                Color(0x8A050402)
                            )
                        )
                    )
            )
        }

        // WebView stays attached at full screen size for resizeWorld(), shifted off-screen + INVISIBLE when idle
        // so Compose AndroidViewHolder never intercepts pointer touches over the app UI.
        Box(
            modifier = Modifier
                .fillMaxSize()
                .offset {
                    if (controller.overlayVisible) IntOffset.Zero else IntOffset(50_000, 0)
                }
        ) {
            AndroidView(
                modifier = Modifier.fillMaxSize(),
                factory = { ctx ->
                    WebView(ctx).apply {
                        layoutParams = ViewGroup.LayoutParams(
                            ViewGroup.LayoutParams.MATCH_PARENT,
                            ViewGroup.LayoutParams.MATCH_PARENT
                        )
                        setBackgroundColor(AndroidColor.TRANSPARENT)
                        isClickable = false
                        isFocusable = false
                        isFocusableInTouchMode = false
                        setOnTouchListener { _, _: MotionEvent -> false }

                        settings.apply {
                            javaScriptEnabled = true
                            domStorageEnabled = true
                            allowFileAccess = false
                            allowContentAccess = false
                            setSupportZoom(false)
                            builtInZoomControls = false
                            mediaPlaybackRequiresUserGesture = true
                        }

                        addJavascriptInterface(DiceJsInterface(controller), "AndroidBridge")

                        webViewClient = object : WebViewClient() {
                            override fun shouldInterceptRequest(
                                view: WebView?,
                                request: WebResourceRequest?
                            ): WebResourceResponse? {
                                val url = request?.url ?: return null
                                if (url.host == APP_HOST) {
                                    return openAssetResponse(ctx, url.path ?: return null)
                                }
                                return null
                            }

                            override fun onPageFinished(view: WebView?, url: String?) {
                                super.onPageFinished(view, url)
                                controller.onJsPageReady()
                            }
                        }

                        controller.attachWebView(this)
                        visibility = View.INVISIBLE
                        loadUrl(DICE_PAGE_URL)
                    }
                },
                update = { wv ->
                    wv.visibility = if (controller.overlayVisible) View.VISIBLE else View.INVISIBLE
                },
                onRelease = { wv ->
                    controller.detachWebView()
                    wv.destroy()
                }
            )
        }

        // Overlay HUD controls ABOVE AndroidView: tap-anywhere-to-dismiss + Rolling badge + Dismiss (X) button
        AnimatedVisibility(
            visible = controller.overlayVisible,
            enter = fadeIn(),
            exit = fadeOut(),
            modifier = Modifier.fillMaxSize()
        ) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = null,
                        onClick = { controller.dismiss() }
                    )
                    .windowInsetsPadding(WindowInsets.safeDrawing)
                    .padding(16.dp)
            ) {
                if (controller.isRolling) {
                    Surface(
                        shape = FolioButtonShape,
                        color = Color(0xCC171410),
                        border = BorderStroke(1.dp, p.gold),
                        modifier = Modifier.align(Alignment.TopStart)
                    ) {
                        Text(
                            text = "THROWING 3D DICE\u2026",
                            style = MaterialTheme.typography.labelSmall,
                            color = p.gold,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                        )
                    }
                }

                Surface(
                    onClick = { controller.dismiss() },
                    shape = CircleShape,
                    color = Color(0xB8000000),
                    border = BorderStroke(1.dp, p.gold),
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .size(48.dp)
                        .testTag("dice3d_dismiss_button")
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = Icons.Filled.Close,
                            contentDescription = "Dismiss 3D dice overlay",
                            tint = p.gold,
                            modifier = Modifier.size(22.dp)
                        )
                    }
                }
            }
        }
    }
}
