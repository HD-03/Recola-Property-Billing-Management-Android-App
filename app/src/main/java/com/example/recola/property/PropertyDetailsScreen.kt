package com.example.recola.property

import android.graphics.BitmapFactory
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import android.net.Uri
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Box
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
import androidx.compose.foundation.text.input.TextFieldLineLimits
import androidx.compose.foundation.text.input.rememberTextFieldState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ArrowDropDown
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Slider
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.navigation.NavController
import com.example.recola.property.data.PropertyEntity
import com.example.recola.supplier.data.UtilitySupplierEntity
import com.example.recola.tenant.data.TenantEntity
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.runtime.setValue
import androidx.compose.ui.graphics.painter.BitmapPainter
import androidx.compose.ui.layout.ContentScale
import com.example.recola.supplier.data.Utility
import java.io.File

@Composable
fun PropertyDetailsScreen(viewModel: PropertyDetailsViewModel, mapVM : PropertyViewModel, nav: NavController) {
    val propertyWithSuppliersandTenantsState = viewModel.propertyWithSuppliersAndTenants.collectAsState(initial = null)
    val property = propertyWithSuppliersandTenantsState.value?.property
    val suppliers = propertyWithSuppliersandTenantsState.value?.suppliers ?: emptyList()
    val tenants = propertyWithSuppliersandTenantsState.value?.tenants ?: emptyList()
    val allSuppliers by viewModel.allSuppliers.collectAsState()
    val utilitySelections by viewModel.utilitySelections.collectAsState()
    val showEditSuppliersDialog by viewModel.showEditSuppliersDialog.collectAsState()
    val bills = listOf("Electricity", "Water", "Internet")

    val billSplits = remember { mutableStateListOf(0.33f, 0.33f, 0.34f) }
    val textSplits = remember { mutableStateListOf("33%", "33%", "34%") }
    val context = LocalContext.current

    val imagePickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri: Uri? ->
        uri?.let {
            try {
                val inputStream = context.contentResolver.openInputStream(it)
                val fileName = "property_${property?.propertyId}_${System.currentTimeMillis()}.jpg"
                val file = File(context.filesDir, fileName)

                inputStream?.use { input ->
                    file.outputStream().use { output ->
                        input.copyTo(output)
                    }
                }

                if (property != null) {
                    viewModel.updatePropertyImage(property, file.absolutePath)
                }
            } catch (e: Exception) {
            }
        }
    }
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
            .verticalScroll(rememberScrollState())
    ) {
        Text(
            "Tenants & Bills (Property ${property?.propertyId})",
            style = MaterialTheme.typography.titleLarge
        )
        Spacer(Modifier.height(16.dp))

        val lat = property?.latitude
        val lng = property?.longitude
        val mapBitmap by mapVM.staticMap.collectAsState()


        LaunchedEffect(property?.propertyId, lat, lng) {
            if (lat != null && lng != null){
                mapVM.loadStaticMap(context, lat, lng)
            }
        }

        Card(modifier = Modifier
            .fillMaxWidth()
            .height(250.dp),
            shape = RoundedCornerShape(16.dp),
            elevation = CardDefaults.cardElevation(6.dp)
        ){
            when{
                mapBitmap != null -> {
                    androidx.compose.foundation.Image(
                        bitmap = mapBitmap!!.asImageBitmap(),
                        contentDescription = "Offline Map",
                        modifier = Modifier.fillMaxSize()
                    )
                }
                lat == null || lng == null ->{
                    Box(
                        modifier = Modifier.fillMaxSize(),
                        contentAlignment = Alignment.Center
                    ){
                        Text("No Coordinates Available")
                    }
                }
                else -> {
                    Box(
                        modifier = Modifier.fillMaxSize(),
                        contentAlignment = Alignment.Center
                    ) {
                        Text("Loading map…")
                    }
                }
            }
        }

        Spacer(Modifier.height(16.dp))
        PropertyDetails(
            property = property,
            viewModel = viewModel,
            onUpdateNotes = { prop, notes ->
                viewModel.updatePropertyNotes(prop, notes)
            },
            onEditImageClick = { imagePickerLauncher.launch("image/*") }
        )
        Spacer(Modifier.height(16.dp))

        UtilitySupplierSection(
            allSuppliers = allSuppliers,
            utilitySelections = utilitySelections,
            onEditClick = { viewModel.showEditSuppliersDialog.value = true }
        )

        Spacer(Modifier.height(16.dp))

        TenantDetails(viewModel, tenants, nav, propertyId = property?.propertyId)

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
                    Text("Supplier: 0", style = MaterialTheme.typography.bodySmall)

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
    if (viewModel.showAddTenantDialog.collectAsState().value) {
        AddTenantDialog(
            onDismissRequest = { viewModel.showAddTenantDialog.value = false },
            onSubmit = { forename, surname, email, notes ->
                viewModel.addTenant(
                    propertyId = property?.propertyId ?: throw IllegalStateException("Property ID is null"),
                    forename = forename,
                    surname = surname,
                    email = email,
                    notes = notes
                )
            }
        )
    }
    if (showEditSuppliersDialog) {
        EditUtilitySuppliersDialog(
            allSuppliers = allSuppliers,
            utilitySelections = utilitySelections,
            onUtilitySelectionChange = { utility, utilitySupplierId ->
                viewModel.updateUtilitySelection(utility, utilitySupplierId)
            },
            onDismissRequest = { viewModel.showEditSuppliersDialog.value = false },
            onSave = {
                viewModel.saveUtilitySuppliers()
                viewModel.showEditSuppliersDialog.value = false
            }
        )
    }
}

