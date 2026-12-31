package com.application.synccartandroid.ui.navigation

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.navigation3.rememberViewModelStoreNavEntryDecorator
import androidx.navigation3.runtime.NavKey
import androidx.navigation3.runtime.entryProvider
import androidx.navigation3.runtime.rememberNavBackStack
import androidx.navigation3.runtime.rememberSaveableStateHolderNavEntryDecorator
import androidx.navigation3.ui.NavDisplay
import com.application.synccartandroid.data.local.SessionManager
import com.application.synccartandroid.ui.home.HomeScreen
import com.application.synccartandroid.ui.home.HomeViewModel
import com.application.synccartandroid.ui.house.HouseSetupScreen
import com.application.synccartandroid.ui.house.HouseSetupViewModel
import com.application.synccartandroid.ui.login.LoginScreen
import com.application.synccartandroid.ui.login.LoginViewModel
import com.application.synccartandroid.ui.register.RegisterScreen
import com.application.synccartandroid.ui.register.RegisterViewModel
import com.application.synccartandroid.ui.welcome.WelcomeScreen
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import kotlinx.serialization.Serializable

@Serializable
data object WelcomeRoute : NavKey

@Serializable
data object LoginRoute : NavKey

@Serializable
data object RegisterRoute : NavKey

@Serializable
data class HouseSetupRoute(
    val userId: Int,
    val userEmail: String
) : NavKey

@Serializable
data class HomeRoute(
    val userId: Int,
    val userEmail: String,
    val houseId: Int
) : NavKey

@Composable
fun AppNavigation(modifier: Modifier = Modifier) {
    val context = LocalContext.current
    val sessionManager = remember(context) { SessionManager(context.applicationContext) }
    var startRoute by remember { mutableStateOf<NavKey?>(null) }

    LaunchedEffect(sessionManager) {
        val session = sessionManager.sessionFlow.first()
        startRoute = when {
            session == null -> WelcomeRoute
            session.houseId == null -> HouseSetupRoute(
                userId = session.userId,
                userEmail = session.userEmail
            )
            else -> HomeRoute(
                userId = session.userId,
                userEmail = session.userEmail,
                houseId = session.houseId
            )
        }
    }

    val resolvedStartRoute = startRoute
    if (resolvedStartRoute == null) {
        Box(
            modifier = modifier.fillMaxSize(),
            contentAlignment = Alignment.Center
        ) {
            CircularProgressIndicator()
        }
    } else {
        AppNavHost(
            startRoute = resolvedStartRoute,
            sessionManager = sessionManager,
            modifier = modifier
        )
    }
}

