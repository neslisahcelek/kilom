package app.kilo.ui

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.rememberCoroutineScope
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LifecycleEventEffect
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.blur
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.layout.boundsInRoot
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.foundation.layout.width
import androidx.compose.ui.text.font.FontWeight
import kotlinx.coroutines.launch
import app.kilo.platform.rememberPhotoPicker
import app.kilo.platform.rememberShareSheet
import app.kilo.ui.components.ActionBar
import app.kilo.ui.components.BackupSheet
import app.kilo.ui.components.CoachMarkOverlay
import app.kilo.ui.components.CycleScreen
import app.kilo.ui.components.EntrySheet
import app.kilo.ui.components.GlassCard
import app.kilo.ui.components.GoalSheet
import app.kilo.ui.components.InsightsStrip
import app.kilo.ui.components.WorkoutAnalyticsScreen
import app.kilo.ui.components.HealthOnboardingSheet
import app.kilo.ui.components.HeroCard
import app.kilo.ui.components.HistoryRow
import app.kilo.ui.components.IosDatePicker
import kotlinx.datetime.Instant
import kotlinx.datetime.toLocalDateTime
import app.kilo.ui.components.ShareCardSheet
import app.kilo.ui.components.TrendChart
import app.kilo.ui.theme.KiloTheme
import dev.chrisbanes.haze.HazeState
import dev.chrisbanes.haze.hazeSource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import kilo.composeapp.generated.resources.Res
import kilo.composeapp.generated.resources.app_name
import kilo.composeapp.generated.resources.cycle_date_picker_prompt
import kilo.composeapp.generated.resources.cycle_last_period_date
import kilo.composeapp.generated.resources.health_badge_connected
import kilo.composeapp.generated.resources.health_badge_not_connected
import kilo.composeapp.generated.resources.health_badge_title
import kilo.composeapp.generated.resources.health_section_title_android
import kilo.composeapp.generated.resources.history_empty
import kilo.composeapp.generated.resources.history_show_all
import kilo.composeapp.generated.resources.history_show_less
import kilo.composeapp.generated.resources.history_title
import kilo.composeapp.generated.resources.insights_cycle_retention_chip
import kilo.composeapp.generated.resources.insights_doms_chip
import kilo.composeapp.generated.resources.insights_goal_mini_label
import kilo.composeapp.generated.resources.reminder_notification_body
import kilo.composeapp.generated.resources.reminder_notification_title
import kilo.composeapp.generated.resources.settings_title
import kilo.composeapp.generated.resources.unit_kg
import kilo.composeapp.generated.resources.unit_lb
import kotlinx.datetime.TimeZone
import org.jetbrains.compose.resources.stringResource

