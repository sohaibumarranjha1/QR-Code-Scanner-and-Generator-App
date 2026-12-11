package com.example.qrcodescanner.ui.scanner

import android.Manifest
import android.annotation.SuppressLint
import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.net.Uri as AndroidUri
import android.content.pm.PackageManager
import android.graphics.Bitmap
import android.graphics.ImageDecoder
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.provider.MediaStore
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.camera.core.Camera
import androidx.camera.core.CameraSelector
import androidx.camera.core.ImageAnalysis
import androidx.camera.core.ImageProxy
import androidx.camera.core.Preview
import androidx.camera.lifecycle.ProcessCameraProvider
import androidx.core.content.ContextCompat
import androidx.fragment.app.Fragment
import androidx.fragment.app.activityViewModels
import com.example.qrcodescanner.R
import com.example.qrcodescanner.databinding.FragmentScannerBinding
import com.example.qrcodescanner.domain.model.QrType
import com.example.qrcodescanner.ui.main.MainViewModel
import com.google.mlkit.vision.barcode.BarcodeScanner
import com.google.mlkit.vision.barcode.BarcodeScannerOptions
import com.google.mlkit.vision.barcode.BarcodeScanning
import com.google.mlkit.vision.barcode.common.Barcode
import com.google.mlkit.vision.common.InputImage
import java.util.concurrent.Executors

class ScannerFragment : Fragment() {

    private var _binding: FragmentScannerBinding? = null
    private val binding get() = _binding!!

    private val viewModel: MainViewModel by activityViewModels()
    private var camera: Camera? = null
    private var isTorchOn = false
    private var barcodeScanner: BarcodeScanner? = null

    private var currentScannedPayload: String? = null
    private var qrOnlyMode = true
    private var cameraExecutor = Executors.newSingleThreadExecutor()

    private val requestPermissionLauncher = registerForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { isGranted ->
        if (isGranted) {
            startCamera()
        } else {
            Toast.makeText(requireContext(), "Camera permission required for scanning", Toast.LENGTH_SHORT).show()
        }
    }

    private val galleryLauncher = registerForActivityResult(
        ActivityResultContracts.GetContent()
    ) { uri: Uri? ->
        uri?.let { scanImageFromUri(it) }
    }

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        if (cameraExecutor.isShutdown) cameraExecutor = Executors.newSingleThreadExecutor()
        _binding = FragmentScannerBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        configureScannerForCurrentMode()

        checkCameraPermission()
        startLaserAnimation()

        binding.btnScannerFlash.setOnClickListener {
            camera?.let {
                if (it.cameraInfo.hasFlashUnit()) {
                    isTorchOn = !isTorchOn
                    it.cameraControl.enableTorch(isTorchOn)
                    binding.btnScannerFlash.setColorFilter(
                        if (isTorchOn) requireContext().getColor(R.color.gold_primary)
                        else requireContext().getColor(R.color.text_secondary)
                    )
                }
            }
        }

        binding.btnScannerGallery.setOnClickListener {
            galleryLauncher.launch("image/*")
        }

        binding.btnModeQr.setOnClickListener { setScannerMode(qrOnly = true) }
        binding.btnModeBarcode.setOnClickListener { setScannerMode(qrOnly = false) }
        setScannerMode(qrOnly = true)

        binding.btnActionOpen.setOnClickListener {
            currentScannedPayload?.let { payload ->
                com.example.qrcodescanner.domain.util.ActionUtils.openPayload(requireContext(), payload)
            }
        }

        binding.btnActionCopy.setOnClickListener {
            currentScannedPayload?.let { payload ->
                val clipboard = requireContext().getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                val clip = ClipData.newPlainText("Scanned payload", payload)
                clipboard.setPrimaryClip(clip)
                Toast.makeText(requireContext(), "Copied payload to clipboard", Toast.LENGTH_SHORT).show()
            }
        }

