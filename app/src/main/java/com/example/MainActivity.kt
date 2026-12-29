package com.example

import android.Manifest
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.core.LocalAppLang
import com.example.core.NotificationHelper
import com.example.data.AppLang
import com.example.data.UserRole
import com.example.ui.SabziViewModel
import com.example.ui.screens.AdminDashboardScreen
import com.example.ui.screens.AuthScreen
import com.example.ui.screens.CustomerDashboardScreen
import com.example.ui.screens.FarmerDashboardScreen
import com.example.ui.screens.LanguageSelectionScreen
import com.example.ui.theme.SabziSetuTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        NotificationHelper.ensureChannel(this)
        setContent {
            SabziSetuApp()
        }
    }
}

@Composable
private fun SabziSetuApp(
    viewModel: SabziViewModel = viewModel(),
) {
    val ready by viewModel.ready.collectAsStateWithLifecycle()
    val session by viewModel.session.collectAsStateWithLifecycle()
    val currentUser by viewModel.currentUser.collectAsStateWithLifecycle()
    val authError by viewModel.authError.collectAsStateWithLifecycle()
    val availableVeg by viewModel.availableVegetables.collectAsStateWithLifecycle()
    val cartDetails by viewModel.cartDetails.collectAsStateWithLifecycle()
    val customerOrders by viewModel.customerOrders.collectAsStateWithLifecycle()
    val farmerOrders by viewModel.farmerOrders.collectAsStateWithLifecycle()
    val farmerVegetables by viewModel.farmerVegetables.collectAsStateWithLifecycle()
    val farmerRatings by viewModel.farmerRatings.collectAsStateWithLifecycle()
    val allOrders by viewModel.allOrders.collectAsStateWithLifecycle()
    val marketPrices by viewModel.marketPrices.collectAsStateWithLifecycle()
    val farmers by viewModel.farmers.collectAsStateWithLifecycle()
    val customers by viewModel.customers.collectAsStateWithLifecycle()
    val allRatings by viewModel.allRatings.collectAsStateWithLifecycle()
    val addresses by viewModel.addresses.collectAsStateWithLifecycle()
    val notifications by viewModel.notifications.collectAsStateWithLifecycle()
    val settings by viewModel.settings.collectAsStateWithLifecycle()

    val snackbarHostState = remember { SnackbarHostState() }
    LaunchedEffect(Unit) {
        viewModel.toast.collect { msg ->
            snackbarHostState.showSnackbar(msg)
        }
    }

    val notifPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { _ -> }

    LaunchedEffect(currentUser?.id) {
        if (currentUser != null && Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            notifPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
        }
    }

    val lang = session.lang

    SabziSetuTheme(isHindi = lang == AppLang.HI) {
        CompositionLocalProvider(LocalAppLang provides lang) {
            Box(modifier = Modifier.fillMaxSize()) {
                Surface(modifier = Modifier.fillMaxSize()) {
                    when {
                        !ready -> {
                            Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                                CircularProgressIndicator()
                            }
                        }
                        !session.languageChosen -> {
                            LanguageSelectionScreen(
                                onSelectLanguage = { viewModel.selectLanguage(it) }
                            )
                        }
                        currentUser == null -> {
                            AuthScreen(
                                lang = lang,
                                authError = authError,
                                onClearError = { viewModel.clearAuthError() },
                                onChangeLanguage = { viewModel.selectLanguage(it) },
                                onLogin = { m, p -> viewModel.login(m, p) },
                                onRegister = { name, m, p, role, v, addr, photo, lat, lng ->
                                    viewModel.register(name, m, p, role, v, addr, photo, lat, lng)
                                },
                                onSavePhoto = { ctx, uri, prefix -> viewModel.savePickedImage(ctx, uri, prefix) },
                            )
                        }
                        else -> {
                            val user = currentUser!!
                            // Strict role-based dashboard access control
                            when (user.role) {
                                UserRole.CUSTOMER -> CustomerDashboardScreen(
                                    user = user,
                                    lang = lang,
                                    vegetables = availableVeg,
                                    cartDetails = cartDetails,
                                    orders = customerOrders,
                                    addresses = addresses,
                                    notifications = notifications,
                                    settings = settings,
                                    viewModel = viewModel,
                                )
                                UserRole.FARMER -> FarmerDashboardScreen(
                                    user = user,
                                    lang = lang,
                                    marketPrices = marketPrices,
                                    myVegetables = farmerVegetables,
                                    orders = farmerOrders,
                                    ratings = farmerRatings,
                                    notifications = notifications,
                                    viewModel = viewModel,
                                )
                                UserRole.ADMIN -> AdminDashboardScreen(
                                    user = user,
                                    lang = lang,
                                    orders = allOrders,
                                    marketPrices = marketPrices,
                                    farmers = farmers,
                                    customers = customers,
                                    ratings = allRatings,
                                    notifications = notifications,
                                    settings = settings,
                                    viewModel = viewModel,
                                )
                            }
                        }
                    }
                }

                SnackbarHost(
                    hostState = snackbarHostState,
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .navigationBarsPadding()
                        .padding(bottom = 84.dp, start = 16.dp, end = 16.dp),
                )
            }
        }
    }
}
