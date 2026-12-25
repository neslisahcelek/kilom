package app.kilo

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import app.kilo.data.PrefsRepository
import app.kilo.data.SettingsPrefsRepository
import app.kilo.data.SettingsWeightRepository
import app.kilo.data.WeightRepository
import app.kilo.data.WorkoutRepository
import app.kilo.data.WorkoutRepositorySettings
import app.kilo.domain.WeightUnit
import app.kilo.platform.isImperialLocale
import app.kilo.platform.rememberHaptics
import app.kilo.platform.rememberReminderScheduler
import app.kilo.platform.rememberScaleOcr
import app.kilo.ui.DashboardFeedback
import app.kilo.ui.DashboardScreen
import app.kilo.ui.DashboardViewModel
import app.kilo.ui.theme.KiloTheme
import com.russhwolf.settings.Settings
import kilo.composeapp.generated.resources.Res
import kilo.composeapp.generated.resources.reminder_notification_body
import kilo.composeapp.generated.resources.reminder_notification_title
import kotlinx.coroutines.launch
import org.jetbrains.compose.resources.stringResource

/**
 * Lightweight manual dependency container for Kilo.
 */
class AppContainer(
    val settings: Settings = Settings(),
    val weights: WeightRepository = SettingsWeightRepository(settings),
    val prefs: PrefsRepository = SettingsPrefsRepository(
        settings = settings,
        defaultUnit = if (isImperialLocale()) WeightUnit.LB else WeightUnit.KG,
    ),
    val workoutRepository: WorkoutRepository = WorkoutRepositorySettings(settings),
)

@Composable
fun App(container: AppContainer = remember { AppContainer() }) {
    KiloTheme {
        val haptics = rememberHaptics()
        val scaleOcr = rememberScaleOcr()
        val healthSync = app.kilo.platform.rememberHealthSync()
        val reminderScheduler = rememberReminderScheduler()

        val viewModel = remember(container, haptics, scaleOcr, healthSync, reminderScheduler) {
            DashboardViewModel(
                weights = container.weights,
                prefs = container.prefs,
                workoutRepository = container.workoutRepository,
                readText = { bytes -> scaleOcr.readText(bytes) },
                feedback = object : DashboardFeedback {
                    override fun success() = haptics.success()
                    override fun scanComplete() = haptics.scanComplete()
                    override fun light() = haptics.light()
                },
                healthSync = healthSync,
                reminderScheduler = reminderScheduler,
            )
        }

        val notifTitle = stringResource(Res.string.reminder_notification_title)
        val notifBody = stringResource(Res.string.reminder_notification_body)
        LaunchedEffect(Unit) {
            viewModel.rescheduleReminderIfEnabled(notifTitle, notifBody)
        }

        val entryAlpha = remember { Animatable(0f) }
        val entryScale = remember { Animatable(0.985f) }
        LaunchedEffect(Unit) {
            launch {
                entryAlpha.animateTo(
                    targetValue = 1f,
                    animationSpec = tween(durationMillis = 240, easing = FastOutSlowInEasing),
                )
            }
            launch {
                entryScale.animateTo(
                    targetValue = 1f,
                    animationSpec = tween(durationMillis = 260, easing = FastOutSlowInEasing),
                )
            }
        }

        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(KiloTheme.colors.backgroundBrush),
        ) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .graphicsLayer {
                        alpha = entryAlpha.value
                        scaleX = entryScale.value
                        scaleY = entryScale.value
                    },
            ) {
                DashboardScreen(viewModel = viewModel)
            }
        }
    }
}
