package com.example.ui.screens

import android.Manifest
import android.content.pm.PackageManager
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.camera.core.CameraSelector
import androidx.camera.core.ImageAnalysis
import androidx.camera.core.ImageProxy
import androidx.camera.core.Preview
import androidx.camera.lifecycle.ProcessCameraProvider
import androidx.camera.view.PreviewView
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLifecycleOwner
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.content.ContextCompat
import com.example.data.SettingsStore
import com.example.data.TLog
import com.example.ui.theme.*
import com.google.zxing.BinaryBitmap
import com.google.zxing.MultiFormatReader
import com.google.zxing.PlanarYUVLuminanceSource
import com.google.zxing.common.HybridBinarizer
import org.json.JSONObject
import java.util.concurrent.Executors

/**
 * شاشة أول تشغيل: مسح QR اللي setup بيطلّعه، أو كتابة العنوان بالإيد.
 * الـQR ممكن يكون JSON فيه العنوان والمفتاح، أو عنوان لوحده.
 */
@Composable
fun QrSetupScreen(onDone: () -> Unit) {
    val ctx = LocalContext.current
    val owner = LocalLifecycleOwner.current
    var url by remember { mutableStateOf("") }
    var key by remember { mutableStateOf("") }
    var hint by remember { mutableStateOf("") }
    var scanning by remember { mutableStateOf(false) }
    var granted by remember {
        mutableStateOf(
            ContextCompat.checkSelfPermission(ctx, Manifest.permission.CAMERA) ==
                PackageManager.PERMISSION_GRANTED
        )
    }
    val askCamera = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { ok ->
        granted = ok
        if (!ok) hint = "من غير إذن الكاميرا، اكتب العنوان بإيدك تحت."
    }

    var relayFromQr by remember { mutableStateOf("") }
    var liveFromQr by remember { mutableStateOf("") }

    fun applyScanned(raw: String) {
        val text = raw.trim()
        if (text.isEmpty()) return
        var u = text
        var k = ""
        if (text.startsWith("{")) {
            val o = runCatching { JSONObject(text) }.getOrNull()
            if (o != null) {
                // الشكل الرسمي من setup الكمبيوتر:
                // {"toma":"brain-1","brain":"...","key":"...","relay":"...","live":"wss://..."}
                u = o.optString("brain").ifEmpty { o.optString("url") }
                    .ifEmpty { o.optString("brain_url") }
                k = o.optString("key").ifEmpty { o.optString("relay_key") }
                    .ifEmpty { o.optString("token") }
                relayFromQr = o.optString("relay")
                liveFromQr = o.optString("live")
            }
        }
        if (u.isBlank()) {
            hint = "الكود مش فيه عنوان. جرّب تكتبه بإيدك."
            return
        }
        url = u.trim()
        if (k.isNotBlank()) key = k.trim()
        scanning = false
        hint = "اتقرأ الكود ✓ — دوس «احفظ وابدأ»"
    }

    fun save() {
        val u = url.trim().trimEnd('/')
        if (u.isEmpty() || !u.startsWith("http")) {
            hint = "العنوان لازم يبدأ بـ http"
            return
        }
        SettingsStore.set(ctx, "brain_url", u)
        // لو الـQR مفيهوش relay: نسيب الريلاي المحفوظ زي ما هو، ولو مفيش أصلاً نستخدم عنوان العقل.
        // (before: كان بيستبدل الريلاي الشغال بعنوان العقل ويكسّر الاستقبال)
        val relayKeep = SettingsStore.get(ctx, "relay_url").trim().trimEnd('/')
        SettingsStore.set(
            ctx, "relay_url",
            relayFromQr.trim().trimEnd('/').ifBlank { relayKeep.ifBlank { u } }
        )
        if (liveFromQr.isNotBlank()) SettingsStore.set(ctx, "live_url", liveFromQr.trim())
        if (key.isNotBlank()) SettingsStore.set(ctx, "relay_key", key.trim())
        TLog.line(ctx, "SETUP", "brain-url", "saved | ${u.take(60)} | key=${if (key.isBlank()) "none" else "set"}")
        onDone()
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(TomaBg)
            .verticalScroll(rememberScrollState())
            .padding(20.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Spacer(Modifier.height(24.dp))
        Text(
            text = "توم كلاينت",
            style = MaterialTheme.typography.headlineLarge.copy(fontWeight = FontWeight.Bold),
            color = TomaText
        )
        Spacer(Modifier.height(8.dp))
        Text(
            text = "امسح كود الـQR اللي setup طلّعه، أو اكتب عنوان العقل بإيدك.",
            style = MaterialTheme.typography.bodyMedium,
            color = TomaTextSoft,
            textAlign = TextAlign.Center
        )
        Spacer(Modifier.height(18.dp))

        if (scanning && granted) {
            AndroidView(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(280.dp),
                factory = { c ->
                    val view = PreviewView(c).apply { scaleType = PreviewView.ScaleType.FILL_CENTER }
                    val providerFuture = ProcessCameraProvider.getInstance(c)
                    providerFuture.addListener({
                        runCatching {
                            val provider = providerFuture.get()
                            val preview = Preview.Builder().build().also {
                                it.setSurfaceProvider(view.surfaceProvider)
                            }
                            val analysis = ImageAnalysis.Builder()
                                .setBackpressureStrategy(ImageAnalysis.STRATEGY_KEEP_ONLY_LATEST)
                                .build()
                            val exec = Executors.newSingleThreadExecutor()
                            analysis.setAnalyzer(exec) { proxy ->
                                decodeQr(proxy)?.let { raw ->
                                    view.post { applyScanned(raw) }
                                }
                                proxy.close()
                            }
                            provider.unbindAll()
                            owner?.let {
                                provider.bindToLifecycle(it, CameraSelector.DEFAULT_BACK_CAMERA, preview, analysis)
                            }
                        }.onFailure {
                            hint = "الكاميرا مش شغالة: ${it.message ?: "خطأ"}"
                        }
                    }, ContextCompat.getMainExecutor(c))
                    view
                }
            )
            Spacer(Modifier.height(12.dp))
        } else {
            Button(
                onClick = {
                    if (granted) scanning = true else askCamera.launch(Manifest.permission.CAMERA)
                },
                shape = RoundedCornerShape(999.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = TomaPrimaryDeep,
                    contentColor = Color.White
                ),
                modifier = Modifier.height(52.dp)
            ) {
                Text("امسح الـQR", fontWeight = FontWeight.Bold)
            }
        }

        Spacer(Modifier.height(20.dp))
        Text(
            text = "أو اكتب العنوان",
            style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold),
            color = TomaText,
            modifier = Modifier.fillMaxWidth()
        )
        Spacer(Modifier.height(8.dp))
        OutlinedTextField(
            value = url,
            onValueChange = { url = it },
            label = { Text("عنوان العقل (Brain URL)") },
            singleLine = true,
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(14.dp)
        )
        Spacer(Modifier.height(10.dp))
        OutlinedTextField(
            value = key,
            onValueChange = { key = it },
            label = { Text("المفتاح (لو موجود)") },
            singleLine = true,
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(14.dp)
        )
        if (hint.isNotEmpty()) {
            Spacer(Modifier.height(10.dp))
            Text(hint, color = TomaPrimaryDeep, style = MaterialTheme.typography.bodySmall)
        }
        Spacer(Modifier.height(18.dp))
        Button(
            onClick = { save() },
            shape = RoundedCornerShape(16.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = TomaPrimaryDeep,
                contentColor = Color.White
            ),
            modifier = Modifier
                .fillMaxWidth()
                .height(54.dp)
        ) {
            Text("احفظ وابدأ", fontSize = 18.sp, fontWeight = FontWeight.Bold)
        }
        Spacer(Modifier.height(24.dp))
    }
}

