import androidx.lifecycle.ViewModel
import com.google.firebase.analytics.logEvent
import com.google.firebase.analytics.ktx.analytics
import com.google.firebase.firestore.ktx.firestore
import com.google.firebase.ktx.Firebase
import com.google.firebase.storage.ktx.storage
import androidx.compose.runtime.mutableStateOf
import coil3.compose.AsyncImage
import com.example.mymemory.models.BoardSize



import android.net.Uri
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.*
import androidx.compose.material3.OutlinedTextField
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.compose.material3.Text
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Scaffold
import androidx.compose.material3.TopAppBar


class CreateGameViewModel : ViewModel() {

    private val storage = Firebase.storage
    private val db = Firebase.firestore
    private val firebaseAnalytics = Firebase.analytics

    var chosenImages by mutableStateOf<List<Uri>>(emptyList())
        private set

    var gameName by mutableStateOf("")
        private set

    var isUploading by mutableStateOf(false)
        private set

    fun updateGameName(name: String) {
        gameName = name
    }

    fun addImages(uris: List<Uri>) {
        chosenImages = chosenImages + uris
    }

    fun saveDataToFirebase(
        boardSize: BoardSize,
        onNameTaken: () -> Unit,
        onSuccess: () -> Unit,
        onError: (String) -> Unit
    ) {
        val customGameName: String = gameName.trim()
        firebaseAnalytics.logEvent("creation_save_attempt") {
            param("game_name", customGameName)
        }

        isUploading = true
        db.collection("games").document(customGameName).get()
            .addOnSuccessListener { document ->
                if (document != null && document.data != null) {
                    onNameTaken()
                    isUploading = false
                } else {
                    uploadImages(customGameName, boardSize, onSuccess, onError)
                }
            }
            .addOnFailureListener { e ->
                isUploading = false
                onError("Error saving game: ${e.message}")
            }
    }

    private fun uploadImages(
        customGameName: String,
        boardSize: BoardSize,
        onSuccess: () -> Unit,
        onError: (String) -> Unit
    ) {
        // Your Firebase image upload logic...
        onSuccess()
    }
}

