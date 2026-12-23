package com.example.a214091_norizal_project2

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
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.content.ContextCompat
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.google.mlkit.vision.barcode.BarcodeScanner
import com.google.mlkit.vision.barcode.BarcodeScannerOptions
import com.google.mlkit.vision.barcode.BarcodeScanning
import com.google.mlkit.vision.barcode.common.Barcode
import com.google.mlkit.vision.common.InputImage
import java.util.concurrent.Executors

// ===== Project 2：页面 ⑥ Scan & Pay（传感器：相机）=====
// 流程：打开相机 → 扫到商家二维码 → 输入金额 → 付款（写进 Room）
// 二维码内容例子："DAUNPAY:Kedai Ali" → 商家名 = Kedai Ali（其他任何文字也可以）
@Composable
fun ScanPayScreen(
    balance: Double,
    onPay: (Double, String) -> Boolean, // 返回 true = 付款成功
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current

    // 1. 相机权限：先检查有没有，没有就向用户申请
    var hasCameraPermission by remember {
        mutableStateOf(
            ContextCompat.checkSelfPermission(context, Manifest.permission.CAMERA) ==
                PackageManager.PERMISSION_GRANTED
        )
    }
    val permissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { granted -> hasCameraPermission = granted }

    LaunchedEffect(Unit) {
        if (!hasCameraPermission) permissionLauncher.launch(Manifest.permission.CAMERA)
    }

    // 2. 页面状态
    var merchant by remember { mutableStateOf<String?>(null) } // null = 还没扫到
    var useFrontCamera by remember { mutableStateOf(false) }    // 模拟器后镜头 = 虚拟场景，前镜头 = 电脑摄像头
    var manualInput by remember { mutableStateOf("") }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        GreenTopBar(title = "Scan & Pay", onBack = onBack)

        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            val scannedMerchant = merchant
            if (scannedMerchant == null) {
                // ---------- 阶段 A：扫码 ----------
                Text(
                    "Point the camera at a merchant QR code",
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurface
                )

                if (hasCameraPermission) {
                    QrCameraPreview(
                        useFrontCamera = useFrontCamera,
                        onQrScanned = { raw ->
                            if (merchant == null) merchant = parseMerchant(raw)
                        },
                        modifier = Modifier
                            .padding(top = 16.dp)
                            .size(280.dp)
                            .border(3.dp, MaterialTheme.colorScheme.primary, RoundedCornerShape(16.dp))
                    )
                    OutlinedButton(
                        onClick = { useFrontCamera = !useFrontCamera },
                        modifier = Modifier.padding(top = 12.dp)
                    ) {
                        Text(if (useFrontCamera) "Use Back Camera" else "Use Front Camera")
                    }
                } else {
                    Text(
                        "Camera permission is needed to scan QR codes.",
                        color = MaterialTheme.colorScheme.error,
                        modifier = Modifier.padding(top = 16.dp)
                    )
                    Button(
                        onClick = { permissionLauncher.launch(Manifest.permission.CAMERA) },
                        modifier = Modifier.padding(top = 8.dp)
                    ) {
                        Text("Allow Camera")
                    }
                }

                // 备用：相机不能用时，可以手动输入商家
                Text(
                    "or enter merchant name",
                    fontSize = 13.sp,
                    color = Color.Gray,
                    modifier = Modifier.padding(top = 20.dp)
                )
                OutlinedTextField(
                    value = manualInput,
                    onValueChange = { manualInput = it },
                    label = { Text("Merchant name") },
                    singleLine = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 4.dp)
                )
                OutlinedButton(
                    onClick = { if (manualInput.isNotBlank()) merchant = manualInput.trim() },
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 8.dp)
                ) {
                    Text("Continue")
                }
            } else {
                // ---------- 阶段 B：输入金额并付款 ----------
                PayForm(
                    merchant = scannedMerchant,
                    balance = balance,
                    onPay = onPay,
                    onScanAgain = { merchant = null }
                )
            }
        }
    }
}

// 把二维码文字变成商家名："DAUNPAY:Kedai Ali" → "Kedai Ali"
private fun parseMerchant(raw: String): String {
    val text = raw.trim()
    val name = if (text.startsWith("DAUNPAY:", ignoreCase = true)) text.substring(8) else text
    return name.trim().take(40).ifBlank { "Unknown Merchant" }
}