        binding.btnActionShare.setOnClickListener {
            currentScannedPayload?.let { payload ->
                val intent = Intent(Intent.ACTION_SEND).apply {
                    type = "text/plain"
                    putExtra(Intent.EXTRA_TEXT, payload)
                }
                startActivity(Intent.createChooser(intent, "Share Payload"))
            }
        }
    }

    private fun setScannerMode(qrOnly: Boolean) {
        qrOnlyMode = qrOnly
        if (_binding == null) return
        binding.btnModeQr.setBackgroundResource(if (qrOnly) R.drawable.bg_chip_selected else R.drawable.bg_chip_unselected)
        binding.btnModeQr.setTextColor(requireContext().getColor(if (qrOnly) R.color.text_on_gold else R.color.text_secondary))
        binding.btnModeBarcode.setBackgroundResource(if (!qrOnly) R.drawable.bg_chip_selected else R.drawable.bg_chip_unselected)
        binding.btnModeBarcode.setTextColor(requireContext().getColor(if (!qrOnly) R.color.text_on_gold else R.color.text_secondary))

        // Update viewfinder frame overlay: Square (260x260dp) for QR, Wide Rectangle (320x140dp) for Barcode
        val density = resources.displayMetrics.density
        val params = binding.viewfinderOverlay.layoutParams
        if (qrOnly) {
            params.width = (260 * density).toInt()
            params.height = (260 * density).toInt()
        } else {
            params.width = (320 * density).toInt()
            params.height = (140 * density).toInt()
        }
        binding.viewfinderOverlay.layoutParams = params

        configureScannerForCurrentMode()
    }

    private fun configureScannerForCurrentMode() {
        val options = BarcodeScannerOptions.Builder().apply {
            if (qrOnlyMode) {
                setBarcodeFormats(Barcode.FORMAT_QR_CODE)
            } else {
                setBarcodeFormats(
                    Barcode.FORMAT_EAN_13, Barcode.FORMAT_EAN_8, Barcode.FORMAT_UPC_A,
                    Barcode.FORMAT_UPC_E, Barcode.FORMAT_CODE_128, Barcode.FORMAT_CODE_39,
                    Barcode.FORMAT_CODE_93, Barcode.FORMAT_ITF, Barcode.FORMAT_PDF417,
                    Barcode.FORMAT_AZTEC, Barcode.FORMAT_DATA_MATRIX
                )
            }
        }.build()
        barcodeScanner?.close()
        barcodeScanner = BarcodeScanning.getClient(options)
    }

    private fun checkCameraPermission() {
        if (ContextCompat.checkSelfPermission(requireContext(), Manifest.permission.CAMERA) == PackageManager.PERMISSION_GRANTED) {
            startCamera()
        } else {
            requestPermissionLauncher.launch(Manifest.permission.CAMERA)
        }
    }

    private fun startCamera() {
        val cameraProviderFuture = ProcessCameraProvider.getInstance(requireContext())
        cameraProviderFuture.addListener({
            val cameraProvider = cameraProviderFuture.get()
            val preview = Preview.Builder().build().also {
                it.setSurfaceProvider(binding.previewView.surfaceProvider)
            }

            val imageAnalyzer = ImageAnalysis.Builder()
                .setBackpressureStrategy(ImageAnalysis.STRATEGY_KEEP_ONLY_LATEST)
                .build()
                .also {
                    it.setAnalyzer(cameraExecutor) { imageProxy ->
                        processImageProxy(imageProxy)
                    }
                }

            val cameraSelector = CameraSelector.DEFAULT_BACK_CAMERA

            try {
                cameraProvider.unbindAll()
                camera = cameraProvider.bindToLifecycle(
                    viewLifecycleOwner, cameraSelector, preview, imageAnalyzer
                )
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }, ContextCompat.getMainExecutor(requireContext()))
    }

    @SuppressLint("UnsafeOptInUsageError")
    private fun processImageProxy(imageProxy: ImageProxy) {
        val mediaImage = imageProxy.image
        if (mediaImage != null) {
            val image = InputImage.fromMediaImage(mediaImage, imageProxy.imageInfo.rotationDegrees)
            barcodeScanner?.process(image)
                ?.addOnSuccessListener { barcodes ->
                    if (barcodes.isNotEmpty()) {
                        val firstBarcode = barcodes[0]
                        val rawValue = firstBarcode.rawValue
                        if (!rawValue.isNullOrEmpty()) {
                            onBarcodeDetected(rawValue)
                        }
                    }
                }
                ?.addOnCompleteListener {
                    imageProxy.close()
                }
        } else {
            imageProxy.close()
        }
    }

    private fun scanImageFromUri(uri: Uri) {
        try {
            val bitmap = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
                ImageDecoder.decodeBitmap(ImageDecoder.createSource(requireContext().contentResolver, uri))
            } else {
                MediaStore.Images.Media.getBitmap(requireContext().contentResolver, uri)
            }
            val image = InputImage.fromBitmap(bitmap, 0)
            barcodeScanner?.process(image)?.addOnSuccessListener { barcodes ->
                if (barcodes.isNotEmpty()) {
                    val firstValue = barcodes[0].rawValue.orEmpty()
                    onBarcodeDetected(firstValue)
                } else {
                    Toast.makeText(requireContext(), "No QR code or Barcode found in image", Toast.LENGTH_SHORT).show()
                }
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    private fun startLaserAnimation() {
        val animation = android.view.animation.TranslateAnimation(
            android.view.animation.Animation.RELATIVE_TO_PARENT, 0f,
            android.view.animation.Animation.RELATIVE_TO_PARENT, 0f,
            android.view.animation.Animation.RELATIVE_TO_PARENT, 0f,
            android.view.animation.Animation.RELATIVE_TO_PARENT, 0.9f
        ).apply {
            duration = 1800
            repeatCount = android.view.animation.Animation.INFINITE
            repeatMode = android.view.animation.Animation.REVERSE
        }
        binding.scanLaserLine.startAnimation(animation)
    }

    private fun triggerHapticFeedback() {
        try {
            val vibrator = requireContext().getSystemService(Context.VIBRATOR_SERVICE) as? android.os.Vibrator
            if (vibrator != null && vibrator.hasVibrator()) {
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                    vibrator.vibrate(android.os.VibrationEffect.createOneShot(80, android.os.VibrationEffect.DEFAULT_AMPLITUDE))
                } else {
                    @Suppress("DEPRECATION")
                    vibrator.vibrate(80)
                }
            }
        } catch (_: Exception) {}
    }

    private fun evaluateSecurityRisk(payload: String) {
        val parsed = runCatching { Uri.parse(payload) }.getOrNull()
        val host = parsed?.host?.lowercase().orEmpty()
        val scheme = parsed?.scheme?.lowercase().orEmpty()

        val suspiciousTlds = listOf(".xyz", ".top", ".click", ".work", ".tk", ".ml", ".gq", ".cf", ".zip")
        val phishingKeywords = listOf("login-verify", "bank-secure", "paypal-update", "account-alert", "free-gift", "crypto-claim")

        val isIpHost = host.matches(Regex("""^\d{1,3}\.\d{1,3}\.\d{1,3}\.\d{1,3}$"""))
        val hasPhishingKeyword = phishingKeywords.any { payload.lowercase().contains(it) }
        val hasSuspiciousTld = suspiciousTlds.any { host.endsWith(it) }

        when {
            isIpHost || hasPhishingKeyword -> {
                binding.tvSecurityLabel.text = "High Risk / Phishing Warning"
                binding.tvSecurityLabel.setTextColor(requireContext().getColor(R.color.status_danger))
                binding.ivSecurityIcon.setImageResource(R.drawable.ic_security_shield)
                binding.ivSecurityIcon.setColorFilter(requireContext().getColor(R.color.status_danger))
            }
            scheme == "http" || hasSuspiciousTld -> {
                binding.tvSecurityLabel.text = "Unverified Link - Proceed with Caution"
                binding.tvSecurityLabel.setTextColor(requireContext().getColor(R.color.status_warning))
                binding.ivSecurityIcon.setImageResource(R.drawable.ic_security_shield)
                binding.ivSecurityIcon.setColorFilter(requireContext().getColor(R.color.status_warning))
            }
            scheme == "https" -> {
                binding.tvSecurityLabel.text = getString(R.string.security_safe)
                binding.tvSecurityLabel.setTextColor(requireContext().getColor(R.color.status_safe))
                binding.ivSecurityIcon.setImageResource(R.drawable.ic_security_shield)
                binding.ivSecurityIcon.setColorFilter(requireContext().getColor(R.color.status_safe))
            }
            else -> {
                binding.tvSecurityLabel.text = "Standard Content"
                binding.tvSecurityLabel.setTextColor(requireContext().getColor(R.color.gold_primary))
                binding.ivSecurityIcon.setImageResource(R.drawable.ic_security_shield)
                binding.ivSecurityIcon.setColorFilter(requireContext().getColor(R.color.gold_primary))
            }
        }
    }

    private fun onBarcodeDetected(payload: String) {
        activity?.runOnUiThread {
            if (currentScannedPayload == payload) return@runOnUiThread
            currentScannedPayload = payload
            triggerHapticFeedback()

            binding.cardScannerResult.visibility = View.VISIBLE
            binding.tvScannedContent.text = payload

            evaluateSecurityRisk(payload)

            val qrType = inferType(payload)
            viewModel.saveQrItem(
                title = payload.take(30),
                content = payload,
                type = qrType,
                isCreated = false
            )

            // Automatically open link/app upon scanning an external QR code
            com.example.qrcodescanner.domain.util.ActionUtils.openPayload(requireContext(), payload)
        }
    }

    private fun inferType(payload: String): QrType {
        return when {
            payload.startsWith("WIFI:") -> QrType.WIFI
            payload.startsWith("BEGIN:VCARD") -> QrType.CONTACT
            payload.startsWith("https://wa.me") -> QrType.WHATSAPP
            payload.startsWith("geo:") -> QrType.LOCATION
            payload.startsWith("mailto:") -> QrType.EMAIL
            payload.startsWith("http://") || payload.startsWith("https://") -> QrType.WEBSITE
            payload.all { it.isDigit() } -> QrType.BARCODE_EAN13
            else -> QrType.TEXT
        }
    }

    private fun String.isNull_or_empty(): Boolean = this.isEmpty()

    override fun onDestroyView() {
        camera?.cameraControl?.enableTorch(false)
        barcodeScanner?.close()
        barcodeScanner = null
        cameraExecutor.shutdown()
        super.onDestroyView()
        _binding = null
    }
}