/** فك QR من فريم الكاميرا (YUV_420_888) بـZXing. */
private fun decodeQr(proxy: ImageProxy): String? {
    return runCatching {
        val plane = proxy.planes[0]
        val buf = plane.buffer
        val data = ByteArray(buf.remaining())
        buf.get(data)
        val source = PlanarYUVLuminanceSource(
            data,
            proxy.width,
            proxy.height,
            0,
            0,
            proxy.width,
            proxy.height,
            false
        )
        val bitmap = BinaryBitmap(HybridBinarizer(source))
        MultiFormatReader().decodeWithState(bitmap).text
    }.getOrNull()
}

/** نفس الماسح لكن جوه نافذة — بيتنادى من الإعدادات. */
@Composable
fun QrScanDialog(onScanned: (String) -> Unit, onClose: () -> Unit) {
    val ctx = LocalContext.current
    val owner = LocalLifecycleOwner.current
    var granted by remember {
        mutableStateOf(
            ContextCompat.checkSelfPermission(ctx, Manifest.permission.CAMERA) ==
                PackageManager.PERMISSION_GRANTED
        )
    }
    var hint by remember { mutableStateOf("") }
    val askCamera = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { ok -> granted = ok; if (!ok) hint = "من غير إذن الكاميرا مفيش مسح." }

    AlertDialog(
        onDismissRequest = onClose,
        confirmButton = {
            TextButton(onClick = onClose) { Text("إلغاء") }
        },
        title = { Text("امسح كود الـQR") },
        text = {
            Column {
                if (!granted) {
                    Text("محتاج إذن الكاميرا عشان تمسح الكود.")
                    Spacer(Modifier.height(8.dp))
                    Button(
                        onClick = { askCamera.launch(Manifest.permission.CAMERA) },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = TomaPrimaryDeep,
                            contentColor = Color.White
                        )
                    ) { Text("اسمح بالكاميرا") }
                } else {
                    AndroidView(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(260.dp),
                        factory = { c ->
                            val view = PreviewView(c)
                            val future = ProcessCameraProvider.getInstance(c)
                            future.addListener({
                                runCatching {
                                    val provider = future.get()
                                    val preview = Preview.Builder().build().also {
                                        it.setSurfaceProvider(view.surfaceProvider)
                                    }
                                    val analysis = ImageAnalysis.Builder()
                                        .setBackpressureStrategy(ImageAnalysis.STRATEGY_KEEP_ONLY_LATEST)
                                        .build()
                                    analysis.setAnalyzer(Executors.newSingleThreadExecutor()) { proxy ->
                                        decodeQr(proxy)?.let { raw -> view.post { onScanned(raw) } }
                                        proxy.close()
                                    }
                                    provider.unbindAll()
                                    provider.bindToLifecycle(
                                        owner,
                                        CameraSelector.DEFAULT_BACK_CAMERA,
                                        preview,
                                        analysis
                                    )
                                }.onFailure { hint = "الكاميرا مش شغالة: ${it.message ?: ""}" }
                            }, ContextCompat.getMainExecutor(c))
                            view
                        }
                    )
                }
                if (hint.isNotEmpty()) {
                    Spacer(Modifier.height(8.dp))
                    Text(hint, color = TomaPrimaryDeep, fontSize = 12.sp)
                }
            }
        }
    )
}
