package com.eteria.gateway

import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.core.content.ContextCompat
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.eteria.gateway.data.PresetRepository
import com.eteria.gateway.ui.InfoScreen
import com.eteria.gateway.ui.PlayerScreen
import com.eteria.gateway.ui.PresetDetailScreen
import com.eteria.gateway.ui.PresetListScreen
import com.eteria.gateway.ui.SafetyDisclaimerDialog
import com.eteria.gateway.ui.theme.EteriaTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            EteriaTheme {
                Surface(modifier = Modifier.fillMaxSize()) {
                    EteriaApp()
                }
            }
        }
    }
}

private const val PREFS = "eteria_prefs"
private const val KEY_DISCLAIMER_ACCEPTED = "disclaimer_accepted"

@Composable
fun EteriaApp() {
    val context = LocalContext.current
    val prefs = remember { context.getSharedPreferences(PREFS, Context.MODE_PRIVATE) }
    var disclaimerAccepted by remember {
        mutableStateOf(prefs.getBoolean(KEY_DISCLAIMER_ACCEPTED, false))
    }

    val notificationPermissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { /* el resultado no bloquea el uso; el audio funciona igualmente */ }

    // Pedir permiso de notificaciones (Android 13+) tras aceptar los avisos.
    LaunchedEffect(disclaimerAccepted) {
        if (disclaimerAccepted && Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            val granted = ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.POST_NOTIFICATIONS
            ) == PackageManager.PERMISSION_GRANTED
            if (!granted) {
                notificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
            }
        }
    }

    if (!disclaimerAccepted) {
        SafetyDisclaimerDialog(onAccept = {
            prefs.edit().putBoolean(KEY_DISCLAIMER_ACCEPTED, true).apply()
            disclaimerAccepted = true
        })
    }

    val navController = rememberNavController()

    NavHost(navController = navController, startDestination = "list") {
        composable("list") {
            PresetListScreen(
                onPresetClick = { preset -> navController.navigate("detail/${preset.id}") },
                onInfoClick = { navController.navigate("info") }
            )
        }
        composable(
            route = "detail/{presetId}",
            arguments = listOf(navArgument("presetId") { type = NavType.StringType })
        ) { backStackEntry ->
            val id = backStackEntry.arguments?.getString("presetId")
            val preset = id?.let { PresetRepository.byId(it) }
            if (preset == null) {
                navController.popBackStack()
            } else {
                PresetDetailScreen(
                    preset = preset,
                    onBack = { navController.popBackStack() },
                    onPlay = { navController.navigate("player/${preset.id}") }
                )
            }
        }
        composable(
            route = "player/{presetId}",
            arguments = listOf(navArgument("presetId") { type = NavType.StringType })
        ) { backStackEntry ->
            val id = backStackEntry.arguments?.getString("presetId")
            val preset = id?.let { PresetRepository.byId(it) }
            val vm: PlayerViewModel = viewModel()
            if (preset == null) {
                navController.popBackStack()
            } else {
                PlayerScreen(
                    preset = preset,
                    viewModel = vm,
                    onBack = { navController.popBackStack() }
                )
            }
        }
        composable("info") {
            InfoScreen(onBack = { navController.popBackStack() })
        }
    }
}
