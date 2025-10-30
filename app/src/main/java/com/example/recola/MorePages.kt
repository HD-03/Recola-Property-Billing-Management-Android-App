package com.example.recola

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import androidx.compose.ui.Alignment
import androidx.compose.ui.graphics.Color
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Send

import androidx.compose.material.icons.filled.History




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
    val tenants = listOf("Alice Johnson", "Ben Smith", "Charlie Green")
    val bills = listOf("Electricity", "Water", "Internet")
    val suppliers = mapOf(
        "Electricity" to "Sheffield Power Co.",
        "Water" to "Yorkshire Water",
        "Internet" to "BT Broadband"
    )

    val billSplits = remember { mutableStateListOf(0.33f, 0.33f, 0.34f) }
    val textSplits = remember { mutableStateListOf("33%", "33%", "34%") }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
            .verticalScroll(rememberScrollState())
    ) {
        Text(
            "Tenants & Bills (Property $propertyId)",
            style = MaterialTheme.typography.titleLarge
        )
        Spacer(Modifier.height(16.dp))

        Card(
            modifier = Modifier
                .fillMaxWidth()
                .height(180.dp),
            colors = CardDefaults.cardColors(containerColor = Color(0xFFE0E0E0))
        ) {
            Box(contentAlignment = Alignment.Center, modifier = Modifier.fillMaxSize()) {
                Text("Map / Geolocation Area", color = Color.DarkGray)
            }
        }

        Spacer(Modifier.height(16.dp))

        Text("Property Details", style = MaterialTheme.typography.titleMedium)
        Spacer(Modifier.height(8.dp))
        Text("Address: 12 West Street, Sheffield S1 4GH")
        Text("Description: Spacious 2-bedroom flat located near city centre.")
        Spacer(Modifier.height(16.dp))

        Text("Utility Suppliers", style = MaterialTheme.typography.titleMedium)
        Spacer(Modifier.height(8.dp))
        suppliers.forEach { (utility, supplier) ->
            Text("$utility: $supplier", style = MaterialTheme.typography.bodyMedium)
        }

        Spacer(Modifier.height(16.dp))

        Text("Current Tenants", style = MaterialTheme.typography.titleMedium)
        Spacer(Modifier.height(8.dp))
        tenants.forEach { tenant ->
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 4.dp),
                shape = RoundedCornerShape(12.dp),
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
            ) {
                Column(Modifier.padding(12.dp)) {
                    Text(tenant, style = MaterialTheme.typography.bodyLarge)
                    Text(
                        "Status: Active",
                        style = MaterialTheme.typography.bodySmall,
                        color = Color.Gray
                    )
                }
            }
        }

        Spacer(Modifier.height(16.dp))

        Text("Bills", style = MaterialTheme.typography.titleMedium)
        Spacer(Modifier.height(8.dp))
        bills.forEachIndexed { idx, bill ->
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 4.dp),
                shape = RoundedCornerShape(12.dp),
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
            ) {
                Column(Modifier.padding(12.dp)) {
                    Text(bill, style = MaterialTheme.typography.bodyLarge)
                    Text("Supplier: ${suppliers[bill]}", style = MaterialTheme.typography.bodySmall)

                    Spacer(Modifier.height(8.dp))

                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Slider(
                            value = billSplits[idx],
                            onValueChange = {
                                billSplits[idx] = it
                                textSplits[idx] = "${(it * 100).toInt()}%"
                            },
                            valueRange = 0f..1f,
                            modifier = Modifier.weight(1f)
                        )
                        Spacer(Modifier.width(8.dp))
                        OutlinedTextField(
                            value = textSplits[idx],
                            onValueChange = { textSplits[idx] = it },
                            modifier = Modifier.width(80.dp),
                            singleLine = true,
                            label = { Text("Split") }
                        )
                    }
                }
            }
        }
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
    // Form state
    var tenantEmail by remember { mutableStateOf("") }
    var amount by remember { mutableStateOf("") }
    var paymentMethod by remember { mutableStateOf("") }
    var dueDate by remember { mutableStateOf("") }
    var subject by remember { mutableStateOf("") }
    var message by remember { mutableStateOf("") }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp)
    ) {
        // 🏷️ Header
        Text(
            text = "Contact Tenant / Send Payment Request",
            style = MaterialTheme.typography.headlineMedium
        )
        Spacer(Modifier.height(8.dp))
        Text(
            text = "Bill ID: $billId",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )

        Spacer(Modifier.height(16.dp))

        // 🕓 History Button
        OutlinedButton(
            onClick = { nav.navigate("contactHistory") },
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(12.dp)
        ) {
            Icon(Icons.Default.History, contentDescription = "History")
            Spacer(Modifier.width(6.dp))
            Text("View Message History")
        }

        Spacer(Modifier.height(24.dp))

        // 📧 Email form section
        ElevatedCard(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(16.dp),
            elevation = CardDefaults.elevatedCardElevation(defaultElevation = 3.dp)
        ) {
            Column(Modifier.padding(16.dp)) {
                Text("Recipient Info", style = MaterialTheme.typography.titleMedium)
                Spacer(Modifier.height(8.dp))
                OutlinedTextField(
                    value = tenantEmail,
                    onValueChange = { tenantEmail = it },
                    label = { Text("Tenant Email Address") },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true
                )

                Spacer(Modifier.height(16.dp))

                Text("Payment Details", style = MaterialTheme.typography.titleMedium)
                Spacer(Modifier.height(8.dp))
                OutlinedTextField(
                    value = amount,
                    onValueChange = { amount = it },
                    label = { Text("Amount (£)") },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true
                )
                OutlinedTextField(
                    value = paymentMethod,
                    onValueChange = { paymentMethod = it },
                    label = { Text("How to Pay (e.g. Bank Transfer, PayPal)") },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true
                )
                OutlinedTextField(
                    value = dueDate,
                    onValueChange = { dueDate = it },
                    label = { Text("Due Date (e.g. 30-10-2025)") },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true
                )

                Spacer(Modifier.height(16.dp))

                Text("Email Details", style = MaterialTheme.typography.titleMedium)
                Spacer(Modifier.height(8.dp))
                OutlinedTextField(
                    value = subject,
                    onValueChange = { subject = it },
                    label = { Text("Email Subject") },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true
                )
                OutlinedTextField(
                    value = message,
                    onValueChange = { message = it },
                    label = { Text("Message Body") },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(120.dp)
                )
            }
        }

        Spacer(Modifier.height(24.dp))

        // 📨 Send Button
        Button(
            onClick = {
                // TODO: send constructed email logic
                // Example: email constructed from the above fields
                nav.popBackStack()
            },
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(12.dp)
        ) {
            Icon(Icons.Default.Send, contentDescription = "Send Email")
            Spacer(Modifier.width(8.dp))
            Text("Send Email")
        }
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
