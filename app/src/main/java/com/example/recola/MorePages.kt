package com.example.recola

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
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

@Composable
fun TenantsAndBillsPage(nav: NavController, propertyId: String) {
    Column(Modifier.padding(16.dp)) {
        Text("Tenants & Bills (Property $propertyId)", style = MaterialTheme.typography.titleLarge)
        Spacer(Modifier.height(12.dp))
        repeat(3) { idx ->
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Text("Bill #${idx + 1}")
                Row {
                    Button(onClick = { nav.navigate("emailRequest/${idx + 1}") }) { Text("Email request") }
                    Spacer(Modifier.width(8.dp))
                    Button(onClick = { /* mark paid later */ }) { Text("Mark paid") }
                }
            }
            Spacer(Modifier.height(8.dp))
        }
        Spacer(Modifier.height(12.dp))
        Button(onClick = { nav.navigate("customRent/$propertyId") }) { Text("Custom rent & bills") }
        Spacer(Modifier.height(12.dp))
        Button(onClick = { nav.popBackStack() }) { Text("Back") }
    }
}

@Composable
fun CustomRentAndBillsPage(nav: NavController, propertyId: String) {
    Column(Modifier.padding(16.dp)) {
        Text("Custom rent & bills (Property $propertyId)", style = MaterialTheme.typography.titleLarge)
        Spacer(Modifier.height(8.dp))
        Text("Here you can later add non-equal split rules, per-tenant charges, etc.")
        Spacer(Modifier.height(12.dp))
        Button(onClick = { nav.popBackStack() }) { Text("Back") }
    }
}

@Composable
fun ContactPage(nav: NavController) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.Center
    ) {
        Text(
            text = "Contact Page",
            style = MaterialTheme.typography.titleLarge
        )
        Spacer(Modifier.height(16.dp))

        Button(
            onClick = { nav.navigate("emailRequest/1") }, // '1' is a placeholder billId
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Go to Email Request Page")
        }

        Spacer(Modifier.height(12.dp))

        Button(
            onClick = { nav.navigate("contactHistory") },
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("View Contact History")
        }
    }
}


@Composable
fun EmailRequestPage(nav: NavController, billId: String) {
    var amount by remember { mutableStateOf("") }
    var howToPay by remember { mutableStateOf("") }
    var dueDate by remember { mutableStateOf("") }
    var tenantEmail by remember { mutableStateOf("") }
    var subject by remember { mutableStateOf("") }

    Column(
        Modifier
            .padding(16.dp)
            .verticalScroll(rememberScrollState())
    ) {
        Text("Email/Bill payment request (Bill $billId)", style = MaterialTheme.typography.titleLarge)
        Spacer(Modifier.height(8.dp))
        OutlinedTextField(tenantEmail, { tenantEmail = it }, label = { Text("Tenant email") }, modifier = Modifier.fillMaxWidth())
        OutlinedTextField(amount, { amount = it }, label = { Text("Amount of pay (£)") }, modifier = Modifier.fillMaxWidth())
        OutlinedTextField(howToPay, { howToPay = it }, label = { Text("How to pay") }, modifier = Modifier.fillMaxWidth())
        OutlinedTextField(dueDate, { dueDate = it }, label = { Text("Due date (e.g. 30-10-2025)") }, modifier = Modifier.fillMaxWidth())
        OutlinedTextField(subject, { subject = it }, label = { Text("Email subject") }, modifier = Modifier.fillMaxWidth())
        Spacer(Modifier.height(12.dp))
        Button(onClick = {
            nav.popBackStack()
        }) { Text("Send") }
        Spacer(Modifier.height(8.dp))
        Button(onClick = { nav.popBackStack() }) { Text("Cancel") }
    }
}

@Composable
fun ContactHistoryPage(nav: NavController) {
    Column(Modifier.padding(16.dp)) {
        Text("History of contacts", style = MaterialTheme.typography.titleLarge)
        Spacer(Modifier.height(8.dp))
        repeat(6) { Text("• Email to Tenant ${it + 1} about Bill ${100 + it}") }
        Spacer(Modifier.height(12.dp))
        Button(onClick = { nav.popBackStack() }) { Text("Back") }
    }
}

@Composable
fun SoundPage(nav: NavController) {
    Column(Modifier.padding(16.dp)) {
        Text("Sound settings", style = MaterialTheme.typography.titleLarge)
        Spacer(Modifier.height(12.dp))
        Button(onClick = { nav.popBackStack() }) { Text("Back") }
    }
}

@Composable
fun AccessibilityPage(nav: NavController) {
    Column(Modifier.padding(16.dp)) {
        Text("Accessibility settings", style = MaterialTheme.typography.titleLarge)
        Spacer(Modifier.height(12.dp))
        Button(onClick = { nav.popBackStack() }) { Text("Back") }
    }
}

@Composable
fun AccountPage(nav: NavController) {
    Column(Modifier.padding(16.dp)) {
        Text("Account", style = MaterialTheme.typography.titleLarge)
        Spacer(Modifier.height(12.dp))
        Button(onClick = { nav.popBackStack() }) { Text("Back") }
    }
}
