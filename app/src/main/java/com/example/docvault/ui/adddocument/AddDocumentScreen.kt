//package com.example.docvault.ui.adddocument
//
//import android.annotation.SuppressLint
//import androidx.compose.material3.*
//
//import androidx.compose.runtime.*
//import androidx.compose.ui.Modifier
//import androidx.compose.foundation.layout.Column
//
//@SuppressLint("RestrictedApi")
//@Composable
//fun AddDocumentScreen(
//    detectedType: String,
//    onSave: (String) -> Unit
//) {
//    var title by remember { mutableStateOf("") }
//
//    Column {
//        Text("Detected type: $detectedType")
//
//        OutlinedTextField(
//            value = title,
//            onValueChange = { title = it },
//            label = { Text("Document Title") }
//        )
//
//        Button(onClick = { onSave(title) }) {
//            Text("Save Document")
//        }
//    }
//}
//
//
