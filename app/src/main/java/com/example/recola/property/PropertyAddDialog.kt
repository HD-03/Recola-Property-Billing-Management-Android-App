package com.example.recola.property

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.input.TextFieldLineLimits
import androidx.compose.foundation.text.input.rememberTextFieldState
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.OutlinedTextField
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.lifecycle.viewmodel.compose.viewModel

@Composable
fun PropertyAddDialog(viewModel: PropertyViewModel,
                      onDismissRequest: () -> Unit,
                      onSubmit: (newProperty: PropertyInputState) -> Unit) {
    Dialog(onDismissRequest = { onDismissRequest() }) {
        Card(modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(16.dp)) {
            Column(modifier = Modifier.fillMaxWidth().padding(16.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                Text("Add Property", fontWeight = FontWeight.Bold)
                Spacer(Modifier.height(8.dp))
                val addressLine1State = rememberTextFieldState()
                OutlinedTextField(
                    state = addressLine1State,
                    placeholder = { Text("221B, Baker Street") },
                    label = { Text("Address Line 1") }
                )
                val addressLine2State = rememberTextFieldState()
                OutlinedTextField(
                    state = addressLine2State,
                    placeholder = { Text("Marylebone, London")},
                    label = { Text("Address line 2") }
                )
                val postcodeState = rememberTextFieldState()
                OutlinedTextField(
                    state = postcodeState,
                    placeholder = { Text("NW1 6XE") },
                    label = { Text("Postcode") }
                )
                val notesState = rememberTextFieldState()
                OutlinedTextField(
                    state = notesState,
                    placeholder = { Text("Additional notes...") },
                    label = { Text("Notes") },
                    lineLimits = TextFieldLineLimits.MultiLine(4)
                )
                val imageUri = rememberSaveable { mutableStateOf<Uri?>(null) }
                ImagePicker(onImagePicked = { uri -> imageUri.value = uri })

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 16.dp),
                    horizontalArrangement = Arrangement.End
                ) {
                    Button(onClick = {
                        onSubmit(
                            PropertyInputState(
                                addressLine1 = addressLine1State.text.toString(),
                                addressLine2 = addressLine2State.text.toString(),
                                postcode = postcodeState.text.toString(),
                                notes = notesState.text.toString(),
                                imageUri = imageUri.value,
                                latitude = null,
                                longitude = null
                            )
                        )
                        onDismissRequest()
                    }) {
                        Text("Add")
                    }
                    Spacer(Modifier.width(8.dp))
                    OutlinedButton(onClick = { onDismissRequest() }) {
                        Text("Cancel")
                    }
                }
            }
        }
    }
}

@Composable
fun ImagePicker(onImagePicked : (Uri?) -> Unit) {
    val pickImageLauncher = rememberLauncherForActivityResult(ActivityResultContracts.GetContent()) { uri: Uri? ->
        onImagePicked(uri)
    }

    Button(onClick = { pickImageLauncher.launch("image/*") }) {
        Text("Pick Image")
    }

}

data class PropertyInputState(
    val addressLine1: String = "",
    val addressLine2: String = "",
    val postcode: String = "",
    val notes: String = "",
    val imageUri: Uri? = null,
    val latitude: Double? = null,
    val longitude: Double? = null
)