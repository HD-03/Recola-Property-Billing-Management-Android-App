package com.example.recola.bill

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableDoubleStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.painter.BitmapPainter
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import com.example.recola.bill.data.InvoiceEntity
import com.example.recola.bill.data.relations.InvoiceWithTenantAndBillAndProperty
import com.example.recola.property.getBitmap

@Composable
fun InvoicesList(viewModel: BillViewModel, navController: NavController) {
    val invoices by viewModel.invoicesWithTenantAndBillAndProperty.collectAsState(initial = emptyList())
    LazyColumn(
        modifier = Modifier
            .fillMaxWidth()
            .padding(16.dp),
        contentPadding = PaddingValues(vertical = 8.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        invoices.forEach { invoice ->
            item {
                InvoiceCard(viewModel, invoice, navController)
            }
        }
    }
}

@Composable
private fun InvoiceCard(viewModel: BillViewModel, invoice: InvoiceWithTenantAndBillAndProperty, navController: NavController) {
    var isExpanded by remember { mutableStateOf(false) }
    val dateFormatter = java.time.format.DateTimeFormatter.ofPattern("dd/MMM/yyyy")
    Card(
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceContainerHigh
        ),
        onClick = { isExpanded = !isExpanded },
        elevation = CardDefaults.cardElevation(defaultElevation = 6.dp),
        modifier = Modifier
            .fillMaxWidth()
            .height(IntrinsicSize.Min)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(text = "Tenant: ${invoice.tenant.forename} ${invoice.tenant.surname}")
            Text(text = "Bill: ${invoice.billWithProperty.bill.utility} for ${invoice.billWithProperty.property.property.addressLine1}, ${invoice.billWithProperty.property.property.postcode}, ${invoice.billWithProperty.bill.dueDate}")
            Text(text = "Amount: £${invoice.invoice.amount}")
            Text(text = "Due Date: ${invoice.invoice.dueDate.format(dateFormatter)}")
            Text(text = "Status: ${if (invoice.invoice.isPaid) "Paid" else "Unpaid"}")
            if (isExpanded) {
                Spacer(Modifier.height(8.dp))
                var editedAmount by remember { mutableDoubleStateOf(invoice.invoice.amount) }

                OutlinedTextField(
                    value = editedAmount.toString(),
                    onValueChange = { newValue ->
                        editedAmount = newValue.toDoubleOrNull() ?: invoice.invoice.amount
                    },
                    label = { Text("Amount") },
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(Modifier.height(8.dp))
                var editedNotes by remember { mutableStateOf(invoice.invoice.notes ?: "") }
                OutlinedTextField(
                    value = editedNotes,
                    onValueChange = { editedNotes = it },
                    label = { Text("Notes") },
                    modifier = Modifier.fillMaxWidth()
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.End
                ) {
                    Button(
                        onClick = {
                            viewModel.updateInvoice(
                                invoice.invoice.copy(isPaid = true)
                            )
                            isExpanded = false
                        },
                        modifier = Modifier.padding(end = 8.dp)
                    ) {
                        Text("Mark Paid")
                    }
                    Button(
                        onClick = {
                            viewModel.updateInvoice(
                                invoice.invoice.copy(amount = editedAmount, notes = editedNotes)
                            )
                            isExpanded = false
                        }
                    ) {
                        Text("Save")
                    }
                }
            }
        }
    }
}
