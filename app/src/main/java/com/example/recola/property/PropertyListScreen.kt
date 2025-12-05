package com.example.recola.property

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.remember
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.FilterAlt
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import com.example.recola.R
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import com.example.recola.property.data.PropertyWithComputedBills
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState

@Composable
fun PropertiesScreen(viewModel: PropertiesViewModel, navController: NavController) {
    var searchQuery by remember { mutableStateOf("") }

    var selectedFilter by remember { mutableStateOf("All Properties") }
    var filterMenuExpanded by remember { mutableStateOf(false) }

    val properties by viewModel.propertiesList.collectAsState(initial = emptyList())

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
                onClick = { viewModel.addProperty() },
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
                    imageRes = R.drawable.property1,
                    onClick = { navController.navigate("tenantsBills/${p.propertyId}") }
                )
            }
        }
    }
}
@Composable
fun PropertyCard(
    address: String,
    description: String,
    imageRes: Int,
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
            Image(
                painter = painterResource(id = imageRes),
                contentDescription = "Property image",
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .size(100.dp)

            )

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