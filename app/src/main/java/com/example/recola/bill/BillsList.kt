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
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.filled.DateRange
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import com.example.recola.bill.data.relations.BillWithPropertyAndTenantsAndSupplier
import com.example.recola.property.getBitmap
import java.time.LocalDate
import java.time.format.DateTimeFormatter

@Composable
fun BillsList(viewModel: BillViewModel, navController: NavController) {
    val bills by viewModel.bills.collectAsState(initial = emptyList())
    Button(onClick = { navController.navigate("bills/add") }, modifier = Modifier
        .fillMaxWidth()
        .padding(16.dp, 8.dp, 16.dp, 0.dp)) {
        Text("Add Bill")
    }
    LazyColumn(
        modifier = Modifier
            .fillMaxWidth()
            .padding(16.dp),
        contentPadding = PaddingValues(vertical = 8.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Text("Outstanding Bills", style = MaterialTheme.typography.titleMedium)
        }
        bills.filter { !it.bill.isPaid }.forEach { bill ->
            item {
                BillCard(viewModel, bill, navController)
            }
        }
        item {
            Text("Paid Bills", style = MaterialTheme.typography.titleMedium)
        }
        bills.filter { it.bill.isPaid }.forEach { bill ->
            item {
                BillCard(viewModel, bill, navController)
            }
            }
    }
}

@Composable
private fun BillCard(viewModel: BillViewModel, bill: BillWithPropertyAndTenantsAndSupplier, navController: NavController) {
    var isExpanded by remember { mutableStateOf(false) }
    val dateFormatter = DateTimeFormatter.ofPattern("dd, MMM, yyyy")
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
            Text(text = "Property: ${bill.property.property.addressLine1} ${bill.property.property.addressLine2}")
            Text(text = "Utility: ${bill.bill.utility}")
            Text(text = "Supplier: ${bill.supplier.name}")
            Text(text = "Amount: £${bill.bill.amount}")
            Row() {
                Text(text = "Due Date: ${bill.bill.dueDate.format(dateFormatter)}", modifier = Modifier.weight(1f))
                if (bill.bill.dueDate.isBefore(LocalDate.now()) && !bill.bill.isPaid) {
                    Text(text = "Overdue", color = MaterialTheme.colorScheme.error, textAlign = TextAlign.End)
                }
            }
            if (bill.bill.isPaid) {
                Text(text = "Paid", color = MaterialTheme.colorScheme.primary)
            } else {
                Text(text = "Unpaid", color = MaterialTheme.colorScheme.error)
            }
            if (isExpanded) {
                Spacer(Modifier.height(8.dp))

                // Test is there is an image to show
                if (bill.bill.imagePath != null) {
                    val bitmap = getBitmap(bill.bill.imagePath)
                    if (bitmap != null) {
                        val painter = BitmapPainter(bitmap.asImageBitmap())
                        Image(
                            painter = painter,
                            contentDescription = "Bill Image",
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 8.dp)
                        )
                    }
                }

                Button(
                    onClick = { navController.navigate("bills/invoices/add/${bill.bill.billId}") },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("Issue Invoice")
                }
                Spacer(Modifier.height(8.dp))
                var amountInput by remember { mutableDoubleStateOf(bill.bill.amount) }

                OutlinedTextField(
                    value = if (amountInput == 0.0) "" else amountInput.toString(),
                    onValueChange = { newValue ->
                        val parsedValue = newValue.toDoubleOrNull() ?: 0.0
                        amountInput = when {
                            parsedValue < 0.0 -> 0.0
                            else -> parsedValue
                        }
                    },
                    label = {
                        val maxRemaining = null
                        Text("Amount")
                    },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(Modifier.height(8.dp))
                val dateFormatter = DateTimeFormatter.ofPattern("dd, MMM, yyyy")
                var editedDueDate by remember { mutableStateOf(bill.bill.dueDate) }
                var showDueDatePicker by remember { mutableStateOf(false) }
                var editedReminderDate by remember { mutableStateOf(bill.bill.reminderDate) }
                var showReminderDatePicker by remember { mutableStateOf(false) }
                OutlinedTextField(
                    value = editedDueDate.format(dateFormatter) ?: "",
                    onValueChange = {},
                    label = { Text("Due Date") },
                    modifier = Modifier.fillMaxWidth(),
                    readOnly = true,
                    trailingIcon = {
                        androidx.compose.material3.IconButton(onClick = { showDueDatePicker = true }) {
                            androidx.compose.material3.Icon(
                                imageVector = androidx.compose.material.icons.Icons.Filled.DateRange,
                                contentDescription = "Pick date"
                            )
                        }
                    }
                )
                if (showDueDatePicker) {
                    val context = LocalContext.current
                    val calendar = java.util.Calendar.getInstance()
                    android.app.DatePickerDialog(
                        context,
                        { _, year, month, dayOfMonth ->
                            // month returned by DatePickerDialog is 0-based, LocalDate month is 1-based
                            editedDueDate = LocalDate.of(year, month + 1, dayOfMonth)
                            showDueDatePicker = false
                        },
                        calendar.get(java.util.Calendar.YEAR),
                        calendar.get(java.util.Calendar.MONTH),
                        calendar.get(java.util.Calendar.DAY_OF_MONTH)
                    ).apply { setOnCancelListener { showDueDatePicker = false } }.show()
                }
                Spacer(Modifier.height(8.dp))
                OutlinedTextField(
                    value = editedReminderDate.format(dateFormatter) ?: "",
                    onValueChange = {},
                    label = { Text("Reminder Date") },
                    modifier = Modifier.fillMaxWidth(),
                    readOnly = true,
                    trailingIcon = {
                        androidx.compose.material3.IconButton(onClick = { showReminderDatePicker = true }) {
                            androidx.compose.material3.Icon(
                                imageVector = androidx.compose.material.icons.Icons.Filled.DateRange,
                                contentDescription = "Pick date"
                            )
                        }
                    }
                )
                if (showReminderDatePicker) {
                    val context = LocalContext.current
                    val calendar = java.util.Calendar.getInstance()
                    android.app.DatePickerDialog(
                        context,
                        { _, year, month, dayOfMonth ->
                            // month returned by DatePickerDialog is 0-based, LocalDate month is 1-based
                            editedReminderDate = LocalDate.of(year, month + 1, dayOfMonth)
                            showReminderDatePicker = false
                        },
                        calendar.get(java.util.Calendar.YEAR),
                        calendar.get(java.util.Calendar.MONTH),
                        calendar.get(java.util.Calendar.DAY_OF_MONTH)
                    ).apply { setOnCancelListener { showReminderDatePicker = false } }.show()
                }
                Spacer(Modifier.height(8.dp))
                var editedNotes by remember { mutableStateOf(bill.bill.notes ?: "") }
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
                            viewModel.updateBill(
                                bill.bill.copy(isPaid = !bill.bill.isPaid)
                            )
                            isExpanded = false
                          },
                        modifier = Modifier.padding(end = 8.dp)
                    ) {
                        if (bill.bill.isPaid) {
                            Text("Mark as Unpaid")
                        } else {
                            Text("Mark as Paid")
                        }
                    }
                    Button(
                        onClick = {
                            viewModel.updateBill(
                                bill.bill.copy(amount = amountInput, notes = editedNotes, dueDate = editedDueDate, reminderDate = editedReminderDate)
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
