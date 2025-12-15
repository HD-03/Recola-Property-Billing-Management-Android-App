package com.example.recola.bill

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.PrimaryTabRow
import androidx.compose.material3.Tab
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController

@Composable
fun BillsScreen(viewModel: BillViewModel, navController: NavController, startPage: Int = 0) {
    var selectedTabIndex by remember { mutableIntStateOf(startPage) }
    val tabTitles = listOf("Bills", "Invoices")
    if (startPage == 1) {
        val tenant by viewModel.tenant.collectAsState()
        viewModel.selectedTenant.value = tenant
    }
    Column(
        modifier = Modifier
    ) {
        Text("Bills", style = MaterialTheme.typography.titleLarge)
        PrimaryTabRow(
            selectedTabIndex = selectedTabIndex,
            modifier = Modifier.fillMaxWidth()
        ) {
            tabTitles.forEachIndexed { index, title ->
                Tab(
                    selected = selectedTabIndex == index,
                    onClick = { selectedTabIndex = index },
                    text = { Text(title) }
                )
            }
        }
        when (selectedTabIndex) {
            0 -> BillsList(viewModel, navController)
            1 -> InvoicesList(viewModel, navController)
        }
    }

}
