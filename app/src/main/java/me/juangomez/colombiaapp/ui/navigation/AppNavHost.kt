package me.juangomez.colombiaapp.ui.navigation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import me.juangomez.colombiaapp.ui.screens.CommunityScreen
import me.juangomez.colombiaapp.ui.screens.LoginScreen
import me.juangomez.colombiaapp.ui.screens.MyPlacesScreen
import me.juangomez.colombiaapp.ui.screens.PlaceDetailScreen
import me.juangomez.colombiaapp.ui.screens.RegisterScreen
import me.juangomez.colombiaapp.ui.viewmodel.CommunityEffect
import me.juangomez.colombiaapp.ui.viewmodel.CommunityViewModel
import me.juangomez.colombiaapp.ui.viewmodel.LoginEffect
import me.juangomez.colombiaapp.ui.viewmodel.LoginViewModel
import me.juangomez.colombiaapp.ui.viewmodel.MyPlacesEffect
import me.juangomez.colombiaapp.ui.viewmodel.MyPlacesViewModel
import me.juangomez.colombiaapp.ui.viewmodel.PlaceDetailEffect
import me.juangomez.colombiaapp.ui.viewmodel.PlaceDetailViewModel
import me.juangomez.colombiaapp.ui.viewmodel.RegisterEffect
import me.juangomez.colombiaapp.ui.viewmodel.RegisterViewModel

@Composable
fun AppNavHost(
    navController: NavHostController,
    startDestination: AppRoute,
    modifier: Modifier = Modifier
) {
    NavHost(
        navController = navController,
        startDestination = startDestination,
        modifier = modifier
    ) {
        composable<AppRoute.Login> {
            val viewModel: LoginViewModel = hiltViewModel()
            val uiState by viewModel.uiState.collectAsStateWithLifecycle()

            LaunchedEffect(viewModel) {
                viewModel.effects.collect { effect ->
                    when (effect) {
                        LoginEffect.NavigateToMyPlaces -> {
                            navController.navigate(AppRoute.MyPlaces) {
                                popUpTo<AppRoute.Login> { inclusive = true }
                                launchSingleTop = true
                            }
                        }

                        LoginEffect.NavigateToRegister -> {
                            navController.navigate(AppRoute.Register) {
                                launchSingleTop = true
                            }
                        }
                    }
                }
            }

            LoginScreen(
                state = uiState,
                onEvent = viewModel::onEvent
            )
        }

        composable<AppRoute.Register> {
            val viewModel: RegisterViewModel = hiltViewModel()
            val uiState by viewModel.uiState.collectAsStateWithLifecycle()

            LaunchedEffect(viewModel) {
                viewModel.effects.collect { effect ->
                    when (effect) {
                        RegisterEffect.NavigateToMyPlaces -> {
                            navController.navigate(AppRoute.MyPlaces) {
                                popUpTo<AppRoute.Login> { inclusive = true }
                                launchSingleTop = true
                            }
                        }

                        RegisterEffect.NavigateBackToLogin -> {
                            navController.popBackStack()
                        }
                    }
                }
            }

            RegisterScreen(
                state = uiState,
                onEvent = viewModel::onEvent
            )
        }

        composable<AppRoute.MyPlaces> {
            val viewModel: MyPlacesViewModel = hiltViewModel()
            val uiState by viewModel.uiState.collectAsStateWithLifecycle()

            LaunchedEffect(viewModel) {
                viewModel.effects.collect { effect ->
                    when (effect) {
                        is MyPlacesEffect.NavigateToDetail -> {
                            navController.navigate(AppRoute.PlaceDetail(effect.placeId)) {
                                launchSingleTop = true
                            }
                        }

                        MyPlacesEffect.NavigateToCommunity -> {
                            navController.navigate(AppRoute.Community) {
                                popUpTo<AppRoute.MyPlaces> { saveState = true }
                                launchSingleTop = true
                                restoreState = true
                            }
                        }

                        MyPlacesEffect.NavigateToLogin -> {
                            navController.navigate(AppRoute.Login) {
                                popUpTo<AppRoute.MyPlaces> { inclusive = true }
                                launchSingleTop = true
                            }
                        }
                    }
                }
            }

            MyPlacesScreen(
                state = uiState,
                onEvent = viewModel::onEvent
            )
        }

        composable<AppRoute.Community> {
            val viewModel: CommunityViewModel = hiltViewModel()
            val uiState by viewModel.uiState.collectAsStateWithLifecycle()

            LaunchedEffect(viewModel) {
                viewModel.effects.collect { effect ->
                    when (effect) {
                        CommunityEffect.NavigateToMyPlaces -> {
                            navController.navigate(AppRoute.MyPlaces) {
                                popUpTo<AppRoute.MyPlaces> { saveState = true }
                                launchSingleTop = true
                                restoreState = true
                            }
                        }

                        CommunityEffect.NavigateToLogin -> {
                            navController.navigate(AppRoute.Login) {
                                popUpTo<AppRoute.MyPlaces> { inclusive = true }
                                launchSingleTop = true
                            }
                        }
                    }
                }
            }

            CommunityScreen(
                state = uiState,
                onEvent = viewModel::onEvent
            )
        }

        composable<AppRoute.PlaceDetail> {
            val viewModel: PlaceDetailViewModel = hiltViewModel()
            val uiState by viewModel.uiState.collectAsStateWithLifecycle()

            LaunchedEffect(viewModel) {
                viewModel.effects.collect { effect ->
                    when (effect) {
                        PlaceDetailEffect.NavigateBack,
                        PlaceDetailEffect.NavigateToMyPlaces -> {
                            navController.popBackStack<AppRoute.MyPlaces>(inclusive = false)
                        }

                        PlaceDetailEffect.NavigateToCommunity -> {
                            navController.navigate(AppRoute.Community) {
                                popUpTo<AppRoute.MyPlaces> { saveState = true }
                                launchSingleTop = true
                                restoreState = true
                            }
                        }
                    }
                }
            }

            PlaceDetailScreen(
                state = uiState,
                onEvent = viewModel::onEvent
            )
        }
    }
}