@Composable
private fun TenantDetails(
    viewModel: PropertyDetailsViewModel,
    tenants: List<TenantEntity>,
    navController: NavController,
    propertyId: Int?
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier.fillMaxWidth()
    ) {
        Text("Current Tenants", style = MaterialTheme.typography.titleMedium)
        Spacer(Modifier.weight(1f))

        OutlinedButton(
            onClick = {
                propertyId?.let {
                    navController.navigate("addTenant?propertyId=$it")
                }
            },
            shape = RoundedCornerShape(12.dp)
        ) {
            Icon(Icons.Default.Add, contentDescription = "Add")
            Spacer(Modifier.width(4.dp))
        }
    }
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
                Text("${tenant.forename} ${tenant.surname}", style = MaterialTheme.typography.bodyLarge)
                Text(
                    "Status: Active",
                    style = MaterialTheme.typography.bodySmall,
                    color = Color.Gray
                )
            }
            TextButton(
                onClick = { viewModel.removeTenant(tenant) },
                modifier = Modifier.align(Alignment.End)
            ) {
                Text("Remove", color = Color.Red)
            }
        }
    }
}

@Composable
private fun PropertyDetails(
    property: PropertyEntity?,
    viewModel: PropertyDetailsViewModel,
    onUpdateNotes: (PropertyEntity, String) -> Unit,
    onEditImageClick: () -> Unit

) {
    var isEditingNotes by remember { mutableStateOf(false) }
    var isEditingAddress by remember { mutableStateOf(false) }

    var editedNotes by remember(property?.notes) { mutableStateOf(property?.notes ?: "") }
    var editedAddressLine1 by remember(property?.addressLine1) { mutableStateOf(property?.addressLine1 ?: "") }
    var editedAddressLine2 by remember(property?.addressLine2) { mutableStateOf(property?.addressLine2 ?: "") }
    var editedPostcode by remember(property?.postcode) { mutableStateOf(property?.postcode ?: "") }

    Text("Property Details", style = MaterialTheme.typography.titleMedium)
    Spacer(Modifier.height(8.dp))

    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text("Image:", style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Bold)

        TextButton(onClick = onEditImageClick) {
            Text("Change")
        }
    }

    if (property?.imagePath != null && property.imagePath.isNotEmpty()) {
        val bitmap = remember(property.imagePath) {
            val imgFile = File(property.imagePath)
            if (imgFile.exists()) {
                BitmapFactory.decodeFile(imgFile.absolutePath)
            } else null
        }

        if (bitmap != null) {
            Image(
                painter = BitmapPainter(bitmap.asImageBitmap()),
                contentDescription = "Property Image",
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(200.dp)
            )
        } else {
            Text("No image", style = MaterialTheme.typography.bodyMedium, color = Color.Gray)
        }
    } else {
        Text("No image", style = MaterialTheme.typography.bodyMedium, color = Color.Gray)
    }

    Spacer(Modifier.height(8.dp))

    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text("Address:", style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Bold)

        if (!isEditingAddress) {
            TextButton(onClick = { isEditingAddress = true }) {
                Text("Edit")
            }
        }
    }

    if (isEditingAddress) {
        OutlinedTextField(
            value = editedAddressLine1,
            onValueChange = { editedAddressLine1 = it },
            modifier = Modifier.fillMaxWidth(),
            label = { Text("Address Line 1") }
        )
        Spacer(Modifier.height(8.dp))
        OutlinedTextField(
            value = editedAddressLine2,
            onValueChange = { editedAddressLine2 = it },
            modifier = Modifier.fillMaxWidth(),
            label = { Text("Address Line 2 (Optional)") }
        )
        Spacer(Modifier.height(8.dp))
        OutlinedTextField(
            value = editedPostcode,
            onValueChange = { editedPostcode = it },
            modifier = Modifier.fillMaxWidth(),
            label = { Text("Postcode") }
        )
        Spacer(Modifier.height(8.dp))
        Row(
            horizontalArrangement = Arrangement.End,
            modifier = Modifier.fillMaxWidth()
        ) {
            OutlinedButton(onClick = {
                editedAddressLine1 = property?.addressLine1 ?: ""
                editedAddressLine2 = property?.addressLine2 ?: ""
                editedPostcode = property?.postcode ?: ""
                isEditingAddress = false
            }) {
                Text("Cancel")
            }
            Spacer(Modifier.width(8.dp))
            Button(onClick = {
                if (property != null) {
                    viewModel.updatePropertyAddress(
                        property,
                        editedAddressLine1,
                        editedAddressLine2.ifBlank { null },
                        editedPostcode
                    )
                    isEditingAddress = false
                }
            }) {
                Text("Save")
            }
        }
    } else {
        Text("${property?.addressLine1}${property?.addressLine2?.let { ", $it" } ?: ""}, ${property?.postcode}")
    }

    Spacer(Modifier.height(8.dp))

    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text("Notes:", style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Bold)

        if (!isEditingNotes) {
            TextButton(onClick = { isEditingNotes = true }) {
                Text("Edit")
            }
        }
    }

    if (isEditingNotes) {
        OutlinedTextField(
            value = editedNotes,
            onValueChange = { editedNotes = it },
            modifier = Modifier.fillMaxWidth(),
            placeholder = { Text("Add notes...") }
        )
        Spacer(Modifier.height(8.dp))
        Row(
            horizontalArrangement = Arrangement.End,
            modifier = Modifier.fillMaxWidth()
        ) {
            OutlinedButton(onClick = {
                editedNotes = property?.notes ?: ""
                isEditingNotes = false
            }) {
                Text("Cancel")
            }
            Spacer(Modifier.width(8.dp))
            Button(onClick = {
                if (property != null) {
                    onUpdateNotes(property, editedNotes)
                    isEditingNotes = false
                }
            }) {
                Text("Save")
            }
        }
    } else {
        Text(
            editedNotes.ifEmpty { "No additional notes." },
            style = MaterialTheme.typography.bodyMedium,
            color = if (editedNotes.isEmpty()) Color.Gray else Color.Unspecified
        )
    }
}

