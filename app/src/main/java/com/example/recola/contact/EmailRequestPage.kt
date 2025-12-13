package com.example.recola.contact

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.util.Log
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
import androidx.compose.material.icons.automirrored.filled.Send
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
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.example.recola.bill.BillViewModel
import com.example.recola.bill.data.BillEntity
import com.example.recola.landlord.LandlordViewModel
import com.example.recola.property.data.PropertyEntity
import com.example.recola.property.PropertyViewModel
import com.example.recola.tenant.data.TenantEntity
import com.example.recola.tenant.TenantViewModel
import kotlinx.coroutines.flow.flowOf
import java.util.Locale


@Composable
fun EmailRequestPage(
    propertyViewModel: PropertyViewModel,
    tenantViewModel: TenantViewModel,
    billViewModel: BillViewModel,
    landlordViewModel: LandlordViewModel,
    tenantId: Int
) {
    var selectedBill by remember { mutableStateOf<BillEntity?>(null)}

    val tenant by tenantViewModel.getTenantById(tenantId).collectAsState(initial = null)

    val landlord by landlordViewModel.landlord.collectAsState(initial = null)

    val propertyId = tenant?.propertyId

    val property by (
        if (propertyId != null)
            propertyViewModel.getPropertyById(propertyId)
        else
            flowOf<PropertyEntity?>(null)
    ).collectAsState(initial = null)

    val tenantBills by billViewModel.getBillsForTenant(tenantId).collectAsState(initial = emptyList())

    val addressLine1 = property?.addressLine1
    val utility = selectedBill?.utility
    val emailSubject = remember(property, selectedBill) {
        if (addressLine1 != null && utility != null) {
            "Payment Request - $utility bill for $addressLine1"
        } else ""
    }

    var landlordNotes by remember { mutableStateOf("") }

    val emailPreview = remember(property, tenant, selectedBill, landlord, landlordNotes, emailSubject) {
        val p = property
        val t = tenant
        val bl = selectedBill
        val l = landlord

        if (p != null && t != null && bl != null && l != null) {
            """
            Subject: ${emailSubject}    
            
            Dear ${t.forename},
    
            This is a reminder that your ${bl.utility} bill for ${p.addressLine1} is now due:
            - Amount Due: ${String.format(Locale.UK, "£%.2f", bl.amount)}
            - Due Date: ${bl.reminderDate}
    
            Pay by Bank Transfer to:
            ${l.forename} ${l.surname}
            Sort Code: ${l.bankSortCode}
            Account Number: ${l.bankAccountNumber}
    
            Contact me:
            Email: ${l.emailAddress}
            Mobile: ${l.phoneNumber}
            Website: ${l.website}
    
            $landlordNotes
    
            Regards,
            ${l.forename}
            """.trimIndent()
        } else {
            "Select a bill to preview the email."
        }
    }

    val context = LocalContext.current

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

        ElevatedCard(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(16.dp),
            elevation = CardDefaults.elevatedCardElevation(defaultElevation = 3.dp)
        ) {
            Column(Modifier.padding(16.dp)) {
                Text("Recipient Info", style = MaterialTheme.typography.titleMedium)
                Spacer(Modifier.height(8.dp))

                Text(
                    text = "Tenant",
                    style = MaterialTheme.typography.labelLarge
                )

                Text(
                    text = formatTenantText(tenant),
                    style = MaterialTheme.typography.bodyMedium
                )

                Spacer(Modifier.height(8.dp))

                Text(
                    text = "Property",
                    style = MaterialTheme.typography.labelLarge
                )
                Text(
                    text = formatPropertyAddress(property),
                    style = MaterialTheme.typography.bodyMedium
                )

                Spacer(Modifier.height(8.dp))

                // Select bill
                BillDropdown(
                    bills = tenantBills,
                    selectedBill = selectedBill,
                    onBillSelected = { selectedBill = it}
                )
            }
        }

        OutlinedTextField(
            value = landlordNotes,
            onValueChange = { landlordNotes = it },
            label = { Text("Extra Notes for Tenant") },
            modifier = Modifier
                .fillMaxWidth()
                .height(150.dp)
        )

        Spacer(Modifier.height(24.dp))
        Text(
            text = "Email Preview",
            style = MaterialTheme.typography.titleMedium
        )

        ElevatedCard(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 8.dp),
            shape = RoundedCornerShape(12.dp)
        ) {
            Text(
                text = emailPreview,
                modifier = Modifier.padding(16.dp),
                style = MaterialTheme.typography.bodyMedium
            )
        }


        Spacer(Modifier.height(24.dp))

        Button(
            onClick = {
                val tenant = tenant
                val bill = selectedBill
                val property = property

                if (tenant != null && bill != null && property != null) {
                    composeEmail(
                        context = context,
                        address = tenant.email,
                        subject = emailSubject,
                        body = emailPreview
                    )
                }
            },
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(12.dp)
        ) {
            Icon(Icons.AutoMirrored.Filled.Send, contentDescription = "Send Email")
            Spacer(Modifier.width(8.dp))
            Text("Send Email")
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
        "${bill.utility}, ${String.format(Locale.UK, "£%.2f", bill.amount)}"
    } else
        ""
    return text
}

fun composeEmail(
    context: Context,
    address: String,
    subject: String,
    body: String
    ) {
    val intent = Intent(Intent.ACTION_SENDTO).apply {
        data = Uri.parse("mailto:")
        putExtra(Intent.EXTRA_EMAIL, arrayOf(address))
        putExtra(Intent.EXTRA_SUBJECT, subject)
        putExtra(Intent.EXTRA_TEXT, body)
    }
    context.startActivity(Intent.createChooser(intent, "Send Email"))
}