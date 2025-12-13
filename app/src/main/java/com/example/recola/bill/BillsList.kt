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
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import com.example.recola.bill.data.BillEntity
import com.example.recola.bill.data.BillWithPropertyAndSupplier
import com.example.recola.property.getBitmap

@Composable
fun BillsList(viewModel: BillViewModel, navController: NavController) {
    val bills by viewModel.bills.collectAsState(initial = emptyList())
    Button(onClick = { navController.navigate("bills/add") }, modifier = Modifier.fillMaxWidth().padding(16.dp, 8.dp, 16.dp, 0.dp)) {
        Text("Add Bill")
    }
    LazyColumn(
        modifier = Modifier
            .fillMaxWidth()
            .padding(16.dp),
        contentPadding = PaddingValues(vertical = 8.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        bills.forEach { bill ->
            item {
                BillCard(viewModel, bill)
            }
        }
    }
}

@Composable
private fun BillCard(viewModel: BillViewModel, bill: BillWithPropertyAndSupplier) {
    var isExpanded by remember { mutableStateOf(false) }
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
            Text(text = "Property: ${bill.property.addressLine1} ${bill.property.addressLine2}")
            Text(text = "Utility: ${bill.bill.utility}")
            Text(text = "Amount: £${bill.bill.amount}")
            Text(text = "Due Date: ${bill.bill.dueDate}")
            Text(text = "Status: ${if (bill.bill.isPaid) "Paid" else "Unpaid"}")
            if (isExpanded) {
                Spacer(Modifier.height(8.dp))
                // --- Invoice Button ---
                Button(
                    onClick = { /* TODO: Implement invoice issuing */ },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("Issue Invoice")
                }
                Spacer(Modifier.height(8.dp))
                var editedAmount by remember { mutableDoubleStateOf(bill.bill.amount) }

                OutlinedTextField(
                    value = editedAmount.toString(),
                    onValueChange = { newValue ->
                        editedAmount = newValue.toDoubleOrNull() ?: bill.bill.amount
                    },
                    label = { Text("Amount") },
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(Modifier.height(8.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.End
                ) {
                    Button(
                        onClick = {
                            viewModel.updateBill(
                                bill.bill.copy(isPaid = true)
                            )
                            isExpanded = false
                          },
                        modifier = Modifier.padding(end = 8.dp)
                    ) {
                        Text("Mark Paid")
                    }
                    Button(
                        onClick = {
                            viewModel.updateBill(
                                bill.bill.copy(amount = editedAmount)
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