@Composable
private fun AddTenantDialog(onDismissRequest: () -> Unit, onSubmit: (forename: String, surname: String, email: String, notes: String?) -> Unit) {
    Dialog(onDismissRequest = { onDismissRequest() }) {
        Card(modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(16.dp)) {
            Column(modifier = Modifier.fillMaxWidth().padding(16.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                Text("Add Tenant", fontWeight = FontWeight.Bold)
                Spacer(Modifier.height(8.dp))
                val forenameState = rememberTextFieldState()
                OutlinedTextField(
                    state = forenameState,
                    placeholder = { Text("Sherlock") },
                    label = { Text("Forename") }
                )
                val surnameState = rememberTextFieldState()
                OutlinedTextField(
                    state = surnameState,
                    placeholder = { Text("Holmes")},
                    label = { Text("Surname") }
                )
                val emailAddressState = rememberTextFieldState()
                OutlinedTextField(
                    state = emailAddressState,
                    placeholder = { Text("sholmes@gmail.com") },
                    label = { Text("Email Address") }
                )
                val notesState = rememberTextFieldState()
                OutlinedTextField(
                    state = rememberTextFieldState(),
                    placeholder = { Text("Additional notes...") },
                    label = { Text("Notes") },
                    lineLimits = TextFieldLineLimits.MultiLine(4)
                )
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 16.dp),
                    horizontalArrangement = Arrangement.End
                ) {
                    Button(onClick = {
                        onSubmit(
                            forenameState.text.toString(),
                            surnameState.text.toString(),
                            emailAddressState.text.toString(),
                            notesState.text.toString()
                        )
                        onDismissRequest()
                    }) {
                        Text("Add")
                    }
                    Spacer(Modifier.width(8.dp))
                    OutlinedButton(onClick = { onDismissRequest() }) {
                        Text("Cancel")
                    }
                }
            }
        }
    }
}

