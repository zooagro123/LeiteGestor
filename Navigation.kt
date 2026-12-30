package com.leitegestor.presentation.ui.navigation

import androidx.compose.runtime.Composable
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavGraphBuilder
import androidx.navigation.compose.composable
import androidx.navigation.compose.navigation
import com.leitegestor.presentation.ui.dashboard.DashboardScreen
import com.leitegestor.presentation.ui.property.PropertyListScreen
import com.leitegestor.presentation.ui.property.PropertyFormScreen
import com.leitegestor.presentation.ui.property.PropertyDetailScreen

@Composable
fun AppNavHost(
    navController: androidx.navigation.NavController,
    startDestination: String = NavigationRoutes.DASHBOARD
) {
    androidx.navigation.compose.NavHost(navController, startDestination) {
        composable(NavigationRoutes.DASHBOARD) {
            DashboardScreen(
                onNavigateToProperties = { navController.navigate(NavigationRoutes.PROPERTIES) },
                onNavigateToProduction = { navController.navigate(NavigationRoutes.PRODUCTION) }
            )
        }

        // Properties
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

        // Production (placeholder)
        composable(NavigationRoutes.PRODUCTION) {
            androidx.compose.material3.Text(
                text = "Produção de Leite - Em desenvolvimento",
                style = androidx.compose.material3.MaterialTheme.typography.titleLarge,
                modifier = androidx.compose.foundation.layout.Modifier
                    .fillMaxSize()
                    .padding(16.dp)
            )
        }
    }
}

object NavigationRoutes {
    const val DASHBOARD = "dashboard"
    const val PROPERTIES = "properties"
    const val PROPERTY_FORM = "property_form"
    const val PROPERTY_DETAIL = "property_detail"
    const val PRODUCTION = "production"
    const val HERD = "herd"
    const val REPRODUCTION = "reproduction"
    const val FEEDING = "feeding"
    const val HEALTH = "health"
    const val FINANCIAL = "financial"
    const val INDICATORS = "indicators"
    const val REPORTS = "reports"
    const val SETTINGS = "settings"
    const val BACKUP = "backup"
}