package com.example.recola.property

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.FilterAlt
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.example.recola.R
import com.example.recola.property.data.PropertyEntity
import java.io.File

@Composable
fun PropertyListScreen(viewModel: PropertyViewModel, navController: NavController) {
    var searchQuery by remember { mutableStateOf("") }

    var selectedFilter by remember { mutableStateOf("All Properties") }
    var filterMenuExpanded by remember { mutableStateOf(false) }

    val properties by viewModel.propertiesList.collectAsState(initial = emptyList())

    var showAddDialog by rememberSaveable { mutableStateOf(false) }

    val baseProperties by viewModel
        .getFilteredProperties(searchQuery, selectedFilter)
        .collectAsState(initial = emptyList())

    val filteredProperties by produceState(initialValue = baseProperties, selectedFilter, baseProperties) {
        value = when (selectedFilter) {
            "Occupied" -> viewModel.getOccupiedProperties(baseProperties)
            "Vacant" -> viewModel.getVacantProperties(baseProperties)
            else -> baseProperties
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            OutlinedTextField(
                value = searchQuery,
                onValueChange = { searchQuery = it },
                modifier = Modifier
                    .weight(1f)
                    .height(56.dp),
                placeholder = { Text("Search properties...") },
                singleLine = true,
                leadingIcon = { Icon(Icons.Default.Search, contentDescription = "Search") },
                shape = RoundedCornerShape(12.dp)
            )

            Spacer(modifier = Modifier.width(8.dp))

            Box {
                OutlinedButton(
                    onClick = { filterMenuExpanded = true },
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Icon(Icons.Default.FilterAlt, contentDescription = "Filter")
                    Spacer(Modifier.width(4.dp))
                    Text(selectedFilter)
                }

                DropdownMenu(
                    expanded = filterMenuExpanded,
                    onDismissRequest = { filterMenuExpanded = false }
                ) {
                    DropdownMenuItem(
                        text = { Text("All Properties") },
                        onClick = {
                            selectedFilter = "All Properties"
                            filterMenuExpanded = false
                        }
                    )
                    DropdownMenuItem(
                        text = { Text("Occupied") },
                        onClick = {
                            selectedFilter = "Occupied"
                            filterMenuExpanded = false
                        }
                    )
                    DropdownMenuItem(
                        text = { Text("Vacant") },
                        onClick = {
                            selectedFilter = "Vacant"
                            filterMenuExpanded = false
                        }
                    )
                    DropdownMenuItem(
                        text = { Text("Has Outstanding Bills") },
                        onClick = {
                            selectedFilter = "Has Outstanding Bills"
                            filterMenuExpanded = false
                        }
                    )
                    DropdownMenuItem(
                        text = { Text("Fully Paid") },
                        onClick = {
                            selectedFilter = "Fully Paid"
                            filterMenuExpanded = false
                        }
                    )
                    DropdownMenuItem(
                        text = { Text("By proximity") },
                        onClick = {
                            selectedFilter = "Proximity"
                            filterMenuExpanded = false
                        }
                    )
                }
            }

            OutlinedButton(
                onClick = { showAddDialog = true },
                shape = RoundedCornerShape(12.dp)
            ) {
                Icon(Icons.Default.Add, contentDescription = "Add")
                Spacer(Modifier.width(4.dp))
            }
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            filteredProperties.forEach { p ->
                PropertyCard(
                    address = buildString {
                        append(p.addressLine1)
                        p.addressLine2?.let { append(", $it") }
                        append(", ${p.postcode ?: ""}")
                    },
                    description = p.notes.orEmpty(),
                    imagePath = p.imagePath ?: "",
                    onClick = { navController.navigate("tenants?propertyId=${p.propertyId}") }
                )
            }
        }

        if (showAddDialog) {
            PropertyAddDialog(
                viewModel = viewModel,
                onDismissRequest = { showAddDialog = false },
                onSubmit = { newProperty ->
                    viewModel.insertProperty(
                        PropertyEntity(
                            propertyId = 0,
                            addressLine1 = newProperty.addressLine1,
                            addressLine2 = newProperty.addressLine2,
                            postcode = newProperty.postcode,
                            notes = newProperty.notes,
                            imagePath = newProperty.imageUri?.let { uri ->
                                saveImagePath(
                                    context = navController.context,
                                    uri = uri
                                )
                            },
                            latitude = null,
                            longitude = null
                        )
                    )
                    showAddDialog = false
                }
            )
        }

    }
}


@Composable
fun PropertyCard(
    address: String,
    description: String,
    imagePath: String,
    onClick: () -> Unit
) {
    Card(
        onClick = onClick,
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceContainerHigh
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 6.dp),
        modifier = Modifier
            .fillMaxWidth()
            .height(IntrinsicSize.Min)
    ) {
        Row(
            modifier = Modifier
                .padding(12.dp)
                .fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // --- Left Image ---
            val bitmap = getBitmap(imagePath)
            if (bitmap != null) {
                Image(
                    bitmap = bitmap.asImageBitmap(),
                    contentDescription = "Property image",
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .size(100.dp)

                )
            } else {
                Image(
                    painter = painterResource(id = R.drawable.property1),
                    contentDescription = "Property image",
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .size(100.dp)

                )
            }

            Spacer(modifier = Modifier.width(12.dp))

            // --- Right Text Column ---
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
            ) {
                Text(
                    text = address,
                    fontSize = 15.sp,
                    fontWeight = FontWeight.SemiBold,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 2
                )
                Spacer(Modifier.height(6.dp))
                Text(
                    text = description,
                    fontSize = 13.5.sp,
                    fontWeight = FontWeight.SemiBold,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 3
                )
            }
        }
    }
}

fun saveImagePath(context: Context, uri: Uri): String? {
    val inputStream = context.contentResolver.openInputStream(uri) ?: return null
    val fileName = "property_image_${System.currentTimeMillis()}.jpg"
    val file = File(context.filesDir, fileName)

    file.outputStream().use { output ->
        inputStream.copyTo(output)
    }
    inputStream.close()

    return file.absolutePath
}

fun getBitmap(imagePath: String): Bitmap? {
    var result: Bitmap? = null
    if (imagePath.isNotEmpty()) {
        val imgFile = File(imagePath)
        if (imgFile.exists()) {
            result = BitmapFactory.decodeFile(imgFile.absolutePath)
        }
    }
    return result
}