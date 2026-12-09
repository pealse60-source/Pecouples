package com.pecouples.app.ui

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.pecouples.app.ui.main.MainScreen
import com.pecouples.app.ui.main.MainViewModel
import com.pecouples.app.ui.overrides.OverridesScreen
import com.pecouples.app.ui.overrides.OverridesViewModel
import com.pecouples.app.ui.settings.SettingsScreen
import com.pecouples.app.ui.settings.SettingsViewModel

private object Routes {
    const val Main = "main"
    const val Settings = "settings"
    const val Overrides = "overrides"
}

@Composable
fun PecouplesNavHost() {
    val navController = rememberNavController()

    NavHost(
        navController = navController,
        startDestination = Routes.Main
    ) {
        composable(Routes.Main) {
            val viewModel: MainViewModel = viewModel(factory = MainViewModel.Factory)
            val uiState by viewModel.uiState.collectAsStateWithLifecycle()
            MainScreen(
                state = uiState,
                onOpenOverrides = {
                    navController.navigate(Routes.Overrides) {
                        launchSingleTop = true
                    }
                },
                onOpenSettings = {
                    navController.navigate(Routes.Settings) {
                        launchSingleTop = true
                    }
                }
            )
        }

        composable(Routes.Overrides) {
            val viewModel: OverridesViewModel = viewModel(factory = OverridesViewModel.Factory)
            val uiState by viewModel.uiState.collectAsStateWithLifecycle()
            OverridesScreen(
                state = uiState,
                onBack = { navController.popBackStack() },
                onDateChange = viewModel::setDate,
                onSaveOverride = viewModel::saveOverride,
                onCancelLesson = viewModel::cancelLesson,
                onResetLesson = viewModel::resetLesson
            )
        }

        composable(Routes.Settings) {
            val viewModel: SettingsViewModel = viewModel(factory = SettingsViewModel.Factory)
            val uiState by viewModel.uiState.collectAsStateWithLifecycle()
            SettingsScreen(
                state = uiState,
                onBack = { navController.popBackStack() },
                onSemesterStartChange = viewModel::setSemesterStart,
                onSubgroupChange = viewModel::setSubgroup,
                onHighlightColorChange = viewModel::setHighlightColor,
                onWalkingTimeChange = viewModel::setWalkingTimeMinutes,
                onAddBus = viewModel::addBus,
                onDeleteBus = viewModel::deleteBus,
                onLoadDefaultSchedule = viewModel::loadDefaultSchedule
            )
        }
    }
}
