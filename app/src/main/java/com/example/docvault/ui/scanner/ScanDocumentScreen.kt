package com.example.docvault.ui.scanner

import android.content.Context
import android.graphics.Bitmap
import android.graphics.ImageDecoder
import android.net.Uri
import android.os.Build
import android.provider.MediaStore
import android.Manifest
import android.annotation.SuppressLint
import android.app.Activity
import android.app.Application
import android.content.pm.PackageManager
import android.widget.Toast
import androidx.activity.compose.ManagedActivityResultLauncher
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.ActivityResult
import androidx.activity.result.IntentSenderRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.docvault.data.local.entity.DocumentClassificationResult
import com.example.docvault.ocr.DocumentRuleEngine
import com.example.docvault.ocr.TesseractOCR
import com.example.docvault.ocr.extractText
import com.example.docvault.scanner.launchDocumentScanner
import com.example.docvault.ui.components.ImagePreview
import com.example.docvault.ui.components.OcrTextSection
import com.example.docvault.ui.components.ReminderDatePicker
import com.example.docvault.viewmodel.DocumentViewModel
import com.example.docvault.viewmodel.DocumentViewModelFactory


@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ScanDocumentScreen() {

    val context = LocalContext.current
    val app = context.applicationContext as Application

    val viewModel: DocumentViewModel = viewModel(
        factory = DocumentViewModelFactory(context)
    )

    var scannedBitmap by remember { mutableStateOf<Bitmap?>(null) }
    var ocrText by remember { mutableStateOf("") }
    var title by remember { mutableStateOf("") }
    var reminderDate by remember { mutableStateOf<Long?>(null) }
    var docResult: DocumentClassificationResult? by remember { mutableStateOf<DocumentClassificationResult?>(null) }

    /* -------------------- Scanner launcher -------------------- */
    val scannerLauncher =
        rememberLauncherForActivityResult(
            ActivityResultContracts.StartIntentSenderForResult()
        ) { result ->
            if (result.resultCode != Activity.RESULT_OK) return@rememberLauncherForActivityResult

            val scanResult =
                com.google.mlkit.vision.documentscanner.GmsDocumentScanningResult
                    .fromActivityResultIntent(result.data)
                    ?: return@rememberLauncherForActivityResult

            val page = scanResult.pages?.firstOrNull() ?: return@rememberLauncherForActivityResult
            val imageUri = page.imageUri ?: return@rememberLauncherForActivityResult
            val bitmap = uriToBitmap(context, imageUri)
//            val bitmap = loadBitmap(context, imageUri)


            scannedBitmap = bitmap

            extractText(bitmap) { text ->
                ocrText = text
                val ruleEngine = DocumentRuleEngine()
                docResult = ruleEngine.classify(ocrText)
                title = DocumentKeywords.anchorKeywords.keys.first { k -> ocrText.contains(k, ignoreCase = true)}
            }
//
////            ocrText = viewModel.processImage(imageUri)
//            val ruleEngine = DocumentRuleEngine()
//            docResult = ruleEngine.classify(ocrText)
//            title = DocumentKeywords.anchorKeywords.keys.first { k -> ocrText.contains(k, ignoreCase = true)}


            //            extractText(bitmap) { text ->
//                ocrText = text
//                val ruleEngine = DocumentRuleEngine()
//
//                docResult = ruleEngine.classify(ocrText)
//
////                scheduleReminderIfNeeded(
////                    context = context,
////                    type = detectedType
////                )
//            }
        }

    /* -------------------- Permission launcher -------------------- */
    val permissionLauncher =
        managedActivityResultLauncher(context, scannerLauncher)

    /* -------------------- UI -------------------- */
    makeUi(
        context,
        scannerLauncher,
        permissionLauncher,
        scannedBitmap,
        ocrText,
        docResult,
        title,
        reminderDate,
        viewModel
    )
}

@Composable
@OptIn(ExperimentalMaterial3Api::class)
private fun makeUi(
    context: Context,
    scannerLauncher: ManagedActivityResultLauncher<IntentSenderRequest, ActivityResult>,
    permissionLauncher: ManagedActivityResultLauncher<String, Boolean>,
    scannedBitmap: Bitmap?,
    ocrText: String,
    docResult: DocumentClassificationResult?,
    title: String,
    reminderDate: Long?,
    viewModel: DocumentViewModel
) {
    var title1 = title
    var reminderDate1 = reminderDate
    Scaffold(
        topBar = {
            TopAppBar(title = { Text("DocVault") })
        }
    ) { padding ->

        Column(
            modifier = Modifier
                .padding(padding)
                .padding(16.dp)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {

            Button(
                modifier = Modifier.fillMaxWidth(),
                onClick = {
                    if (ContextCompat.checkSelfPermission(
                            context,
                            Manifest.permission.CAMERA
                        ) == PackageManager.PERMISSION_GRANTED
                    ) {
                        launchDocumentScanner(context, scannerLauncher)
                    } else {
                        permissionLauncher.launch(Manifest.permission.CAMERA)
                    }
                }
            ) {
                Text("Scan Document")
            }

            scannedBitmap?.let {
                ImagePreview(it)
            }

            if (ocrText.isNotBlank()) {

                docResult?.let { result ->
                    Text(
                        text = "Detected Type: ${result.category}",
                        style = MaterialTheme.typography.titleMedium
                    )
                }

                OutlinedTextField(
                    value = title1,
                    onValueChange = { title1 = it },
                    label = { Text("Document Title") },
                    modifier = Modifier.fillMaxWidth()
                )

                OcrTextSection(ocrText)

                ReminderDatePicker(
                    onDateSelected = { reminderDate1 = it }
                )

                Button(
                    modifier = Modifier.fillMaxWidth(),
                    onClick = {
                        docResult?.let { result ->
                            viewModel.saveDocument(
                                title1,
                                ocrText,
                                result
                            )
                        }
                        Toast.makeText(context, "Document saved", Toast.LENGTH_SHORT).show()
                    }
                ) {
                    Text("Save Document")
                }
            }
        }
    }
}

@Composable
private fun managedActivityResultLauncher(
    context: Context,
    scannerLauncher: ManagedActivityResultLauncher<IntentSenderRequest, ActivityResult>
): ManagedActivityResultLauncher<String, Boolean> {
    val permissionLauncher =
        rememberLauncherForActivityResult(
            ActivityResultContracts.RequestPermission()
        ) { granted ->
            if (granted) {
                launchDocumentScanner(context, scannerLauncher)
            } else {
                Toast.makeText(context, "Camera permission required", Toast.LENGTH_SHORT).show()
            }
        }
    return permissionLauncher
}


fun uriToBitmap(context: Context, uri: Uri): Bitmap {
    return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
        val source = ImageDecoder.createSource(context.contentResolver, uri)
        ImageDecoder.decodeBitmap(source)
    } else {
        MediaStore.Images.Media.getBitmap(context.contentResolver, uri)
    }
}
