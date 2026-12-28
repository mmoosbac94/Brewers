package com.mmoosbac.brewersapp

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountCircle
import androidx.compose.material.icons.filled.AddCircle
import androidx.compose.material.icons.filled.Build
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavDestination.Companion.hasRoute
import androidx.navigation.NavDestination.Companion.hierarchy
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.compose.animation.core.snap
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.navigation
import androidx.navigation.compose.rememberNavController
import androidx.navigation.toRoute
import com.mmoosbac.brewersapp.beerCollection.presentation.screens.AddBeer
import com.mmoosbac.brewersapp.beerCollection.presentation.screens.AddBeerScreen
import com.mmoosbac.brewersapp.beerCollection.presentation.screens.BeerCollectionScreen
import com.mmoosbac.brewersapp.beerCollection.presentation.screens.BeerDetail
import com.mmoosbac.brewersapp.beerCollection.presentation.screens.BeerDetailScreen
import com.mmoosbac.brewersapp.beerCollection.presentation.viewmodels.BeerListViewModel
import com.mmoosbac.brewersapp.calculation.domain.models.CalculationType
import com.mmoosbac.brewersapp.calculation.presentation.screens.CalculationDetailContent
import com.mmoosbac.brewersapp.calculation.presentation.screens.CalculationGridContent
import com.mmoosbac.brewersapp.calculation.presentation.screens.components.SimpleTopBar
import com.mmoosbac.brewersapp.profile.presentation.screens.LoggedInRoot
import com.mmoosbac.brewersapp.profile.presentation.events.RegistrationOutcome
import com.mmoosbac.brewersapp.profile.presentation.screens.ProfileRoot
import com.mmoosbac.brewersapp.profile.presentation.screens.RegistrationSuccessScreen
import com.mmoosbac.brewersapp.profile.presentation.screens.SignUpRoot
import com.mmoosbac.brewersapp.ui.theme.BrewersAppTheme
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.serialization.Serializable

@Serializable
object CalculationRoute

@Serializable
data class CalculationDetail(val type: CalculationType)

@Serializable
object BeerCollectionRoute

@Serializable
object ProfileRoute

@Serializable
object BeerGraph

@Serializable
object CalculationGraph

@Serializable
object ProfileGraph

@Serializable
object SignUpRoute

@Serializable
data class RegistrationSuccessRoute(val outcome: RegistrationOutcome)

@Serializable
object LoggedInRoute