@Composable
private fun AppNavHost(
    startRoute: NavKey,
    sessionManager: SessionManager,
    modifier: Modifier = Modifier
) {
    val backStack = rememberNavBackStack(startRoute)
    val scope = rememberCoroutineScope()

    NavDisplay(
        backStack = backStack,
        onBack = { backStack.removeLastOrNull() },
        modifier = modifier,
        entryDecorators = listOf(
            rememberSaveableStateHolderNavEntryDecorator(),
            rememberViewModelStoreNavEntryDecorator()
        ),
        entryProvider = entryProvider {
            entry<WelcomeRoute> {
                WelcomeScreen(
                    onNavigateToLogin = {
                        if (backStack.lastOrNull() != LoginRoute) {
                            backStack.add(LoginRoute)
                        }
                    },
                    onNavigateToRegister = {
                        if (backStack.lastOrNull() != RegisterRoute) {
                            backStack.add(RegisterRoute)
                        }
                    }
                )
            }

            entry<LoginRoute> {
                val loginViewModel: LoginViewModel = viewModel()
                val uiState by loginViewModel.uiState.collectAsState()

                LoginScreen(
                    uiState = uiState,
                    onLoginClick = { email, password ->
                        loginViewModel.login(
                            email = email,
                            password = password,
                            onSuccess = { userId, loggedEmail, houseId ->
                                scope.launch {
                                    sessionManager.saveSession(
                                        userId = userId,
                                        email = loggedEmail,
                                        houseId = houseId
                                    )
                                    backStack.clear()
                                    if (houseId == null) {
                                        backStack.add(
                                            HouseSetupRoute(
                                                userId = userId,
                                                userEmail = loggedEmail
                                            )
                                        )
                                    } else {
                                        backStack.add(
                                            HomeRoute(
                                                userId = userId,
                                                userEmail = loggedEmail,
                                                houseId = houseId
                                            )
                                        )
                                    }
                                }
                            }
                        )
                    },
                    onClearError = loginViewModel::clearError,
                    onBackClick = {
                        backStack.removeLastOrNull()
                    },
                    onForgotPasswordClick = {
                        // Recuperación de contraseña más adelante
                    },
                    onNavigateToRegister = {
                        backStack.removeLastOrNull()
                        if (backStack.lastOrNull() != RegisterRoute) {
                            backStack.add(RegisterRoute)
                        }
                    }
                )
            }

            entry<RegisterRoute> {
                val registerViewModel: RegisterViewModel = viewModel()
                val uiState by registerViewModel.uiState.collectAsState()

                RegisterScreen(
                    uiState = uiState,
                    onRegisterClick = { email, password ->
                        registerViewModel.register(
                            email = email,
                            password = password,
                            onSuccess = { userId, registeredEmail ->
                                scope.launch {
                                    sessionManager.saveSession(
                                        userId = userId,
                                        email = registeredEmail,
                                        houseId = null
                                    )
                                    backStack.clear()
                                    backStack.add(
                                        HouseSetupRoute(
                                            userId = userId,
                                            userEmail = registeredEmail
                                        )
                                    )
                                }
                            }
                        )
                    },
                    onClearError = registerViewModel::clearError,
                    onBackClick = {
                        backStack.removeLastOrNull()
                    },
                    onNavigateToLogin = {
                        backStack.removeLastOrNull()
                        if (backStack.lastOrNull() != LoginRoute) {
                            backStack.add(LoginRoute)
                        }
                    }
                )
            }

            entry<HouseSetupRoute> { key ->
                val houseSetupViewModel: HouseSetupViewModel = viewModel()
                val uiState by houseSetupViewModel.uiState.collectAsState()

                HouseSetupScreen(
                    onCreateHouse = { houseName ->
                        houseSetupViewModel.createHouse(
                            userId = key.userId,
                            houseName = houseName,
                            onSuccess = { houseId ->
                                scope.launch {
                                    sessionManager.updateHouseId(houseId)
                                    backStack.clear()
                                    backStack.add(
                                        HomeRoute(
                                            userId = key.userId,
                                            userEmail = key.userEmail,
                                            houseId = houseId
                                        )
                                    )
                                }
                            }
                        )
                    },
                    onJoinHouse = { inviteCode ->
                        houseSetupViewModel.joinHouse(
                            userId = key.userId,
                            code = inviteCode,
                            onSuccess = { houseId ->
                                scope.launch {
                                    sessionManager.updateHouseId(houseId)
                                    backStack.clear()
                                    backStack.add(
                                        HomeRoute(
                                            userId = key.userId,
                                            userEmail = key.userEmail,
                                            houseId = houseId
                                        )
                                    )
                                }
                            }
                        )
                    },
                    isLoading = uiState.isLoading,
                    errorMessage = uiState.errorMessage.toString(),
                    onClearError = houseSetupViewModel::clearError
                )
            }

            entry<HomeRoute> { key ->
                val homeViewModel: HomeViewModel = viewModel()
                val uiState by homeViewModel.uiState.collectAsState()

                LaunchedEffect(key.houseId) {
                    homeViewModel.loadNecessities(key.houseId)
                    homeViewModel.loadHouseDetails(key.houseId)
                }

                HomeScreen(
                    uiState = uiState,
                    userEmail = key.userEmail,
                    onRefresh = { homeViewModel.loadNecessities(key.houseId, isRefresh = true) },
                    onLoadHouseCode = {
                        homeViewModel.loadHouseDetails(key.houseId, forceRefresh = true)
                    },
                    onCreateNecessity = { name, onCreated ->
                        homeViewModel.createNecessity(
                            name = name,
                            userId = key.userId,
                            houseId = key.houseId,
                            onCreated = onCreated
                        )
                    },
                    onMarkAsPurchased = { necessityId ->
                        homeViewModel.markAsPurchased(
                            necessityId = necessityId,
                            userId = key.userId,
                            houseId = key.houseId
                        )
                    },
                    onDeleteNecessity = homeViewModel::deleteNecessity,
                    onClearError = homeViewModel::clearError,
                    onLogoutClick = {
                        scope.launch {
                            sessionManager.clearSession()
                            backStack.clear()
                            backStack.add(WelcomeRoute)
                        }
                    }
                )
            }
        }
    )
}