// 付款表单
@Composable
fun PayForm(
    merchant: String,
    balance: Double,
    onPay: (Double, String) -> Boolean,
    onScanAgain: () -> Unit
) {
    var amountInput by remember { mutableStateOf("") }
    var errorMessage by remember { mutableStateOf("") }

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.large,
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
    ) {
        Column(
            modifier = Modifier.padding(20.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text("Pay to", fontSize = 14.sp, color = Color.Gray)
            Text(
                merchant,
                fontSize = 24.sp,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary
            )
            Text(
                "Balance: RM %.2f".format(balance),
                fontSize = 13.sp,
                color = Color.Gray,
                modifier = Modifier.padding(top = 4.dp)
            )
            OutlinedTextField(
                value = amountInput,
                onValueChange = {
                    amountInput = it
                    errorMessage = ""
                },
                label = { Text("Amount (RM)") },
                singleLine = true,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 16.dp)
            )
            if (errorMessage.isNotEmpty()) {
                Text(
                    errorMessage,
                    color = MaterialTheme.colorScheme.error,
                    fontSize = 13.sp,
                    modifier = Modifier.padding(top = 6.dp)
                )
            }
        }
    }

    Button(
        onClick = {
            val amount = amountInput.toDoubleOrNull()
            errorMessage = when {
                amount == null || amount <= 0 -> "Please enter a valid amount"
                !onPay(amount, merchant) -> "Insufficient balance. Please top up first."
                else -> "" // 成功：上层会跳到收据页
            }
        },
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = 16.dp)
    ) {
        Text("Pay Now")
    }
    OutlinedButton(
        onClick = onScanAgain,
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = 8.dp)
    ) {
        Text("Scan Again")
    }
}

// ===== 相机预览 + 二维码识别 =====
// CameraX 负责拿到相机画面；ML Kit 负责从每一帧里找二维码
@Composable
fun QrCameraPreview(
    useFrontCamera: Boolean,
    onQrScanned: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    val currentOnQrScanned by rememberUpdatedState(onQrScanned)

    val previewView = remember { PreviewView(context) }
    val analysisExecutor = remember { Executors.newSingleThreadExecutor() } // 在后台线程分析画面
    val scanner = remember {
        BarcodeScanning.getClient(
            BarcodeScannerOptions.Builder()
                .setBarcodeFormats(Barcode.FORMAT_QR_CODE) // 只找二维码，速度更快
                .build()
        )
    }

    // 绑定相机：切换前/后镜头时会重新绑定
    DisposableEffect(lifecycleOwner, useFrontCamera) {
        val providerFuture = ProcessCameraProvider.getInstance(context)
        providerFuture.addListener({
            val cameraProvider = providerFuture.get()

            // ① 预览：把相机画面显示在 PreviewView 上
            val preview = Preview.Builder().build()
            preview.setSurfaceProvider(previewView.surfaceProvider)

            // ② 分析：每一帧交给 ML Kit 找二维码（只保留最新一帧，避免卡顿）
            val analysis = ImageAnalysis.Builder()
                .setBackpressureStrategy(ImageAnalysis.STRATEGY_KEEP_ONLY_LATEST)
                .build()
            analysis.setAnalyzer(analysisExecutor) { imageProxy ->
                scanQrCode(scanner, imageProxy) { value -> currentOnQrScanned(value) }
            }

            val selector = if (useFrontCamera) CameraSelector.DEFAULT_FRONT_CAMERA
                           else CameraSelector.DEFAULT_BACK_CAMERA
            try {
                cameraProvider.unbindAll()
                // 跟页面的生命周期绑定：页面关掉时相机自动关闭
                cameraProvider.bindToLifecycle(lifecycleOwner, selector, preview, analysis)
            } catch (e: Exception) {
                // 例如设备没有前镜头：不崩溃，保持黑画面
            }
        }, ContextCompat.getMainExecutor(context))

        onDispose {
            if (providerFuture.isDone) providerFuture.get().unbindAll()
        }
    }

    // 离开页面时释放资源
    DisposableEffect(Unit) {
        onDispose {
            analysisExecutor.shutdown()
            scanner.close()
        }
    }

    // AndroidView：在 Compose 里放一个传统 View（PreviewView）
    AndroidView(factory = { previewView }, modifier = modifier)
}

// 用 ML Kit 识别一帧画面里的二维码
private fun scanQrCode(
    scanner: BarcodeScanner,
    imageProxy: ImageProxy,
    onFound: (String) -> Unit
) {
    try {
        val image = InputImage.fromBitmap(imageProxy.toBitmap(), imageProxy.imageInfo.rotationDegrees)
        scanner.process(image)
            .addOnSuccessListener { barcodes ->
                barcodes.firstOrNull()?.rawValue?.let(onFound) // 找到就把文字交出去
            }
            .addOnCompleteListener {
                imageProxy.close() // 一定要关，否则相机不会送下一帧
            }
    } catch (e: Exception) {
        imageProxy.close() // 页面刚好关掉、或画面格式有问题：跳过这一帧
    }
}