@Composable
fun CreateGameScreen(
    boardSize: BoardSize,
    viewModel: CreateGameViewModel = viewModel(),
    onBack: () -> Unit
) {
    val context = LocalContext.current
    val imagePickerLauncher =
        rememberLauncherForActivityResult(ActivityResultContracts.GetMultipleContents()) { uris ->
            if (!uris.isNullOrEmpty()) {
                viewModel.addImages(uris)
            }
        }

    val numImagesRequired = boardSize.getNumPairs()
    val chosenImages = viewModel.chosenImages

    Scaffold(
      //  topBar = {
//            TopAppBar(
//                title = {
//                    Text("Choose pics (${chosenImages.size} / $numImagesRequired)")
//                },
//                navigationIcon = {
//                    IconButton(onClick = onBack) {
//                        Icon(Icons.Default.ArrowBack, contentDescription = "Back  ")
//                    }
//                }
//            )
      //  }
    ) { padding ->
        Column(
            Modifier
                .padding(padding)
                .padding(16.dp)
        ) {

            OutlinedTextField(
                value = viewModel.gameName,
                onValueChange = { viewModel.updateGameName(it.take(14)) },
                label = { Text("Game name") },
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(Modifier.height(16.dp))

            
            Button(
                onClick = { imagePickerLauncher.launch("image/*") },
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Pick Images")
            }

            Spacer(Modifier.height(16.dp))

            LazyVerticalGrid(
                columns = GridCells.Fixed(boardSize.getWidth()),
                modifier = Modifier.fillMaxHeight(0.6f)
            ) {
                items(chosenImages.size) { index ->
                    AsyncImage(
                        model = chosenImages[index],
                        contentDescription = "image",
                        modifier = Modifier.size(120.dp)
                    )

//                    Image(
//                        painter = rememberAsyncImagePainter(chosenImages[index]),
//                        contentDescription = null,
//                        modifier = Modifier
//                            .padding(4.dp)
//                            .aspectRatio(1f)
//                            .clip(RoundedCornerShape(8.dp))
//                            .fillMaxSize(),
//                        contentScale = ContentScale.Crop
//                    )
                }
            }

            Spacer(Modifier.height(16.dp))

            Button(
                enabled = chosenImages.size == numImagesRequired &&
                        viewModel.gameName.trim().isNotEmpty() &&
                        !viewModel.isUploading,
                onClick = {
                    viewModel.saveDataToFirebase(
                        boardSize = boardSize,
                        onNameTaken = {
                            Toast.makeText(context, "Name already taken", Toast.LENGTH_SHORT).show()
                        },
                        onSuccess = {
                            Toast.makeText(context, "Saved!", Toast.LENGTH_SHORT).show()
                            onBack()
                        },
                        onError = {
                            Toast.makeText(context, it, Toast.LENGTH_SHORT).show()
                        }
                    )
                },
                modifier = Modifier.fillMaxWidth()
            ) {
                if (viewModel.isUploading) {
                    CircularProgressIndicator(Modifier.size(20.dp))
                } else {
                    Text("Save")
                }
            }
        }
    }
}



//package com.example.myapplication.ui.theme.creation
//
//import android.app.Application
//import android.graphics.Bitmap
//import android.graphics.ImageDecoder
//import android.os.Build
//import android.provider.MediaStore
//import android.util.Log
//import android.widget.Toast
//import androidx.compose.runtime.mutableStateListOf
//import androidx.compose.runtime.mutableStateOf
//import androidx.lifecycle.AndroidViewModel
//import androidx.lifecycle.viewModelScope
//import com.google.firebase.analytics.ktx.analytics
//import com.google.firebase.firestore.ktx.firestore
//import com.google.firebase.ktx.Firebase
//import com.google.firebase.remoteconfig.ktx.remoteConfig
//import com.google.firebase.storage.ktx.storage
//import kotlinx.coroutines.launch
//import kotlinx.coroutines.tasks.await
//import java.io.ByteArrayOutputStream
//import android.net.Uri;
//import androidx.activity.compose.rememberLauncherForActivityResult
//import androidx.activity.result.contract.ActivityResultContracts
//import androidx.compose.foundation.Image
//import androidx.compose.foundation.background
//import androidx.compose.foundation.clickable
//import androidx.compose.foundation.layout.*
//import androidx.compose.foundation.lazy.grid.GridCells
//import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
//import androidx.compose.foundation.lazy.grid.items
//import androidx.compose.foundation.shape.RoundedCornerShape
//import androidx.compose.material.icons.Icons
//import androidx.compose.material.icons.filled.Add
//import androidx.compose.material.icons.filled.ArrowBack
//import androidx.compose.material3.*
//import androidx.compose.runtime.*
//import androidx.compose.ui.Alignment
//import androidx.compose.ui.Modifier
//import androidx.compose.ui.graphics.Color
//
//
//class CreateGameViewModel(app: Application): AndroidViewModel(app){
//    private val TAG ="CreateGameViewModel"
//    private val context = app.applicationContext
//
//    val chosenImageUris = mutableStateListOf<Uri>()
//    val gameName = mutableStateOf("")
//    val isUploading = mutableStateOf(faalse)
//    val uploadProgress = mutableStateOf(0)
//    val uploadDone = mutableStateOf(false)
//    val showNameTakenDialog = mutableStateOf(false)
//    val errorMessage = mutableStateOf<String?>(null)
//
//    private val firebaseAnalytics = Firebase.analytics
//    private val remoteConfig = Firebase.remoteConfig
//    private val storage = Firebase.storage
//    private val db = Firebase.firestore
//    var numImagesRequired: Int = 0
//    fun addImage(uri: Uri){
//        if(chosenImageUris.size < numImagesRequired){
//            chosenImageUris.add(uri)
//        }
//    }
//    fun removeImage(uri: Uri){
//        chosenImageUris.remove(uri)
//    }
//
//    fun canSave(): Boolean{
//        return chosenImageUris.size == numImagesRequired && gameName.value.trim().length >=3
//    }
//
//    fun saveDataToFirebase() {
//        val name = gameName.value.trim()
//        if(name.isBlank())  return
//
//        isUploading.value = true
//        uploadProgress.value = true
//        errorMessage.value = null
//
//        firebaseAnalytics.logEvent("creation_save_attempt"){
//            param("game_name", name)
//        }
//
//        viewModelScope.launch {
//            try {
//                val existing = db.collection("games").document(name).get()
//                if(existing.data !=null){
//                    showNameTakenDialog.value = true
//                    isUploading.value = false
//                    return@launch
//                }
//
//                handleImageUploading(name)
//            } catch(e: Exception){
//                Log.e(TAG, "Error saving data to Firebase", e)
//                errorMessage.value ="Error saving data: ${e.message}"
//                isUploading.value = false
//            }
//        }
//    }
//
//    private suspend fun handleImageUploading(gameName: String){
//        val uploadedImageUrls = mutableListOf<String>()
//
//        for ((index, photoUri) in chosenImageUris.withIndex()){
//            try {
//                val imageBytes = getImageByteArray(photoUri)
//                val filePath = "images/$gameName/${System.currentTimeMillis()}-$index.jpg"
//                val photoRef = storage.reference.child(filePath)
//
//                val uploadTask = photoRef.putBytes(imageBytes).await()
//                Log.i(TAG, "uploaded${uploadTask.bytesTransferred} bytes for ${photoUri}")
//
//                val downloadUrll = photoRef.downloadUrl.await().toString()
//                uploadedImageUrls.add(downloadUrll)
//
//                uploadProgress.value = ((uploadedImageUrls.size.toFloat()) / chosenImageUris) * 100).toInt()
//            } catch(e: Exception) {
//                Log.e(TAG, "Error uploading image", e)
//                errorMessage.value = "Failed to upload image: ${e.message}"
//                isUploading.value = false
//                return
//            }
//        }
//
//        handleAllImagesUploaded(gameName, uploadedImageUrls)
//    }
//
//    private suspend fun handleAllImagesUploaded(gameName: String, imageUrls: List<String>){
//        try {
//            db.collection("games").document(gameName)
//                .set(mapOf("images" to imageUrls)).await()
//
//            firebaseAnalytics.logEvent("creation_save_success") {
//                param("game_name", gameName)
//            }
//            Log.i(TAG, "Succesfully created game $gameName")
//            Toast.makeText(context, "Game '$gameName' created sucesfully!", Toast.LENGTH_SHORT).show()
//
//            isUploading.value = false
//            uploadDone.value = true
//        } catch(e: Exception){
//            Log.e(TAG, "Error finalizing game creation", e)
//            errorMessage.value = "Faileed to save game ${e.message}"
//            isUploading.value = false
//        }
//    }
//
//    private fun getImageByteArray(photoUri: Uri): ByteArray {
//        val originalBitmap: Bitmap = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P){
//            val source = ImageDecoder.createSource(context.contentResolver, photoUri)
//            ImageDecoder.decodeBitmap(source)
//        } else {
//            MediaStore.Images.Media.getBitmap(context.contentResolver, photoUri)
//        }
//
//        Log.i(TAG, "Original width ${originalBitmap.width}, height ${originalBitmap.height}")
//
//        val scaledHeight = remoteConfig.getLong("scaled_height").toInt().takeIf { it > 0 } ?: 250
//        val compressQuality = remoteConfig.getLong("compress_quality").toInt().takeIf { it > 0 } ?: 70
//
//        val scaledBitmap = BitmapScaler.scaleToFitHeight(Bitmap, scaledHeight)
//        Log.i(TAG, "Scaled width ${scaledBitmap.width}, height ${scaledBitmap.height}")
//
//        val stream = ByteArrayOutputStream()
//        scaledBitmap.compress(Bitmap.CompressFormat.JPEG, compressQuality, stream)
//        return stream.toByteArray()
//    }
//}