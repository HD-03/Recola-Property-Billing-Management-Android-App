package com.example.recola.property.mapLocation

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import com.example.recola.property.PropertyViewModel
import com.example.recola.property.data.PropertyEntity

@Composable
fun AddPropertyScreen(viewModel: PropertyViewModel, navController: NavController) {
    var address1 by remember { mutableStateOf("") }
    var address2 by remember { mutableStateOf("") }
    var postcode by remember { mutableStateOf("") }
    var notes by remember { mutableStateOf("") }

    val selectedLat by viewModel.selectedLat.collectAsState()
    val selectedLng by viewModel.selectedLng.collectAsState()

    val autoAddress1 by viewModel.incomingAddress1.collectAsState()
    val autoPostcode by viewModel.incomingPostcode.collectAsState()
    LaunchedEffect(autoAddress1) {
        if (address1.isBlank() && !autoAddress1.isNullOrBlank()) {
            address1 = autoAddress1!!
        }
    }

    LaunchedEffect(autoPostcode) {
        if (postcode.isBlank() && !autoPostcode.isNullOrBlank()) {
            postcode = autoPostcode!!
        }
    }
    //for house image selection from gallery
    val context = LocalContext.current
    var selectedImageUri by remember { mutableStateOf<Uri?>(null) }
    val imagePickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri: Uri? ->
        uri?.let {
            try {
                val inputStream = context.contentResolver.openInputStream(it)
                val fileName = "property_${System.currentTimeMillis()}.jpg"
                val file = java.io.File(context.filesDir, fileName)

                inputStream?.use { input ->
                    file.outputStream().use { output ->
                        input.copyTo(output)
                    }
                }

                selectedImageUri = Uri.fromFile(file)
            } catch (e: Exception) {
                selectedImageUri = null
            }
        }
    }

    Column(modifier = Modifier.padding(16.dp)) {

        Text("Add Property", style = MaterialTheme.typography.headlineSmall)

        Spacer(Modifier.height(16.dp))

        OutlinedTextField(
            value = address1,
            onValueChange = { address1 = it },
            label = { Text("Address Line 1") },
            modifier = Modifier.fillMaxWidth()
        )

        OutlinedTextField(
            value = address2,
            onValueChange = { address2 = it },
            label = { Text("Address Line 2 (optional)") },
            modifier = Modifier.fillMaxWidth()
        )

        OutlinedTextField(
            value = postcode,
            onValueChange = { postcode = it },
            label = { Text("Postcode") },
            modifier = Modifier.fillMaxWidth()
        )

        OutlinedTextField(
            value = notes,
            onValueChange = { notes = it },
            label = { Text("Notes (optional)") },
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(Modifier.height(16.dp))

        Button(
            onClick = { imagePickerLauncher.launch("image/*") },
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Select Property Image")
        }

        Spacer(Modifier.height(16.dp))

        Button(
            onClick = { navController.navigate("map_select") },
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Select Location on Map")
        }

        if (selectedLat != null && selectedLng != null) {
            Text("Location selected ✓")
        }

        Spacer(Modifier.height(24.dp))

        Button(
            onClick = {
                val newProperty = PropertyEntity(
                    propertyId = 0,
                    addressLine1 = address1,
                    addressLine2 = address2,
                    postcode = postcode,
                    imagePath = selectedImageUri?.path,
                    notes = notes,
                    latitude = selectedLat,
                    longitude = selectedLng
                )

                viewModel.insertProperty(newProperty)
                navController.popBackStack()
            },
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Save Property")
        }
    }

}
