//package com.example.docvault.ui.adddocument
//
//import android.content.Context
//import androidx.lifecycle.ViewModel
//import androidx.lifecycle.ViewModelProvider
//import com.example.docvault.data.local.AppDatabase
//import com.example.docvault.data.repository.DocumentRepository
//import com.example.docvault.viewmodel.DocumentViewModel
//
//class AddDocumentViewModelFactory(
//    private val context: Context
//) : ViewModelProvider.Factory {
//
//    override fun <T : ViewModel> create(modelClass: Class<T>): T {
//        val db = AppDatabase.get(context)
//        val repository = DocumentRepository(db.documentDao(),context)
//
//        return DocumentViewModel(repository) as T
//    }
//}