@AndroidEntryPoint
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            BrewersAppTheme {
                val navController = rememberNavController()
                val navBackStackEntry by navController.currentBackStackEntryAsState()
                val currentDestination = navBackStackEntry?.destination

                val isTopLevelDestination = currentDestination?.let {
                    it.hasRoute<CalculationRoute>() || it.hasRoute<BeerCollectionRoute>() || it.hasRoute<ProfileRoute>() || it.hasRoute<LoggedInRoute>()
                } ?: true

                val title = when {
                    currentDestination?.hasRoute<CalculationDetail>() == true -> {
                        val detail = navBackStackEntry?.toRoute<CalculationDetail>()
                        detail?.type?.toString() ?: "Berechnung"
                    }

                    currentDestination?.hasRoute<BeerDetail>() == true -> {
                        val route = navBackStackEntry?.toRoute<BeerDetail>()
                        val beer = route?.let { route ->
                            navController.getBackStackEntry<BeerGraph>().let { entry ->
                                hiltViewModel<BeerListViewModel>(entry).state.value.beers.find { it.id == route.beerId }
                            }
                        }
                        beer?.name ?: "Bierdetails"
                    }

                    currentDestination?.hasRoute<AddBeer>() == true -> "Bier hinzufügen"
                    currentDestination?.hasRoute<BeerCollectionRoute>() == true -> "Verkostung"
                    currentDestination?.hasRoute<ProfileRoute>() == true -> "Profil"
                    currentDestination?.hasRoute<SignUpRoute>() == true -> "Registrieren"
                    currentDestination?.hasRoute<RegistrationSuccessRoute>() == true -> "Registrierung"
                    currentDestination?.hasRoute<LoggedInRoute>() == true -> "Profil"
                    else -> "Berechnungen"
                }

                val currentTab = when {
                    currentDestination?.hierarchy?.any { it.hasRoute<CalculationGraph>() } == true -> CalculationRoute
                    currentDestination?.hierarchy?.any { it.hasRoute<BeerGraph>() } == true -> BeerCollectionRoute
                    currentDestination?.hierarchy?.any { it.hasRoute<ProfileGraph>() } == true -> ProfileRoute
                    else -> ProfileRoute
                }
                Scaffold(modifier = Modifier.fillMaxSize(), topBar = {
                    SimpleTopBar(
                        title = title,
                        onBack = if (!isTopLevelDestination && navController.previousBackStackEntry != null) {
                            { navController.popBackStack() }
                        } else null)
                }, bottomBar = {
                    NavigationBar {
                        NavigationBarItem(
                            selected = currentTab == CalculationRoute,
                            onClick = {
                                navController.navigate(CalculationGraph) {
                                    popUpTo(navController.graph.findStartDestination().id) {
                                        saveState = true
                                    }
                                    launchSingleTop = true
                                    restoreState = true
                                }
                            },
                            icon = { Icon(Icons.Default.Build, "Calculate") },
                            label = { Text("Berechnungen") })
                        NavigationBarItem(
                            selected = currentTab == BeerCollectionRoute,
                            onClick = {
                                navController.navigate(BeerGraph) {
                                    popUpTo(navController.graph.findStartDestination().id) {
                                        saveState = true
                                    }
                                    launchSingleTop = true
                                    restoreState = true
                                }
                            },
                            icon = { Icon(Icons.Default.AddCircle, "Collection") },
                            label = { Text("Verkostung") })
                        NavigationBarItem(
                            selected = currentTab == ProfileRoute,
                            onClick = {
                                navController.navigate(ProfileGraph) {
                                    popUpTo(navController.graph.findStartDestination().id) {
                                        saveState = true
                                    }
                                    launchSingleTop = true
                                    restoreState = true
                                }
                            },
                            icon = { Icon(Icons.Default.AccountCircle, "Profile") },
                            label = { Text("Profil") })
                    }
                }) { innerPadding ->
                    NavHost(
                        navController = navController,
                        startDestination = CalculationGraph,
                        modifier = Modifier.padding(innerPadding),
                        enterTransition = { fadeIn(animationSpec = snap()) },
                        exitTransition = { fadeOut(animationSpec = snap()) },
                        popEnterTransition = { fadeIn(animationSpec = snap()) },
                        popExitTransition = { fadeOut(animationSpec = snap()) }
                    ) {
                        navigation<CalculationGraph>(startDestination = CalculationRoute) {
                            composable<CalculationRoute> {
                                CalculationGridContent(
                                    navController = navController
                                )
                            }
                            composable<CalculationDetail> { backStackEntry ->
                                val detail = backStackEntry.toRoute<CalculationDetail>()
                                CalculationDetailContent(detail = detail)
                            }
                        }

                        navigation<ProfileGraph>(startDestination = ProfileRoute) {
                            composable<ProfileRoute> {
                                ProfileRoot(
                                    onNavigateToSignUp = { navController.navigate(SignUpRoute) },
                                    onNavigateToLoggedIn = { navController.navigate(LoggedInRoute) }
                                )
                            }
                            composable<LoggedInRoute> {
                                LoggedInRoot(
                                    onNavigateToLogin = {
                                        navController.navigate(ProfileRoute) {
                                            popUpTo(ProfileGraph) { inclusive = false }
                                        }
                                    }
                                )
                            }
                            composable<SignUpRoute> {
                                SignUpRoot(
                                    onNavigateToRegistrationSuccess = { outcome ->
                                        navController.navigate(RegistrationSuccessRoute(outcome)) {
                                            popUpTo(SignUpRoute) { inclusive = true }
                                        }
                                    }
                                )
                            }
                            composable<RegistrationSuccessRoute> { backStackEntry ->
                                RegistrationSuccessScreen(
                                    outcome = backStackEntry.toRoute<RegistrationSuccessRoute>().outcome,
                                    onProfileClick = {
                                        navController.navigate(ProfileRoute) {
                                            popUpTo(ProfileGraph) { inclusive = false }
                                        }
                                    }
                                )
                            }
                        }

                        navigation<BeerGraph>(startDestination = BeerCollectionRoute) {
                            composable<BeerCollectionRoute> { backStackEntry ->
                                val parentEntry = remember(backStackEntry) {
                                    navController.getBackStackEntry<BeerGraph>()
                                }
                                val viewModel: BeerListViewModel = hiltViewModel(parentEntry)
                                val state by viewModel.state.collectAsStateWithLifecycle()

                                BeerCollectionScreen(
                                    state = state,
                                    onAddBeerClick = { navController.navigate(AddBeer) },
                                    onBeerClick = { beer -> navController.navigate(BeerDetail(beer.id)) })
                            }

                            composable<AddBeer> { backStackEntry ->
                                val parentEntry = remember(backStackEntry) {
                                    navController.getBackStackEntry<BeerGraph>()
                                }
                                val viewModel: BeerListViewModel = hiltViewModel(parentEntry)

                                AddBeerScreen(
                                    onBack = { navController.popBackStack() },
                                    onAction = viewModel::onAction
                                )
                            }

                            composable<BeerDetail> { backStackEntry ->
                                val route = backStackEntry.toRoute<BeerDetail>()
                                val parentEntry = remember(backStackEntry) {
                                    navController.getBackStackEntry<BeerGraph>()
                                }
                                val viewModel: BeerListViewModel = hiltViewModel(parentEntry)
                                val state by viewModel.state.collectAsStateWithLifecycle()
                                val beer = state.beers.find { it.id == route.beerId }

                                if (beer != null) {
                                    BeerDetailScreen(beer = beer)
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
