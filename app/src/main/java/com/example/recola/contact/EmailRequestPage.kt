package com.example.recola.contact

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.KeyboardArrowUp
import androidx.compose.material.icons.filled.Send
import androidx.compose.material3.Button
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ElevatedCard
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import com.example.recola.bill.BillViewModel
import com.example.recola.bill.data.BillEntity
import com.example.recola.property.data.PropertyEntity
import com.example.recola.property.PropertyViewModel
import com.example.recola.tenant.data.TenantEntity
import com.example.recola.tenant.TenantViewModel
import kotlinx.coroutines.flow.flowOf


@Composable
fun EmailRequestPage(nav: NavController, billId: String, propertyViewModel: PropertyViewModel, tenantViewModel: TenantViewModel, billViewModel: BillViewModel) {
    var tenantEmail by remember { mutableStateOf("") }
    var amount by remember { mutableStateOf("") }
    var paymentMethod by remember { mutableStateOf("") }
    var dueDate by remember { mutableStateOf("") }
    var subject by remember { mutableStateOf("") }
    var message by remember { mutableStateOf("") }

    val properties by propertyViewModel.propertiesList.collectAsState(initial = emptyList())

    var selectedProperty by remember { mutableStateOf<PropertyEntity?>(null) }
    var selectedTenant by remember { mutableStateOf<TenantEntity?>(null) }
    var selectedBill by remember { mutableStateOf<BillEntity?>(null)}

    val propertyTenants by (
            if (selectedProperty != null) {
                tenantViewModel.getTenantsForProperty(selectedProperty!!.propertyId)
            } else {
                flowOf(emptyList())
            }
            ).collectAsState(initial = emptyList())

    val tenantBills by (
            if (selectedTenant != null) {
                billViewModel.getBillsForTenant(selectedTenant!!.tenantId)
            } else {
                flowOf(emptyList())
            }
            ).collectAsState(initial = emptyList())

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp)
    ) {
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

        ElevatedCard(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(16.dp),
            elevation = CardDefaults.elevatedCardElevation(defaultElevation = 3.dp)
        ) {
            Column(Modifier.padding(16.dp)) {
                Text("Recipient Info", style = MaterialTheme.typography.titleMedium)
                Spacer(Modifier.height(8.dp))
//                OutlinedTextField(
//                    value = tenantEmail,
//                    onValueChange = { tenantEmail = it },
//                    label = { Text("Tenant Email Address") },
//                    modifier = Modifier.fillMaxWidth(),
//                    singleLine = true
//                )

                // Select property
                PropertyDropdown(
                    properties = properties,
                    selectedProperty = selectedProperty,
                    onPropertySelected = {
                        selectedProperty = it
                        selectedTenant = null
                        selectedBill = null
                    }
                )

                Spacer(Modifier.height(16.dp))

                // Select tenant
                TenantDropdown(
                    tenants = propertyTenants,
                    selectedTenant = selectedTenant,
                    onTenantSelected = {
                        selectedTenant = it
                        selectedBill = null
                    }
                )

                Spacer(Modifier.height(16.dp))

                // Select bill
                BillDropdown(
                    bills = tenantBills,
                    selectedBill = selectedBill,
                    onBillSelected = { selectedBill = it}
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

        Button(
            onClick = {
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
fun PropertyDropdown(
    properties: List<PropertyEntity>,
    selectedProperty: PropertyEntity?,
    onPropertySelected: (PropertyEntity) -> Unit
) {
    var expanded by remember { mutableStateOf(false) }

    val selectedText = formatPropertyAddress(selectedProperty)

//    Log.d("selected text","Selected text: $selectedText")
    Box {
        OutlinedTextField(
            readOnly = true,
            onValueChange = {},
            value = selectedText,
            label = { Text("Select Property") },
            trailingIcon = {
                IconButton(onClick = { expanded = !expanded }) {
                    Icon(
                        imageVector =
                            if (expanded) Icons.Default.KeyboardArrowUp
                            else Icons.Default.KeyboardArrowDown,
                        contentDescription = null
                    )
                }
            },
            modifier = Modifier
                .fillMaxWidth()
                .clickable { expanded = true }
        )

        DropdownMenu(
            expanded = expanded,
            onDismissRequest = { expanded = false },
            modifier = Modifier.fillMaxWidth()
        ) {
            for (property in properties) {
                DropdownMenuItem(
                    text = {
                        Text(
                            formatPropertyAddress(property)
                        )
                    },
                    onClick = {
                        onPropertySelected(property)
                        expanded = false
                    }
                )
            }
        }
    }

}

@Composable
fun TenantDropdown(
    tenants: List<TenantEntity>,
    selectedTenant: TenantEntity?,
    onTenantSelected: (TenantEntity) -> Unit
) {
    var expanded by remember { mutableStateOf(false) }

    val selectedText = formatTenantText(selectedTenant)

//    Log.d("selected text","Selected text: $selectedText")
    Box {
        OutlinedTextField(
            readOnly = true,
            onValueChange = {},
            value = selectedText,
            label = { Text("Select Tenant") },
            trailingIcon = {
                IconButton(onClick = { expanded = !expanded }) {
                    Icon(
                        imageVector =
                            if (expanded) Icons.Default.KeyboardArrowUp
                            else Icons.Default.KeyboardArrowDown,
                        contentDescription = null
                    )
                }
            },
            modifier = Modifier
                .fillMaxWidth()
                .clickable { expanded = true }
        )

        DropdownMenu(
            expanded = expanded,
            onDismissRequest = { expanded = false },
            modifier = Modifier.fillMaxWidth()
        ) {
            for (tenant in tenants) {
                DropdownMenuItem(
                    text = {
                        Text(
                            formatTenantText(tenant)
                        )
                    },
                    onClick = {
                        onTenantSelected(tenant)
                        expanded = false
                    }
                )
            }
        }
    }

}

@Composable
fun BillDropdown(
    bills: List<BillEntity>,
    selectedBill: BillEntity?,
    onBillSelected: (BillEntity) -> Unit
) {
    var expanded by remember { mutableStateOf(false) }

    val selectedText = formatBillText(selectedBill)

    Box {
        OutlinedTextField(
            readOnly = true,
            value = selectedText,
            onValueChange = {},
            label = { Text("Select Bill") },
            trailingIcon = {
                IconButton(onClick = { expanded = !expanded }) {
                    Icon(
                        imageVector = if (expanded) Icons.Default.KeyboardArrowUp
                        else Icons.Default.KeyboardArrowDown,
                        contentDescription = null
                    )
                }
            },
            modifier = Modifier
                .fillMaxWidth()
                .clickable { expanded = true }
        )

        DropdownMenu(
            expanded = expanded,
            onDismissRequest = { expanded = false },
            modifier = Modifier.fillMaxWidth()
        ) {
            for (bill in bills) {
                DropdownMenuItem(
                    text = { Text(formatBillText(bill)) },
                    onClick = {
                        onBillSelected(bill)
                        expanded = false
                    }
                )
            }
        }
    }
}


@Composable
fun formatPropertyAddress(property: PropertyEntity?): String {
    val text = if (property != null) {
        "${property.addressLine1}, " +
        (
            if (!property.addressLine2.isNullOrBlank())
                "${property.addressLine2}, "
            else ""
        ) +
        property.postcode
    }
    else
        ""
    return text
}

fun formatTenantText(tenant: TenantEntity?): String {
    val text = if (tenant != null) {
        "${tenant.forename} ${tenant.surname}"
    }
    else
        ""
    return text
}

fun formatBillText(bill: BillEntity?): String {
    val text = if (bill != null) {
        "Bill #${bill.billId} • £${bill.amount} • ${bill.utility}"
    } else
        ""
    return text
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
