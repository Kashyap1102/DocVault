package com.example.docvault.viewmodel

import android.app.Application
import android.content.Context
import android.net.Uri
import android.util.Log
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.docvault.data.local.AppDatabase
import com.example.docvault.data.local.entity.DocumentClassificationResult
import com.example.docvault.data.repository.DocumentRepository
import com.example.docvault.ocr.TesseractOCR
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

class DocumentViewModel(private val
                        repository : DocumentRepository,
                        private val context:Context)
    : ViewModel() {

    private val ocr = TesseractOCR(context)

    fun processImage(uri: Uri): String  {
        var text = ""
        viewModelScope.launch(Dispatchers.IO) {
            try {
                text = ocr.extractText(uri)
                Log.d("OCR", text)
            } catch (e: Exception) {
                Log.e("OCR", "Failed", e)
            }
        }
    return text;
    }

    fun saveDocument(
        title: String,
        ocrText: String,
        classification: DocumentClassificationResult
    ) {
        viewModelScope.launch {
            repository.saveAndSchedule(title, ocrText, classification)
        }
    }
}
