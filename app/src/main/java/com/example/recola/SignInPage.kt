package com.example.recola

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController

@Composable
fun SignInPage(nav: NavController) {
    Column(Modifier.padding(16.dp)) {
        Text("Sign in / From Nav Bar", style = MaterialTheme.typography.titleLarge)
        Spacer(Modifier.height(12.dp))
        OutlinedTextField(value = "", onValueChange = {}, label = { Text("Email") })
        OutlinedTextField(value = "", onValueChange = {}, label = { Text("Password") })
        Spacer(Modifier.height(12.dp))
        Button(onClick = { nav.popBackStack() }) { Text("Done") }
    }
}