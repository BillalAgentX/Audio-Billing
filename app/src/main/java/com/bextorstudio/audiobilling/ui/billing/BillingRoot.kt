package com.bextorstudio.audiobilling.ui.billing

import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Inventory2
import androidx.compose.material.icons.outlined.ReceiptLong
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavDestination.Companion.hierarchy
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.bextorstudio.audiobilling.BillingApplication
import com.bextorstudio.audiobilling.ui.billing.bill.BillScreen
import com.bextorstudio.audiobilling.ui.billing.products.ProductsScreen

private object BillingRoutes {
    const val BILL = "bill"
    const val PRODUCTS = "products"
}

@Composable
fun BillingRoot() {
    val app = LocalContext.current.applicationContext as BillingApplication
    val viewModel: BillingViewModel = viewModel(
        factory = BillingViewModelFactory(app.productRepository)
    )
    val navController = rememberNavController()
    val backStack by navController.currentBackStackEntryAsState()
    val current = backStack?.destination

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        bottomBar = {
            NavigationBar {
                NavigationBarItem(
                    selected = current?.hierarchy?.any { it.route == BillingRoutes.BILL } == true,
                    onClick = {
                        navController.navigate(BillingRoutes.BILL) {
                            popUpTo(BillingRoutes.BILL) { inclusive = false }
                            launchSingleTop = true
                        }
                    },
                    icon = { Icon(Icons.Outlined.ReceiptLong, contentDescription = null) },
                    label = { Text("Bill") }
                )
                NavigationBarItem(
                    selected = current?.hierarchy?.any { it.route == BillingRoutes.PRODUCTS } == true,
                    onClick = {
                        navController.navigate(BillingRoutes.PRODUCTS) {
                            popUpTo(BillingRoutes.BILL) { inclusive = false }
                            launchSingleTop = true
                        }
                    },
                    icon = { Icon(Icons.Outlined.Inventory2, contentDescription = null) },
                    label = { Text("Products") }
                )
            }
        }
    ) { innerPadding ->
        NavHost(
            navController = navController,
            startDestination = BillingRoutes.BILL,
            modifier = Modifier.padding(innerPadding)
        ) {
            composable(BillingRoutes.BILL) {
                BillScreen(
                    viewModel = viewModel,
                    onManageProducts = { navController.navigate(BillingRoutes.PRODUCTS) }
                )
            }
            composable(BillingRoutes.PRODUCTS) {
                ProductsScreen(viewModel = viewModel)
            }
        }
    }
}
