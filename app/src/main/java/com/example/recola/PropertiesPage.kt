package com.example.recola

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.FilterAlt
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.FontScaling
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController

@Composable
fun PropertiesPage(navController: NavController) {
    var searchQuery by remember { mutableStateOf("") }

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

            OutlinedButton(
                onClick = { /* TODO: implement filter logic */ },
                shape = RoundedCornerShape(12.dp)
            ) {
                Icon(Icons.Default.FilterAlt, contentDescription = "Filter")
                Spacer(Modifier.width(4.dp))
                Text("Filters")
            }
        }

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                PropertyCard(
                    title = "Herold Manor",
                    address = "12 West Street, Sheffield S1 4GH",
                    description = "Spacious 2-bedroom flat located in the heart of the city.",
                    imageRes = R.drawable.property1,
                    onClick = { navController.navigate("tenantsBills/1") }
                )
            }
            item {
                PropertyCard(
                    title = "RestLane Way",
                    address = "22 Highfield Road, Sheffield S11 7PT",
                    description = "Modern 3-bedroom house with private garden and driveway.",
                    imageRes = R.drawable.property2,
                    onClick = { navController.navigate("tenantsBills/2") }
                )
            }
            item {
                PropertyCard(
                    title = "Draycot Living",
                    address = "5 Meadow Lane, Sheffield S8 0XZ",
                    description = "Refurbished 4-bedroom student property with large communal area.",
                    imageRes = R.drawable.property3,
                    onClick = { navController.navigate("tenantsBills/3") }
                )
            }
            item {
                PropertyCard(
                    title = "Walowitz Manor",
                    address = "100 Dracokt Lane, Sheffield S8 0XZ",
                    description = "Refurbished 4-bedroom student property with large communal area.",
                    imageRes = R.drawable.property4,
                    onClick = { navController.navigate("tenantsBills/3") }
                )
            }
            // … add more items here as needed
        }
    }
}

@Composable
fun PropertyCard(
    title: String,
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
                    text = title,
                    fontSize = 25.sp,
                    style = MaterialTheme.typography.titleMedium.copy(
                        color = MaterialTheme.colorScheme.primary
                    ),
                    maxLines = 1

                )
                Spacer(Modifier.height(2.dp))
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