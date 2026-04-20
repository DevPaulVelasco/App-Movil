package com.pvcc.cuttrack2024.ui.screens

import android.app.DatePickerDialog
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.rememberAsyncImagePainter
import com.pvcc.cuttrack2024.data.SessionManager
import com.pvcc.cuttrack2024.data.network.RetrofitClient
import kotlinx.coroutines.launch
import okhttp3.MediaType.Companion.toMediaTypeOrNull
import okhttp3.MultipartBody
import okhttp3.RequestBody.Companion.asRequestBody
import okhttp3.RequestBody.Companion.toRequestBody
import java.io.File
import java.io.FileOutputStream
import java.util.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddCorteScreen(onBack: () -> Unit, onCorteAdded: () -> Unit) {
    var estilo by remember { mutableStateOf("") }
    var precio by remember { mutableStateOf("") }
    var fechaCorte by remember { mutableStateOf("") }
    var imageUri by remember { mutableStateOf<Uri?>(null) }
    var isLoading by remember { mutableStateOf(false) }
    var errorMessage by remember { mutableStateOf<String?>(null) }

    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val sessionManager = remember { SessionManager(context) }
    val user = sessionManager.getUser()

    val launcher = rememberLauncherForActivityResult(ActivityResultContracts.GetContent()) { uri -> imageUri = uri }

    val calendar = Calendar.getInstance()
    val datePickerDialog = DatePickerDialog(context, { _, y, m, d -> 
        val monthStr = if (m + 1 < 10) "0${m + 1}" else "${m + 1}"
        val dayStr = if (d < 10) "0$d" else "$d"
        fechaCorte = "$y-$monthStr-$dayStr" 
    },
        calendar.get(Calendar.YEAR), calendar.get(Calendar.MONTH), calendar.get(Calendar.DAY_OF_MONTH))
    
    // Bloquear fechas futuras en el selector
    datePickerDialog.datePicker.maxDate = System.currentTimeMillis()

    Scaffold(
        topBar = {
            CenterAlignedTopAppBar(
                title = { Text("NUEVO CORTE", style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold, letterSpacing = 2.sp)) },
                navigationIcon = { 
                    IconButton(onClick = onBack) { 
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Volver") 
                    } 
                }
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .verticalScroll(rememberScrollState())
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Image Picker Section
            Box(
                modifier = Modifier
                    .size(180.dp)
                    .clip(RoundedCornerShape(24.dp))
                    .background(MaterialTheme.colorScheme.surfaceVariant)
                    .border(2.dp, MaterialTheme.colorScheme.outlineVariant, RoundedCornerShape(24.dp))
                    .padding(4.dp),
                contentAlignment = Alignment.Center
            ) {
                if (imageUri != null) {
                    Image(
                        painter = rememberAsyncImagePainter(imageUri),
                        contentDescription = null,
                        modifier = Modifier.fillMaxSize().clip(RoundedCornerShape(20.dp)),
                        contentScale = ContentScale.Crop
                    )
                } else {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Icon(Icons.Default.AddPhotoAlternate, contentDescription = null, modifier = Modifier.size(48.dp), tint = MaterialTheme.colorScheme.onSurfaceVariant)
                        Text("Añadir Foto", style = MaterialTheme.typography.labelMedium)
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            TextButton(onClick = { launcher.launch("image/*") }) {
                Text(if (imageUri == null) "Subir una foto del corte" else "Cambiar foto", fontWeight = FontWeight.SemiBold)
            }

            Spacer(modifier = Modifier.height(32.dp))

            // Form Fields
            OutlinedTextField(
                value = estilo,
                onValueChange = { estilo = it },
                label = { Text("Estilo de corte") },
                placeholder = { Text("Ej: Fade, Pompadour...") },
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                leadingIcon = { Icon(Icons.Default.ContentCut, null) }
            )

            Spacer(modifier = Modifier.height(16.dp))

            OutlinedTextField(
                value = precio,
                onValueChange = { precio = it },
                label = { Text("Precio") },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                leadingIcon = { Icon(Icons.Default.AttachMoney, null) },
                prefix = { Text("$") }
            )

            Spacer(modifier = Modifier.height(16.dp))

            OutlinedCard(
                onClick = { datePickerDialog.show() },
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.outlinedCardColors(containerColor = Color.Transparent)
            ) {
                Row(
                    modifier = Modifier.padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(Icons.Default.CalendarToday, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                    Spacer(modifier = Modifier.width(12.dp))
                    Text(
                        text = if (fechaCorte.isEmpty()) "Seleccionar Fecha" else "Fecha: $fechaCorte",
                        style = MaterialTheme.typography.bodyLarge,
                        color = if (fechaCorte.isEmpty()) MaterialTheme.colorScheme.onSurfaceVariant else MaterialTheme.colorScheme.onSurface
                    )
                }
            }

            Spacer(modifier = Modifier.height(48.dp))

            if (errorMessage != null) {
                Surface(
                    color = MaterialTheme.colorScheme.errorContainer,
                    shape = RoundedCornerShape(8.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = errorMessage!!, 
                        color = MaterialTheme.colorScheme.onErrorContainer, 
                        style = MaterialTheme.typography.bodySmall,
                        modifier = Modifier.padding(12.dp)
                    )
                }
                Spacer(modifier = Modifier.height(16.dp))
            }

            Button(
                onClick = {
                    if (user != null && fechaCorte.isNotEmpty()) {
                        scope.launch {
                            isLoading = true
                            errorMessage = null
                            try {
                                // Limpiamos el precio de caracteres no numéricos (como el $)
                                val cleanPrecio = precio.replace(Regex("[^0-9.]"), "").ifEmpty { "0" }
                                
                                val userIdBody = user.id.toString().toRequestBody("text/plain".toMediaTypeOrNull())
                                val estiloBody = estilo.toRequestBody("text/plain".toMediaTypeOrNull())
                                val precioBody = cleanPrecio.toRequestBody("text/plain".toMediaTypeOrNull())
                                val fechaBody = fechaCorte.toRequestBody("text/plain".toMediaTypeOrNull())
                                
                                var imagePart: MultipartBody.Part? = null
                                imageUri?.let { uri ->
                                    val file = getCompressedFileFromUri(context, uri)
                                    if (file != null) {
                                        imagePart = MultipartBody.Part.createFormData(
                                            "imagen", 
                                            file.name, 
                                            file.asRequestBody("image/jpeg".toMediaTypeOrNull())
                                        )
                                    }
                                }
                                
                                val response = RetrofitClient.apiService.addCorte(userIdBody, estiloBody, precioBody, fechaBody, imagePart)
                                if (response.isSuccessful) {
                                    onCorteAdded()
                                } else {
                                    val errorBody = response.errorBody()?.string() ?: "Error desconocido"
                                    errorMessage = "Error del servidor: $errorBody"
                                }
                            } catch (e: Exception) { 
                                errorMessage = "Error de conexión: ${e.localizedMessage}" 
                            } finally { 
                                isLoading = false 
                            }
                        }
                    } else {
                        errorMessage = "Por favor selecciona una fecha"
                    }
                },
                modifier = Modifier.fillMaxWidth().height(56.dp),
                shape = RoundedCornerShape(16.dp),
                enabled = !isLoading
            ) {
                if (isLoading) {
                    CircularProgressIndicator(modifier = Modifier.size(24.dp), color = Color.White)
                } else {
                    Text("GUARDAR REGISTRO", fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}

fun getCompressedFileFromUri(context: android.content.Context, uri: Uri): File? {
    return try {
        val inputStream = context.contentResolver.openInputStream(uri)
        val bitmap = BitmapFactory.decodeStream(inputStream)
        inputStream?.close()

        val file = File(context.cacheDir, "corte_${System.currentTimeMillis()}.jpg")
        val outputStream = FileOutputStream(file)
        bitmap.compress(Bitmap.CompressFormat.JPEG, 60, outputStream)
        outputStream.flush()
        outputStream.close()
        file
    } catch (e: Exception) {
        e.printStackTrace()
        null
    }
}
