package com.example.recola
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.foundation.layout.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Settings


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
                Icon(Icons.Default.Settings, contentDescription = "Filter")
                Spacer(Modifier.width(4.dp))
                Text("Filters")
            }
        }

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            item {
                PropertyCard(
                    title = "Property #1",
                    address = "12 West Street, Sheffield S1 4GH",
                    description = "Spacious 2-bedroom flat located in the heart of the city. Close to local shops and transport links.",
                    onClick = { navController.navigate("tenantsBills/1") }
                )
            }
            item {
                PropertyCard(
                    title = "Property #2",
                    address = "22 Highfield Road, Sheffield S11 7PT",
                    description = "Modern 3-bedroom semi-detached house with a private garden and driveway.",
                    onClick = { navController.navigate("tenantsBills/2") }
                )
            }
            item {
                PropertyCard(
                    title = "Property #3",
                    address = "5 Meadow Lane, Sheffield S8 0XZ",
                    description = "Recently refurbished student property featuring 4 bedrooms and large communal space.",
                    onClick = { navController.navigate("tenantsBills/3") }
                )
            }
            item {
                PropertyCard(
                    title = "Property #4",
                    address = "89 London Road, Sheffield S2 4LR",
                    description = "1-bedroom apartment ideal for professionals. Includes balcony and modern kitchen.",
                    onClick = { navController.navigate("tenantsBills/4") }
                )
            }
            item {
                PropertyCard(
                    title = "Property #5",
                    address = "45 Park View, Sheffield S10 3RA",
                    description = "Luxury penthouse with scenic park views and two allocated parking spaces.",
                    onClick = { navController.navigate("tenantsBills/5") }
                )
            }
            item {
                PropertyCard(
                    title = "Property #6",
                    address = "8 Riverside Court, Sheffield S9 1QL",
                    description = "Quiet riverside apartment with two bedrooms and open-plan kitchen/living area.",
                    onClick = { navController.navigate("tenantsBills/6") }
                )
            }
        }
    }
}

@Composable
fun PropertyCard(title: String, address: String, description: String, onClick: () -> Unit) {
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

