package com.example.recola
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.foundation.layout.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.material.icons.Icons
import androidx.compose.ui.graphics.Color
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.animation.animateContentSize
import androidx.compose.foundation.clickable
import androidx.compose.material.icons.filled.Check
import androidx.compose.ui.unit.sp
import java.time.LocalDate
import java.time.format.DateTimeFormatter



@Composable
fun ThePropertyCard(title: String, address: String, description: String, onClick: () -> Unit) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        onClick = onClick,
        shape = RoundedCornerShape(16.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
    ) {
        Column(Modifier.padding(16.dp)) {
            Text(title, style = MaterialTheme.typography.titleMedium)
            Text(address, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Spacer(Modifier.height(6.dp))
            Text(description, style = MaterialTheme.typography.bodySmall)
        }
    }
}




@Composable
fun TheBillsPage(navController: NavController) {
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




@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TheSuppliersPage(navController: NavController) {
    data class Supplier(
        val id: Int,
        val name: String,
        val utility: String,
        var description: String,
        var contact: String
    )

    val suppliers = remember {
        mutableStateListOf(
            Supplier(1, "Sheffield Power Co.", "Electricity", "Provides domestic and commercial electricity services.", "support@sheffieldpower.co.uk"),
            Supplier(2, "Yorkshire Water", "Water", "Responsible for clean and wastewater management in the region.", "info@yorkshirewater.com"),
            Supplier(3, "BT Broadband", "Internet", "Provides broadband and digital phone connections.", "help@bt.com"),
            Supplier(4, "EcoHeat Ltd.", "Gas", "Specializes in sustainable heating solutions.", "hello@ecoheat.co.uk")
        )
    }

    var selectedUtility by remember { mutableStateOf("All") }
    var expandedFilter by remember { mutableStateOf(false) }

    val filteredSuppliers =
        if (selectedUtility == "All") suppliers else suppliers.filter { it.utility == selectedUtility }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
            .verticalScroll(rememberScrollState())
    ) {
        Text("Suppliers", style = MaterialTheme.typography.titleLarge)
        Spacer(Modifier.height(16.dp))

        ExposedDropdownMenuBox(
            expanded = expandedFilter,
            onExpandedChange = { expandedFilter = !expandedFilter }
        ) {
            OutlinedTextField(
                value = selectedUtility,
                onValueChange = {},
                readOnly = true,
                label = { Text("Filter by Utility") },
                trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expandedFilter) },
                modifier = Modifier
                    .menuAnchor()
                    .fillMaxWidth()
            )

            ExposedDropdownMenu(
                expanded = expandedFilter,
                onDismissRequest = { expandedFilter = false }
            ) {
                listOf("All", "Electricity", "Water", "Internet", "Gas").forEach { option ->
                    DropdownMenuItem(
                        text = { Text(option) },
                        onClick = {
                            selectedUtility = option
                            expandedFilter = false
                        }
                    )
                }
            }
        }

        Spacer(Modifier.height(16.dp))

        filteredSuppliers.forEachIndexed { index, supplier ->
            var expanded by remember { mutableStateOf(false) }
            var editedDescription by remember { mutableStateOf(supplier.description) }
            var editedContact by remember { mutableStateOf(supplier.contact) }

            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 6.dp)
                    .animateContentSize()
                    .clickable { expanded = !expanded },
                shape = RoundedCornerShape(12.dp),
                elevation = CardDefaults.cardElevation(defaultElevation = 3.dp)
            ) {
                Column(Modifier.padding(16.dp)) {
                    Text(
                        text = supplier.name,
                        style = MaterialTheme.typography.titleMedium
                    )
                    Spacer(Modifier.height(4.dp))
                    Text(
                        text = "Utility: ${supplier.utility}",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.primary
                    )

                    if (expanded) {
                        Spacer(Modifier.height(8.dp))
                        OutlinedTextField(
                            value = editedDescription,
                            onValueChange = { editedDescription = it },
                            label = { Text("Description") },
                            modifier = Modifier.fillMaxWidth()
                        )
                        Spacer(Modifier.height(8.dp))
                        OutlinedTextField(
                            value = editedContact,
                            onValueChange = { editedContact = it },
                            label = { Text("Contact Email") },
                            modifier = Modifier.fillMaxWidth()
                        )

                        Spacer(Modifier.height(8.dp))
                        Row(
                            horizontalArrangement = Arrangement.End,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Button(
                                onClick = {
                                    suppliers[index] = suppliers[index].copy(
                                        description = editedDescription,
                                        contact = editedContact
                                    )
                                    expanded = false
                                }
                            ) {
                                Text("Save")
                            }
                        }
                    }
                }
            }
        }
    }
}



@Composable
fun TheSettingsPage(navController: NavController) {
    var soundEnabled by remember { mutableStateOf(true) }
    var vibrationEnabled by remember { mutableStateOf(false) }
    var volumeLevel by remember { mutableStateOf(0.7f) }

    var darkModeEnabled by remember { mutableStateOf(false) }
    var highContrastEnabled by remember { mutableStateOf(false) }
    var textScale by remember { mutableStateOf(1f) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp)
    ) {
        Text(
            text = "Settings",
            style = MaterialTheme.typography.headlineMedium
        )

        Spacer(Modifier.height(24.dp))

        Text("Sound Settings", style = MaterialTheme.typography.titleLarge)
        Spacer(Modifier.height(12.dp))

        ElevatedCard(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(16.dp),
            elevation = CardDefaults.elevatedCardElevation(defaultElevation = 3.dp)
        ) {
            Column(Modifier.padding(16.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("Sound Enabled")
                    Switch(checked = soundEnabled, onCheckedChange = { soundEnabled = it })
                }

                Spacer(Modifier.height(8.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("Vibration")
                    Switch(checked = vibrationEnabled, onCheckedChange = { vibrationEnabled = it })
                }

                Spacer(Modifier.height(12.dp))

                Text("Volume Level: ${(volumeLevel * 100).toInt()}%")
                Slider(
                    value = volumeLevel,
                    onValueChange = { volumeLevel = it },
                    valueRange = 0f..1f
                )
            }
        }

        Spacer(Modifier.height(24.dp))

        Text("Accessibility", style = MaterialTheme.typography.titleLarge)
        Spacer(Modifier.height(12.dp))

        ElevatedCard(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(16.dp),
            elevation = CardDefaults.elevatedCardElevation(defaultElevation = 3.dp)
        ) {
            Column(Modifier.padding(16.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("Dark Mode")
                    Switch(checked = darkModeEnabled, onCheckedChange = { darkModeEnabled = it })
                }

                Spacer(Modifier.height(8.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("High Contrast")
                    Switch(
                        checked = highContrastEnabled,
                        onCheckedChange = { highContrastEnabled = it }
                    )
                }

                Spacer(Modifier.height(16.dp))

                Text("Text Size")
                Slider(
                    value = textScale,
                    onValueChange = { textScale = it },
                    valueRange = 0.5f..1.5f,
                    steps = 4
                )
                Text(
                    text = "Preview text size",
                    fontSize = (16 * textScale).sp,
                    modifier = Modifier.padding(top = 8.dp)
                )
            }
        }

        Spacer(Modifier.height(24.dp))

        Button(
            onClick = { /* TODO: Save or persist settings */ },
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(12.dp)
        ) {
            Icon(Icons.Default.Check, contentDescription = "Save")
            Spacer(Modifier.width(8.dp))
            Text("Save Changes")
        }
    }
}

