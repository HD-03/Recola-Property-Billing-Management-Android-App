package com.example.recola.landlord

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.runtime.collectAsState


@Composable
fun EditLandlordScreen(
    viewModel: LandlordViewModel,
    onSaved: () -> Unit
) {
    var forename by remember { mutableStateOf("") }
    var surname by remember { mutableStateOf("") }
    var email by remember { mutableStateOf("") }
    var phone by remember { mutableStateOf("") }

    val landlordComplete by viewModel.getLandlordComplete.collectAsState(initial = false)
    val landlord by viewModel.landlord.collectAsState(initial = null)

    var showError by remember { mutableStateOf(false) }

    LaunchedEffect(landlord) {
        landlord?.let {
            forename = it.forename
            surname = it.surname ?: ""
            email = it.emailAddress
            phone = it.phoneNumber ?: ""
        }
    }

    Column(Modifier.Companion.padding(16.dp)) {

        Text("Your Details", style = MaterialTheme.typography.titleLarge)
        Spacer(Modifier.height(16.dp))

        OutlinedTextField(
            value = forename,
            onValueChange = { forename = it },
            label = { Text("Forename") })
        OutlinedTextField(
            value = surname,
            onValueChange = { surname = it },
            label = { Text("Surname") })
        OutlinedTextField(
            value = email,
            onValueChange = { email = it },
            label = { Text("Email") })
        OutlinedTextField(
            value = phone,
            onValueChange = { phone = it },
            label = { Text("Phone Number") })

        if (showError) {
            Text(
                text = "Fill in all the blank fields before saving.",
                color = androidx.compose.material3.MaterialTheme.colorScheme.error,
                modifier = Modifier.padding(vertical = 8.dp)
            )
        }

        Button(
            onClick = {
                if (forename.isBlank() || surname.isBlank() || email.isBlank() || phone.isBlank()) {
                    showError = true
                    return@Button
                }

                viewModel.saveLandlord(
                    forename,
                    surname.takeIf { it.isNotBlank() },
                    email,
                    phone.takeIf { it.isNotBlank() }
                )
                if (!landlordComplete)
                    viewModel.saveLandlordComplete()

                onSaved()
            }
        ) {
            Text("Save")
        }
    }
}
