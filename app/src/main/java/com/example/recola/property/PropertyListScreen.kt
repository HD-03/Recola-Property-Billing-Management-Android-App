package com.example.recola.property

import android.Manifest
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.util.Log
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.FilterAlt
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.painter.BitmapPainter
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.example.recola.R
import java.io.File
import androidx.compose.material3.IconButton
import androidx.compose.material.icons.filled.Delete
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.platform.LocalContext
import com.example.recola.property.data.relations.PropertyWithBills


@Composable
fun PropertyListScreen(viewModel: PropertyViewModel, navController: NavController) {

    var searchQuery by remember { mutableStateOf("") }

    var selectedFilter by remember { mutableStateOf("Filter") }
    var filterMenuExpanded by remember { mutableStateOf(false) }
    val deviceLat by viewModel.deviceLat.collectAsState()
    val deviceLng by viewModel.deviceLng.collectAsState()

    //needs to be called to get the devices location
    val permissionLauncher =
        rememberLauncherForActivityResult(
            ActivityResultContracts.RequestPermission()
        ) { granted ->
            if (granted) {
                viewModel.fetchDeviceLocation()
            }else{
                viewModel.deviceLat.value = 53.3806626
                viewModel.deviceLng.value = -1.4702278
            }
        }

    LaunchedEffect(Unit) {
        permissionLauncher.launch(Manifest.permission.ACCESS_FINE_LOCATION)
    }



    val baseProperties by viewModel
        .getFilteredProperties(searchQuery, selectedFilter)
        .collectAsState(initial = emptyList())

    val filteredProperties by produceState(
        initialValue = baseProperties,
        selectedFilter,
        baseProperties,
        deviceLat,
        deviceLng
    ) {
        value = when (selectedFilter) {
            "Occupied" -> viewModel.getOccupiedProperties(baseProperties)

            "Vacant" -> viewModel.getVacantProperties(baseProperties)

            "By Proximity" -> viewModel.filterPropertyByDist(baseProperties,deviceLat,deviceLng)

            else -> baseProperties
        }
    }


    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        Text("Properties", style = MaterialTheme.typography.titleLarge)
        Spacer(Modifier.height(16.dp))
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
                    Spacer(Modifier.width(2.dp))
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
                        text = { Text("By Proximity") },
                        onClick = {
                            selectedFilter = "By Proximity"
                            filterMenuExpanded = false
                        }
                    )
                }
            }
            Spacer(modifier = Modifier.width(8.dp))
            OutlinedButton(
                onClick = { navController.navigate("addProperty")},
                shape = CircleShape,
                contentPadding = PaddingValues(0.dp),
                modifier = Modifier.size(44.dp)
            ) {
                Icon(Icons.Default.Add,
                    contentDescription = "Add",
                    modifier = Modifier.size(22.dp))
                Spacer(Modifier.width(3.dp))

            }
        }


        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            verticalArrangement = Arrangement.spacedBy(16.dp),
            contentPadding = PaddingValues(vertical = 8.dp)
        ) {
            items(filteredProperties) { p ->
                Log.d("DEBUG", "lat=${p.property.latitude}, lng=${p.property.longitude}")

                Box(
                    modifier = Modifier.fillMaxWidth(),
                    contentAlignment = Alignment.Center
                ) {
                    PropertyCard(
                        property = p,
                        viewModel = viewModel,
                        address = buildString {
                            append(p.property.addressLine1)
                            p.property.addressLine2?.let { append(", $it") }
                            append(", ${p.property.postcode ?: ""}")
                        },
                        description = p.property.notes.orEmpty(),
                        imagePath = p.property.imagePath ?: "",
                        onClick = { navController.navigate("properties/${p.property.propertyId}") }
                    )
                }
            }
        }

    }
}


@Composable
fun PropertyCard(
    property: PropertyWithBills,
    viewModel: PropertyViewModel,
    address: String,
    description: String,
    imagePath: String,
    onClick: () -> Unit
) {
    Card(
        onClick = onClick,
        shape = RoundedCornerShape(20.dp),
        elevation = CardDefaults.cardElevation(6.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface
        ),
        modifier = Modifier.fillMaxWidth(0.9f)
    ) {
        Column {

            // Image
            val bitmap = getBitmap(imagePath)

            Image(
                painter = bitmap?.let { BitmapPainter(it.asImageBitmap()) }
                    ?: painterResource(R.drawable.property1),
                contentDescription = null,
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(180.dp)
                    .clip(
                        RoundedCornerShape(
                            topStart = 20.dp,
                            topEnd = 20.dp
                        )
                    )
            )

            // Text
            Column(modifier = Modifier.padding(16.dp)) {
                Text(
                    text = address,
                    fontSize = 18.sp,
                    fontWeight = FontWeight.SemiBold,
                    maxLines = 2
                )

                Spacer(modifier = Modifier.height(6.dp))

                Text(
                    text = description,
                    fontSize = 14.sp,
                    maxLines = 2,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                IconButton(
                    onClick = { viewModel.deleteProperty(property.property.propertyId) }
                ) {
                    Icon(
                        imageVector = Icons.Filled.Delete,
                        contentDescription = "Delete Property",
                        tint = MaterialTheme.colorScheme.error
                    )
                }
            }
        }
    }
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