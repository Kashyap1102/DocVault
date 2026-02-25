//package com.example.docvault.ui.adddocument
//
//import androidx.lifecycle.ViewModel
//import androidx.lifecycle.viewModelScope
//import com.example.docvault.data.local.entity.DocumentClassificationResult
//import com.example.docvault.data.local.entity.ScannedDocument
//import com.example.docvault.data.repository.DocumentRepository
//import kotlinx.coroutines.launch
//import java.lang.System.*
//
//class AddDocumentViewModel(
//    private val repository: DocumentRepository
//) : ViewModel() {
//
//    fun saveScannedDocument(
//        title: String,
//        ocrText: String,
//        classification: DocumentClassificationResult
//    ) {
//
//        viewModelScope.launch {
//            repository.saveAndSchedule(title,ocrText,classification)
//        }
//    }
//}