import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import app.kilo.ui.components.CameraViewfinderScreen

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DashboardScreen(
    viewModel: DashboardViewModel,
    modifier: Modifier = Modifier,
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val hazeState = remember { HazeState() }
    val barHazeState = remember { HazeState() }
    val colors = KiloTheme.colors
    val typography = KiloTheme.type

    var isCameraOpen by remember { mutableStateOf(false) }
    var cameraTargetBounds by remember { mutableStateOf<Rect?>(null) }
    var insightsTargetBounds by remember { mutableStateOf<Rect?>(null) }
    var settingsTargetBounds by remember { mutableStateOf<Rect?>(null) }
    val listState = rememberLazyListState()
    val coroutineScope = rememberCoroutineScope()
    val photoPicker = rememberPhotoPicker(onImage = viewModel::onImage)
    val shareSheet = rememberShareSheet()

    LifecycleEventEffect(Lifecycle.Event.ON_RESUME) {
        viewModel.onAppForegrounded()
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(colors.backgroundBrush),
    ) {
        // Backdrop container sampled by the floating Liquid Glass bottom bar
        Box(
            modifier = Modifier
                .fillMaxSize()
                .hazeSource(barHazeState),
        ) {
            // Ambient background gradient blobs for liquid glass refraction
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .hazeSource(hazeState),
            ) {
                // Blob A (top right blue / violet accent)
                Box(
                    modifier = Modifier
                        .size(280.dp)
                        .offset(x = 180.dp, y = (-40).dp)
                        .clip(CircleShape)
                        .background(colors.blobA.copy(alpha = 0.45f))
                        .blur(70.dp),
                )

                // Blob B (bottom left warm accent)
                Box(
                    modifier = Modifier
                        .size(320.dp)
                        .offset(x = (-100).dp, y = 350.dp)
                        .clip(CircleShape)
                        .background(colors.blobB.copy(alpha = 0.35f))
                        .blur(80.dp),
                )
            }

            // Main content column
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .statusBarsPadding(),
            ) {
            // Header bar
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 24.dp, vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Text(
                    text = stringResource(Res.string.app_name),
                    style = typography.largeTitle,
                    color = colors.textPrimary,
                )

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    // Apple Health / Health Connect Header Pill (Guideline 2.5.1 Visibility)
                    if (state.isHealthSyncSupported) {
                        val isConnected = state.healthSyncEnabled
                        val title = if (state.healthProvider == app.kilo.platform.HealthProvider.APPLE_HEALTH) {
                            stringResource(Res.string.health_badge_title)
                        } else {
                            stringResource(Res.string.health_section_title_android)
                        }
                        val statusText = if (isConnected) {
                            stringResource(Res.string.health_badge_connected)
                        } else {
                            stringResource(Res.string.health_badge_not_connected)
                        }
                        val accessibilityLabel = "$title: $statusText"

                        Box(
                            modifier = Modifier
                                .defaultMinSize(minHeight = 38.dp)
                                .clip(RoundedCornerShape(19.dp))
                                .background(colors.glassTint)
                                .border(
                                    width = 1.dp,
                                    color = if (isConnected) colors.negative.copy(alpha = 0.35f) else colors.glassBorder,
                                    shape = RoundedCornerShape(19.dp),
                                )
                                .clickable(
                                    role = Role.Button,
                                    onClickLabel = accessibilityLabel,
                                    onClick = {
                                        if (!isConnected) viewModel.openHealthOnboarding() else viewModel.openBackup()
                                    },
                                )
                                .semantics { contentDescription = accessibilityLabel }
                                .padding(horizontal = 10.dp, vertical = 6.dp),
                            contentAlignment = Alignment.Center,
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.Center,
                            ) {
                                Text(text = "❤️", fontSize = 11.sp)
                                Spacer(Modifier.width(5.dp))
                                Text(
                                    text = title,
                                    style = typography.caption.copy(fontWeight = FontWeight.SemiBold, fontSize = 11.5.sp),
                                    color = colors.textPrimary,
                                )
                                Spacer(Modifier.width(6.dp))
                                Box(
                                    modifier = Modifier
                                        .size(6.dp)
                                        .clip(CircleShape)
                                        .background(if (isConnected) colors.negative else colors.textSecondary.copy(alpha = 0.45f))
                                )
                            }
                        }
                    }

                    // Settings & Data Button
                    val settingsDesc = stringResource(Res.string.settings_title)
                    Box(
                        modifier = Modifier
                            .size(38.dp)
                            .onGloballyPositioned { coords ->
                                settingsTargetBounds = coords.boundsInRoot()
                            }
                            .clip(CircleShape)
                            .background(colors.glassTint)
                            .border(1.dp, colors.glassBorder, CircleShape)
                            .clickable(
                                role = Role.Button,
                                onClickLabel = settingsDesc,
                                onClick = { viewModel.openBackup() },
                            )
                            .semantics { contentDescription = settingsDesc },
                        contentAlignment = Alignment.Center,
                    ) {
                        Text(
                            text = "⚙",
                            style = typography.title.copy(fontSize = 18.sp),
                            color = colors.textSecondary,
                        )
                    }
                }
            }

            // Calm, focused dashboard: Hero -> Trend -> Active Insights -> Recent History
            val doms = state.domsAssessment
            val contextChipText = when {
                doms != null && doms.hasTrauma && !state.isDomsAlertDismissed ->
                    stringResource(Res.string.insights_doms_chip)
                state.cycle.isEnabled && state.cycle.isWaterRetentionActive ->
                    stringResource(Res.string.insights_cycle_retention_chip)
                else -> null
            }
            val onContextChipClick: (() -> Unit)? = when {
                doms != null && doms.hasTrauma && !state.isDomsAlertDismissed ->
                    viewModel::openCorrelationSheet
                state.cycle.isEnabled && state.cycle.isWaterRetentionActive ->
                    viewModel::openCycleSheet
                else -> null
            }
            val goalMiniLabel = state.goal?.let { g ->
                val unitText = stringResource(
                    if (state.unit == app.kilo.domain.WeightUnit.KG) Res.string.unit_kg else Res.string.unit_lb
                )
                stringResource(
                    Res.string.insights_goal_mini_label,
                    app.kilo.domain.formatWeight(g.goalKg, state.unit),
                    unitText,
                )
            }
            val visibleHistory = if (state.showAllHistory || state.history.size <= 5) {
                state.history
            } else {
                state.history.take(5)
            }

            val navBarBottom = WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding()

            LazyColumn(
                state = listState,
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 20.dp),
                contentPadding = PaddingValues(bottom = 96.dp + navBarBottom),
                verticalArrangement = Arrangement.spacedBy(16.dp),
            ) {
                // Hero card with quick unit toggle, subtle goal bar & single-line context chip
                item(key = "hero_card") {
                    HeroCard(
                        hero = state.hero,
                        unit = state.unit,
                        hazeState = hazeState,
                        onUnitToggle = {
                            val next = if (state.unit == app.kilo.domain.WeightUnit.KG) {
                                app.kilo.domain.WeightUnit.LB
                            } else {
                                app.kilo.domain.WeightUnit.KG
                            }
                            viewModel.setUnit(next)
                        },
                        goalMiniLabel = goalMiniLabel,
                        goalProgress = state.goal?.fraction,
                        onGoalClick = viewModel::openGoalSheet,
                        contextChipText = contextChipText,
                        onContextChipClick = onContextChipClick,
                    )
                }

                // Trend Chart (core insight right below Hero when enough data exists)
                if (state.history.size >= 2) {
                    item(key = "trend_chart") {
                        TrendChart(
                            entries = state.history.map { it.entry },
                            unit = state.unit,
                            hazeState = hazeState,
                        )
                    }
                }

                // Compact horizontal Insights Strip (only active modules + Customize)
                item(key = "insights_strip") {
                    InsightsStrip(
                        unit = state.unit,
                        goal = state.goal,
                        streak = state.streak,
                        summary = state.summary,
                        cycle = state.cycle,
                        workoutCount = state.workouts.size,
                        hazeState = hazeState,
                        onGoalClick = viewModel::openGoalSheet,
                        onStreakClick = viewModel::openShareSheet,
                        onSummaryClick = {
                            val nextPeriod = if (state.summaryPeriod == app.kilo.domain.SummaryPeriod.WEEK) {
                                app.kilo.domain.SummaryPeriod.MONTH
                            } else {
                                app.kilo.domain.SummaryPeriod.WEEK
                            }
                            viewModel.setSummaryPeriod(nextPeriod)
                        },
                        onCycleClick = viewModel::openCycleSheet,
                        onWorkoutClick = viewModel::openCorrelationSheet,
                        onCustomizeClick = viewModel::openBackup,
                        modifier = Modifier.onGloballyPositioned { coords ->
                            insightsTargetBounds = coords.boundsInRoot()
                        },
                    )
                }

                // History Section Header
                item(key = "history_header") {
                    Spacer(Modifier.height(4.dp))
                    Text(
                        text = stringResource(Res.string.history_title),
                        style = typography.title,
                        color = colors.textPrimary,
                    )
                }

                // History items or empty notice
                if (state.history.isEmpty()) {
                    item(key = "history_empty") {
                        GlassCard(
                            hazeState = hazeState,
                            shape = RoundedCornerShape(18.dp),
                            modifier = Modifier.fillMaxWidth(),
                        ) {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 24.dp, horizontal = 16.dp),
                                contentAlignment = Alignment.Center,
                            ) {
                                Text(
                                    text = stringResource(Res.string.history_empty),
                                    style = typography.subhead,
                                    color = colors.textSecondary,
                                )
                            }
                        }
                    }
                } else {
                    items(
                        items = visibleHistory,
                        key = { it.entry.id },
                    ) { item ->
                        HistoryRow(
                            item = item,
                            unit = state.unit,
                            timeZone = TimeZone.currentSystemDefault(),
                            onDelete = viewModel::delete,
                            onClick = { viewModel.openEdit(item.entry) },
                            hazeState = hazeState,
                        )
                    }

                    if (state.history.size > 5) {
                        item(key = "history_toggle") {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(16.dp))
                                    .background(colors.glassTint)
                                    .border(0.5.dp, colors.glassBorder, RoundedCornerShape(16.dp))
                                    .clickable(role = Role.Button, onClick = viewModel::toggleShowAllHistory)
                                    .padding(vertical = 12.dp),
                                contentAlignment = Alignment.Center,
                            ) {
                                Text(
                                    text = if (state.showAllHistory) {
                                        stringResource(Res.string.history_show_less)
                                    } else {
                                        stringResource(Res.string.history_show_all, state.history.size)
                                    },
                                    style = typography.subhead.copy(fontWeight = FontWeight.Medium),
                                    color = colors.accent,
                                )
                            }
                        }
                    }
                }
            }
        }
        }

        // Floating Liquid Glass Action Bar (Camera · Gallery · Manual) — hovers directly over scrolling content
        Box(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
                .navigationBarsPadding()
                .padding(horizontal = 20.dp)
                .padding(bottom = 10.dp),
        ) {
            ActionBar(
                onCameraClick = {
                    if (app.kilo.platform.isCustomCameraSupported) {
                        isCameraOpen = true
                    } else {
                        photoPicker.takePhoto()
                    }
                },
                onGalleryClick = { photoPicker.pickFromGallery() },
                onManualClick = { viewModel.openManual() },
                hazeState = barHazeState,
                onCameraBoundsChanged = { cameraTargetBounds = it },
            )
        }

        // Modal Entry Sheet (appears on manual open or image pick)
        state.sheet?.let { sheet ->
            EntrySheet(
                sheet = sheet,
                unit = state.unit,
                onInputChange = viewModel::onInputChange,
                onDateSelected = viewModel::onDateSelected,
                onTagSelected = viewModel::onTagSelected,
                onSave = viewModel::save,
                onDismiss = viewModel::dismissSheet,
                hazeState = hazeState,
            )
        }

        // In-App Live Camera Viewfinder Overlay
        val liveUnitLabel = stringResource(
            if (state.unit == app.kilo.domain.WeightUnit.KG) {
                Res.string.unit_kg
            } else {
                Res.string.unit_lb
            }
        )
        AnimatedVisibility(
            visible = isCameraOpen,
            enter = fadeIn(),
            exit = fadeOut(),
        ) {
            CameraViewfinderScreen(
                onDismiss = { isCameraOpen = false },
                onImageCaptured = { bytes ->
                    isCameraOpen = false
                    viewModel.onImage(bytes)
                },
                onOpenGallery = {
                    isCameraOpen = false
                    photoPicker.pickFromGallery()
                },
                onAnalyzeLiveFrame = { bytes ->
                    viewModel.analyzeLiveFrame(bytes)
                },
                onFormatLiveWeight = { kg ->
                    "${app.kilo.domain.formatWeight(kg, state.unit)} $liveUnitLabel"
                },
                onLiveWeightLocked = { kg ->
                    isCameraOpen = false
                    viewModel.onLiveWeightLocked(kg)
                },
            )
        }

        val notifTitle = stringResource(Res.string.reminder_notification_title)
        val notifBody = stringResource(Res.string.reminder_notification_body)

        // Data Backup & Export/Import & Health Sync Sheet
        BackupSheet(
            isOpen = state.isBackupSheetOpen,
            notice = state.backupNotice,
            unit = state.unit,
            onUnitChange = viewModel::setUnit,
            isHealthSyncSupported = state.isHealthSyncSupported,
            healthProvider = state.healthProvider,
            healthSyncEnabled = state.healthSyncEnabled,
            isSyncingHealth = state.isSyncingHealth,
            isImportingHealth = state.isImportingHealth,
            healthSyncNotice = state.healthSyncNotice,
            onToggleHealthSync = viewModel::setHealthSyncEnabled,
            onSyncAllToHealth = viewModel::syncAllToHealth,
            onImportFromHealth = viewModel::importFromHealth,
            reminderSupported = state.isReminderSupported,
            reminderEnabled = state.reminderEnabled,
            reminderMinutes = state.reminderMinutes,
            onToggleReminder = { enabled -> viewModel.setReminderEnabled(enabled, notifTitle, notifBody) },
            cycleEnabled = state.cycle.isEnabled,
            isCycleCardVisible = state.isCycleCardVisible,
            userGender = state.userGender,
            onToggleCycle = { if (!it) viewModel.disableCycleTracking() },
            onToggleCycleCardVisible = viewModel::setCycleCardVisible,
            onSelectUserGender = viewModel::setUserGender,
            onOpenCycleSetup = viewModel::openCycleSetup,
            workoutCount = state.workouts.size,
            isSyncingWorkouts = state.isSyncingWorkouts,
            workoutImportNotice = state.workoutImportNotice,
            onImportHevyCsv = { viewModel.importHevyCsv(it) },
            onSyncWorkoutsFromHealth = viewModel::syncWorkoutsFromHealth,
            onClearWorkouts = viewModel::clearWorkouts,
            onOpenCorrelation = viewModel::openCorrelationFromBackup,
            onExportCsv = viewModel::exportCsv,
            onExportJson = viewModel::exportJson,
            onImport = { viewModel.importData(it) },
            onReplayCoachMarks = viewModel::replayCoachMarks,
            onDismiss = viewModel::dismissBackup,
            hazeState = hazeState,
        )

        // Goal Input / Edit Sheet
        GoalSheet(
            isOpen = state.isGoalSheetOpen,
            goalInput = state.goalInput,
            unit = state.unit,
            hasExistingGoal = state.goal != null,
            error = state.goalError,
            onInputChange = viewModel::onGoalInputChange,
            onSave = viewModel::saveGoal,
            onClear = viewModel::clearGoal,
            onDismiss = viewModel::dismissGoalSheet,
        )

        // Apple Health Onboarding Sheet
        HealthOnboardingSheet(
            isOpen = state.isHealthOnboardingOpen,
            onConnect = { importAlso -> viewModel.connectHealth(importAlso) },
            onDismiss = viewModel::dismissHealthOnboarding,
        )

        // Milestone & Achievement Share Card Sheet
        ShareCardSheet(
            isOpen = state.isShareSheetOpen,
            streak = state.streak,
            latestKg = state.hero?.latest?.entry?.kg,
            unit = state.unit,
            onShare = { text ->
                shareSheet.shareText(text)
                viewModel.dismissShareSheet()
            },
            onDismiss = viewModel::dismissShareSheet,
        )

        // Menstrual Cycle & Evidence-Based Nutrition Full Screen
        AnimatedVisibility(
            visible = state.isCycleSheetOpen,
            enter = slideInHorizontally(initialOffsetX = { it }) + fadeIn(),
            exit = slideOutHorizontally(targetOffsetX = { it }) + fadeOut(),
        ) {
            CycleScreen(
                state = state.cycle,
                workouts = state.workouts,
                hasWorkouts = state.workouts.isNotEmpty(),
                onImportHevyCsv = { viewModel.importHevyCsv(it) },
                isHealthSyncSupported = state.isHealthSyncSupported,
                isSyncingWorkouts = state.isSyncingWorkouts,
                onSyncFromHealth = viewModel::syncWorkoutsFromHealth,
                onOpenCorrelation = viewModel::openCorrelationSheet,
                onUpdateCycleLength = viewModel::setCycleLengthDays,
                onUpdateLastPeriodDate = viewModel::updateCycleLastPeriodDate,
                onDisableCycle = viewModel::disableCycleTracking,
                onDismiss = viewModel::dismissCycleSheet,
                hazeState = hazeState,
            )
        }

        // Universal Strength & Workout Analytics Full Screen (Male & Female Inclusive)
        val cycleStartEpochDays = state.cycle.lastPeriodDate?.toEpochDays()?.toLong()
        val currentWeightKg = state.hero?.latest?.entry?.kg ?: 0.0

        AnimatedVisibility(
            visible = state.isCorrelationSheetOpen,
            enter = slideInHorizontally(initialOffsetX = { it }) + fadeIn(),
            exit = slideOutHorizontally(targetOffsetX = { it }) + fadeOut(),
        ) {
            WorkoutAnalyticsScreen(
                workouts = state.workouts,
                currentWeightKg = currentWeightKg,
                userGender = state.userGender,
                onSelectGender = viewModel::setUserGender,
                cycleStartEpochDays = cycleStartEpochDays,
                cycleLength = state.cycle.cycleLength,
                onImportHevyCsv = { viewModel.importHevyCsv(it) },
                isHealthSyncSupported = state.isHealthSyncSupported,
                isSyncingWorkouts = state.isSyncingWorkouts,
                onSyncFromHealth = viewModel::syncWorkoutsFromHealth,
                workoutImportNotice = state.workoutImportNotice,
                onDismiss = viewModel::dismissCorrelationSheet,
                hazeState = hazeState,
            )
        }

        // Modal Date Picker for Initial Cycle Setup
        if (state.isCycleSetupOpen) {
            val nowMillis = remember {
                kotlin.time.Clock.System.now().toEpochMilliseconds()
            }
            IosDatePicker(
                selectedDateMillis = nowMillis,
                title = stringResource(Res.string.cycle_last_period_date),
                subtitle = stringResource(Res.string.cycle_date_picker_prompt),
                onDateSelected = { millis ->
                    val instant = Instant.fromEpochMilliseconds(millis)
                    val date = instant.toLocalDateTime(TimeZone.UTC).date
                    viewModel.enableCycleTracking(date)
                },
                onDismiss = viewModel::dismissCycleSetup,
                hazeState = hazeState,
            )
        }

        // One-time onboarding balloon highlights (shown only when no sheet/camera is open)
        val noOverlayOpen = state.sheet == null &&
            !isCameraOpen &&
            !state.isBackupSheetOpen &&
            !state.isGoalSheetOpen &&
            !state.isHealthOnboardingOpen &&
            !state.isShareSheetOpen &&
            !state.isCycleSheetOpen &&
            !state.isCorrelationSheetOpen &&
            !state.isCycleSetupOpen
        CoachMarkOverlay(
            visible = state.showCoachMarks && noOverlayOpen,
            cameraTargetBounds = cameraTargetBounds,
            insightsTargetBounds = insightsTargetBounds,
            settingsTargetBounds = settingsTargetBounds,
            onStepChanged = { step ->
                if (step == 1) {
                    val insightsIndex = if (state.history.size >= 2) 2 else 1
                    val isVisible = listState.layoutInfo.visibleItemsInfo.any { it.key == "insights_strip" }
                    if (!isVisible) {
                        coroutineScope.launch {
                            listState.animateScrollToItem(insightsIndex)
                        }
                    }
                }
            },
            onDismiss = viewModel::dismissCoachMarks,
        )
    }
}