@Composable
private fun UtilitySupplierSection(
    allSuppliers: List<com.example.recola.supplier.data.relations.SupplierWithUtility>,
    utilitySelections: Map<Utility, Int?>,
    onEditClick: () -> Unit
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier.fillMaxWidth()
    ) {
        Text("Utility Suppliers", style = MaterialTheme.typography.titleMedium)
        Spacer(Modifier.weight(1f))

        OutlinedButton(
            onClick = onEditClick,
            shape = RoundedCornerShape(12.dp)
        ) {
            Icon(Icons.Default.Edit, contentDescription = "Edit")
            Spacer(Modifier.width(4.dp))
        }
    }
    Spacer(Modifier.height(8.dp))

    Utility.entries.forEach { utility ->
        val selectedSupplier = allSuppliers.find { supplierWithUtility ->
            supplierWithUtility.utilities.any { it.utilitySupplierId == utilitySelections[utility] }
        }

        Card(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 4.dp),
            shape = RoundedCornerShape(12.dp),
            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(12.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    utility.name,
                    style = MaterialTheme.typography.bodyLarge,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    selectedSupplier?.supplier?.name ?: "None",
                    style = MaterialTheme.typography.bodyMedium,
                    color = if (selectedSupplier == null) Color.Gray else Color.Unspecified
                )
            }
        }
    }
}

@Composable
private fun UtilitySupplierCard(
    utility: Utility,
    allSuppliers: List<com.example.recola.supplier.data.relations.SupplierWithUtility>,
    selectedUtilitySupplierId: Int?,
    onSelectionChange: (Int?) -> Unit
) {
    val availableSuppliers = allSuppliers.filter { supplierWithUtility ->
        supplierWithUtility.utilities.any { it.utility == utility }
    }

    val selectedSupplier = availableSuppliers.find { supplierWithUtility ->
        supplierWithUtility.utilities.any { it.utilitySupplierId == selectedUtilitySupplierId }
    }

    var expanded by remember { mutableStateOf(false) }

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        shape = RoundedCornerShape(12.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(Modifier.padding(12.dp)) {
            Text(
                utility.name,
                style = MaterialTheme.typography.bodyLarge,
                fontWeight = FontWeight.Bold
            )
            Spacer(Modifier.height(8.dp))

            Box {
                OutlinedButton(
                    onClick = { expanded = true },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(8.dp)
                ) {
                    Text(
                        text = selectedSupplier?.supplier?.name ?: "None",
                        modifier = Modifier.weight(1f),
                        style = MaterialTheme.typography.bodyMedium
                    )
                    Icon(
                        imageVector = Icons.Default.ArrowDropDown,
                        contentDescription = null
                    )
                }

                DropdownMenu(
                    expanded = expanded,
                    onDismissRequest = { expanded = false }
                ) {
                    DropdownMenuItem(
                        text = { Text("None") },
                        onClick = {
                            onSelectionChange(null)
                            expanded = false
                        }
                    )

                    availableSuppliers.forEach { supplierWithUtility ->
                        val utilitySupplier = supplierWithUtility.utilities.find { it.utility == utility }
                        if (utilitySupplier != null) {
                            DropdownMenuItem(
                                text = { Text(supplierWithUtility.supplier.name) },
                                onClick = {
                                    onSelectionChange(utilitySupplier.utilitySupplierId)
                                    expanded = false
                                }
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun EditUtilitySuppliersDialog(
    allSuppliers: List<com.example.recola.supplier.data.relations.SupplierWithUtility>,
    utilitySelections: Map<Utility, Int?>,
    onUtilitySelectionChange: (Utility, Int?) -> Unit,
    onDismissRequest: () -> Unit,
    onSave: () -> Unit
) {
    Dialog(onDismissRequest = onDismissRequest) {
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .height(600.dp),
            shape = RoundedCornerShape(16.dp)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp)
            ) {
                Text(
                    "Edit Utility Suppliers",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold
                )
                Spacer(Modifier.height(16.dp))

                Column(
                    modifier = Modifier
                        .weight(1f)
                        .verticalScroll(rememberScrollState())
                ) {
                    Utility.entries.forEach { utility ->
                        UtilitySupplierCard(
                            utility = utility,
                            allSuppliers = allSuppliers,
                            selectedUtilitySupplierId = utilitySelections[utility],
                            onSelectionChange = { utilitySupplierId ->
                                onUtilitySelectionChange(utility, utilitySupplierId)
                            }
                        )
                    }
                }

                Spacer(Modifier.height(16.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.End
                ) {
                    OutlinedButton(onClick = onDismissRequest) {
                        Text("Cancel")
                    }
                    Spacer(Modifier.width(8.dp))
                    Button(onClick = onSave) {
                        Text("Save")
                    }
                }
            }
        }
    }
}