package com.example.recola.bill

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import kotlin.collections.component1
import kotlin.collections.component2


@Composable
fun BillsScreen(navController: NavController) {
    data class Bill(
        val id: Int,
        val utility: String,
        val amount: String,
        val dueDate: String,
        val isPaid: Boolean,
        val isOverdue: Boolean
    )

    val allBills = remember {
        listOf(
            Bill(1, "Electricity", "£65.00", "15-10-2025", isPaid = false, isOverdue = true),
            Bill(2, "Electricity", "£72.00", "10-09-2025", isPaid = true, isOverdue = false),
            Bill(3, "Water", "£30.50", "05-10-2025", isPaid = false, isOverdue = true),
            Bill(4, "Water", "£28.00", "12-08-2025", isPaid = true, isOverdue = false),
            Bill(5, "Internet", "£45.00", "20-10-2025", isPaid = false, isOverdue = false),
            Bill(6, "Internet", "£42.00", "01-09-2025", isPaid = true, isOverdue = false)
        )
    }

    var showUnpaidOnly by remember { mutableStateOf(false) }
    var sortDescending by remember { mutableStateOf(true) }

    fun parseDate(dateString: String): LocalDate {
        return try {
            val formatter = DateTimeFormatter.ofPattern("dd-MM-yyyy")
            LocalDate.parse(dateString, formatter)
        } catch (e: Exception) {
            LocalDate.MIN
        }
    }

    val filteredBills = allBills
        .filter { if (showUnpaidOnly) !it.isPaid else true }
        .sortedBy { parseDate(it.dueDate) }
        .let { if (sortDescending) it.reversed() else it }

    val billsByUtility = filteredBills.groupBy { it.utility }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
            .verticalScroll(rememberScrollState())
    ) {
        Text("Bills Overview", style = MaterialTheme.typography.titleLarge)
        Spacer(Modifier.height(12.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Switch(
                    checked = showUnpaidOnly,
                    onCheckedChange = { showUnpaidOnly = it }
                )
                Spacer(Modifier.width(8.dp))
                Text(if (showUnpaidOnly) "Showing Unpaid Bills" else "Showing All Bills")
            }

            Button(
                onClick = { sortDescending = !sortDescending },
                shape = RoundedCornerShape(8.dp)
            ) {
                val sortText = if (sortDescending) "Sort: Newest ↓" else "Sort: Oldest ↑"
                Text(sortText)
            }
        }

        Spacer(Modifier.height(16.dp))

        billsByUtility.forEach { (utility, bills) ->
            Text(
                text = utility,
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.primary
            )
            Spacer(Modifier.height(8.dp))

            bills.forEach { bill ->
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 4.dp),
                    shape = RoundedCornerShape(12.dp),
                    elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                ) {
                    Column(Modifier.padding(12.dp)) {
                        Text("Amount: ${bill.amount}", style = MaterialTheme.typography.bodyLarge)

                        Text(
                            "Due: ${bill.dueDate}",
                            color = if (bill.isOverdue) Color.Red else Color.Gray,
                            style = MaterialTheme.typography.bodyMedium
                        )

                        Text(
                            if (bill.isPaid) "Status: Paid" else "Status: Unpaid",
                            color = if (bill.isPaid) Color(0xFF4CAF50) else Color.Red,
                            style = MaterialTheme.typography.bodySmall
                        )
                    }
                }
            }

            Spacer(Modifier.height(12.dp))
        }

        Spacer(Modifier.height(16.dp))

        Button(
            onClick = { navController.navigate("emailRequest/1") },
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(8.dp)
        ) {
            Text("Send Email Request")
        }
    }
}

