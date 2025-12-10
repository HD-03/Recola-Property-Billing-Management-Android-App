package com.example.recola
import android.content.Context
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.navigation.compose.rememberNavController
import androidx.compose.material3.Text
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.ui.Alignment
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.foundation.clickable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.recola.landlord.LandlordViewModel
import com.example.recola.navigation.BottomNavItem
import com.example.recola.navigation.BottomNavbar
import com.example.recola.navigation.NavGraph


@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RecolaApp() {
    val navController = rememberNavController()
    var isOnline by remember { mutableStateOf(false) }

//    val lvm: LandlordViewModel = viewModel()
//    val landlord by lvm.landlord.collectAsState(initial = null)

    val context = LocalContext.current
    val prefs = context.getSharedPreferences("prefs", Context.MODE_PRIVATE)
    val setupComplete = prefs.getBoolean("landlord_setup_complete", false)

    val startDestination = if (setupComplete)
        BottomNavItem.Properties.route
    else
        "editLandlord"

    Scaffold(
        topBar = {
            CenterAlignedTopAppBar(
                title = {
                    Row(
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(14.dp)
                                .background(
                                    color = if (isOnline) Color.Green else Color.Red,
                                    shape = CircleShape
                                )
                                .clickable { isOnline = !isOnline }
                        )

                        Spacer(Modifier.width(8.dp))
                        Text("ReCoLA")
                    }
                },
                actions = {
                    TextButton(onClick = { navController.navigate("signin") }) {
                        Text("Sign in")
                    }
                }
            )

        },
        bottomBar = {
            BottomNavbar(navController)
        }
    ) { innerPadding ->
        Box(modifier = Modifier.padding(innerPadding)) {
            NavGraph(navController, startDestination)
        }
    }
}

