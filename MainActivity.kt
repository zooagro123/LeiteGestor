package com.leitegestor

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.viewModels
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.hilt.navigation.compose.hiltNavController
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.leitegestor.presentation.ui.dashboard.DashboardScreen
import com.leitegestor.presentation.ui.property.PropertyFormScreen
import com.leitegestor.presentation.ui.property.PropertyListScreen
import com.leitegestor.presentation.ui.property.PropertyDetailScreen
import com.leitegestor.presentation.ui.navigation.NavigationRoutes
import com.leitegestor.presentation.ui.theme.LeiteGestorTheme
import com.leitegestor.presentation.viewmodel.DashboardViewModel
import com.leitegestor.presentation.viewmodel.PropertyViewModel
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class MainActivity : ComponentActivity() {

    private val dashboardViewModel: DashboardViewModel by viewModel()
    private val propertyViewModel: PropertyViewModel by viewModel()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            LeiteGestorTheme {
                MaterialTheme {
                    Surface(
                        modifier = androidx.compose.ui.Modifier.fillMaxSize(),
                        color = MaterialTheme.colorScheme.background
                    ) {
                        val navController = rememberNavController()
                        AppNavHost(navController)
                    }
                }
            }
        }
    }
}

@Composable
fun AppNavHost(navController: androidx.navigation.NavController) {
    NavHost(navController, startDestination = NavigationRoutes.DASHBOARD) {
        composable(NavigationRoutes.DASHBOARD) {
            DashboardScreen(
                onNavigateToProperties = { navController.navigate(NavigationRoutes.PROPERTIES) },
                onNavigateToProduction = { navController.navigate(NavigationRoutes.PRODUCTION) }
            )
        }

        composable(NavigationRoutes.PROPERTIES) {
            PropertyListScreen(
                onAddProperty = { navController.navigate(NavigationRoutes.PROPERTY_FORM) },
                onEditProperty = { id -> navController.navigate("${NavigationRoutes.PROPERTY_FORM}/$id") },
                onPropertyDetail = { id -> navController.navigate("${NavigationRoutes.PROPERTY_DETAIL}/$id") }
            )
        }

        composable(
            route = "${NavigationRoutes.PROPERTY_FORM}/?propertyId",
            arguments = listOf(androidx.navigation.navArgument("propertyId") { type = androidx.navigation.NavType.LongType })
        ) { backStackEntry ->
            val propertyId = backStackEntry.getLong("propertyId") ?: -1L
            PropertyFormScreen(
                propertyId = if (propertyId == -1L) null else propertyId,
                onSave = { navController.popBackStack() },
                onCancel = { navController.popBackStack() }
            )
        }

        composable(
            route = "${NavigationRoutes.PROPERTY_DETAIL}/$propertyId",
            arguments = listOf(androidx.navigation.navArgument("propertyId") { type = androidx.navigation.NavType.LongType })
        ) { backStackEntry ->
            val propertyId = backStackEntry.getLong("propertyId") ?: 0L
            PropertyDetailScreen(
                propertyId = propertyId,
                onBack = { navController.popBackStack() }
            )
        }

        composable(NavigationRoutes.PRODUCTION) {
            androidx.compose.material3.Text(
                text = "Produção de Leite - Em desenvolvimento",
                style = androidx.compose.material3.MaterialTheme.typography.titleLarge,
                modifier = androidx.compose.foundation.layout.Modifier
                    .fillMaxSize()
                    .padding(16.dp)
            )
        }

        composable(NavigationRoutes.HERD) {
            androidx.compose.material3.Text(
                text = "Rebanho - Em desenvolvimento",
                style = androidx.compose.material3.MaterialTheme.typography.titleLarge,
                modifier = androidx.compose.foundation.layout.Modifier
                    .fillMaxSize()
                    .padding(16.dp)
            )
        }

        composable(NavigationRoutes.REPRODUCTION) {
            androidx.compose.material3.Text(
                text = "Reprodução - Em desenvolvimento",
                style = androidx.compose.material3.MaterialTheme.typography.titleLarge,
                modifier = androidx.compose.foundation.layout.Modifier
                    .fillMaxSize()
                    .padding(16.dp)
            )
        }

        composable(NavigationRoutes.FEEDING) {
            androidx.compose.material3.Text(
                text = "Alimentação - Em desenvolvimento",
                style = androidx.compose.material3.MaterialTheme.typography.titleLarge,
                modifier = androidx.compose.foundation.layout.Modifier
                    .fillMaxSize()
                    .padding(16.dp)
            )
        }

        composable(NavigationRoutes.HEALTH) {
            androidx.compose.material3.Text(
                text = "Sanidade - Em desenvolvimento",
                style = androidx.compose.material3.MaterialTheme.typography.titleLarge,
                modifier = androidx.compose.foundation.layout.Modifier
                    .fillMaxSize()
                    .padding(16.dp)
            )
        }

        composable(NavigationRoutes.FINANCIAL) {
            androidx.compose.material3.Text(
                text = "Financeiro - Em desenvolvimento",
                style = androidx.compose.material3.MaterialTheme.typography.titleLarge,
                modifier = androidx.compose.foundation.layout.Modifier
                    .fillMaxSize()
                    .padding(16.dp)
            )
        }

        composable(NavigationRoutes.INDICATORS) {
            androidx.compose.material3.Text(
                text = "Indicadores - Em desenvolvimento",
                style = androidx.compose.material3.MaterialTheme.typography.titleLarge,
                modifier = androidx.compose.foundation.layout.Modifier
                    .fillMaxSize()
                    .padding(16.dp)
            )
        }

        composable(NavigationRoutes.REPORTS) {
            androidx.compose.material3.Text(
                text = "Relatórios - Em desenvolvimento",
                style = androidx.compose.material3.MaterialTheme.typography.titleLarge,
                modifier = androidx.compose.foundation.layout.Modifier
                    .fillMaxSize()
                    .padding(16.dp)
            )
        }

        composable(NavigationRoutes.SETTINGS) {
            androidx.compose.material3.Text(
                text = "Configurações - Em desenvolvimento",
                style = androidx.compose.material3.MaterialTheme.typography.titleLarge,
                modifier = androidx.compose.foundation.layout.Modifier
                    .fillMaxSize()
                    .padding(16.dp)
            )
        }

        composable(NavigationRoutes.BACKUP) {
            androidx.compose.material3.Text(
                text = "Backup - Em desenvolvimento",
                style = androidx.compose.material3.MaterialTheme.typography.titleLarge,
                modifier = androidx.compose.foundation.layout.Modifier
                    .fillMaxSize()
                    .padding(16.dp)
            )
        }
    }
}