package com.rustore.navigation

import android.content.Context
import androidx.compose.runtime.Composable
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import com.rustore.ui.screens.onboarding.OnboardingScreen
import com.rustore.ui.screens.showcase.ShowcaseScreen
import com.rustore.ui.screens.appdetails.AppDetailsScreen
import com.rustore.ui.screens.categories.CategoriesScreen
import com.rustore.ui.screens.screenshots.ScreenshotsScreen
import com.rustore.util.PreferencesManager
import com.rustore.data.model.Category
import android.net.Uri
import androidx.navigation.NavType
import androidx.navigation.navArgument

object Routes {
    const val ONBOARDING = "onboarding"
    const val SHOWCASE = "showcase"
    const val SHOWCASE_BY_CATEGORY = "showcase/{category}"
    const val APP_DETAILS = "app_details/{appId}"
    const val CATEGORIES = "categories"
    const val SCREENSHOTS = "screenshots/{screenshots}/{initialIndex}"
    
    fun appDetails(appId: String) = "app_details/$appId"
    fun showcaseByCategory(category: String) = "showcase/$category"
    fun screenshots(screenshots: List<String>, initialIndex: Int): String {
        val screenshotsParam = screenshots.joinToString(",") { Uri.encode(it) }
        return "screenshots/$screenshotsParam/$initialIndex"
    }
}

@Composable
fun NavGraph(
    navController: NavHostController,
    context: Context
) {
    val preferencesManager = PreferencesManager(context)
    val startDestination = if (preferencesManager.isOnboardingShown()) {
        Routes.SHOWCASE
    } else {
        Routes.ONBOARDING
    }
    
    NavHost(
        navController = navController,
        startDestination = startDestination
    ) {
        composable(Routes.ONBOARDING) {
            OnboardingScreen(
                onNavigateToShowcase = {
                    preferencesManager.setOnboardingShown()
                    navController.navigate(Routes.SHOWCASE) {
                        popUpTo(Routes.ONBOARDING) { inclusive = true }
                    }
                }
            )
        }
        
        composable(Routes.SHOWCASE) {
            ShowcaseScreen(
                onNavigateToAppDetails = { appId ->
                    navController.navigate(Routes.appDetails(appId))
                },
                onNavigateToCategories = {
                    navController.navigate(Routes.CATEGORIES)
                }
            )
        }
        
        composable(Routes.SHOWCASE_BY_CATEGORY) { backStackEntry ->
            val categoryName = backStackEntry.arguments?.getString("category") ?: ""
            val category = try {
                Category.valueOf(categoryName)
            } catch (e: IllegalArgumentException) {
                null
            }
            ShowcaseScreen(
                category = category,
                onNavigateToAppDetails = { appId ->
                    navController.navigate(Routes.appDetails(appId))
                },
                onNavigateToCategories = {
                    navController.navigate(Routes.CATEGORIES)
                }
            )
        }
        
        composable(Routes.CATEGORIES) {
            CategoriesScreen(
                onNavigateBack = {
                    navController.popBackStack()
                },
                onNavigateToShowcase = { category ->
                    if (category != null) {
                        navController.navigate(Routes.showcaseByCategory(category.name)) {
                            popUpTo(Routes.SHOWCASE) { inclusive = false }
                        }
                    } else {
                        navController.navigate(Routes.SHOWCASE) {
                            popUpTo(Routes.CATEGORIES) { inclusive = true }
                        }
                    }
                }
            )
        }
        
        composable(Routes.APP_DETAILS) { backStackEntry ->
            val appId = backStackEntry.arguments?.getString("appId") ?: ""
            AppDetailsScreen(
                appId = appId,
                onNavigateBack = {
                    navController.popBackStack()
                },
                onNavigateToScreenshots = { screenshots, initialIndex ->
                    navController.navigate(Routes.screenshots(screenshots, initialIndex))
                }
            )
        }
        
        composable(
            route = Routes.SCREENSHOTS,
            arguments = listOf(
                navArgument("screenshots") { type = NavType.StringType },
                navArgument("initialIndex") { type = NavType.IntType }
            )
        ) { backStackEntry ->
            val screenshotsParam = backStackEntry.arguments?.getString("screenshots") ?: ""
            val initialIndex = backStackEntry.arguments?.getInt("initialIndex") ?: 0
            val screenshots = screenshotsParam.split(",").map { Uri.decode(it) }
            ScreenshotsScreen(
                screenshots = screenshots,
                initialIndex = initialIndex,
                onNavigateBack = {
                    navController.popBackStack()
                }
            )
        }
    }
}

