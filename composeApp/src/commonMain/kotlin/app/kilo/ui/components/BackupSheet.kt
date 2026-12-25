package app.kilo.ui.components

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import app.kilo.domain.WeightUnit
import app.kilo.platform.rememberFileSaver
import app.kilo.ui.BackupNotice
import app.kilo.ui.HealthSyncNotice
import app.kilo.ui.theme.KiloTheme
import dev.chrisbanes.haze.HazeState
import io.github.vinceglb.filekit.PlatformFile
import io.github.vinceglb.filekit.dialogs.FileKitType
import io.github.vinceglb.filekit.dialogs.compose.rememberFilePickerLauncher
import io.github.vinceglb.filekit.readString
import kilo.composeapp.generated.resources.Res
import kilo.composeapp.generated.resources.backup_close
import kilo.composeapp.generated.resources.backup_export_csv
import kilo.composeapp.generated.resources.backup_export_json
import kilo.composeapp.generated.resources.backup_import
import kilo.composeapp.generated.resources.backup_import_empty
import kilo.composeapp.generated.resources.backup_import_success
import kilo.composeapp.generated.resources.backup_subtitle
import kilo.composeapp.generated.resources.cycle_settings_enable
import kilo.composeapp.generated.resources.cycle_settings_enable_subtitle
import kilo.composeapp.generated.resources.health_auto_sync_subtitle
import kilo.composeapp.generated.resources.health_auto_sync_title
import kilo.composeapp.generated.resources.health_section_title_android
import kilo.composeapp.generated.resources.health_section_title_ios
import kilo.composeapp.generated.resources.health_sync_all_loading
import kilo.composeapp.generated.resources.health_sync_denied
import kilo.composeapp.generated.resources.health_sync_success
import kilo.composeapp.generated.resources.hevy_benefit_cycle
import kilo.composeapp.generated.resources.hevy_benefit_doms
import kilo.composeapp.generated.resources.hevy_benefit_strength
import kilo.composeapp.generated.resources.hevy_clear_button
import kilo.composeapp.generated.resources.hevy_health_sync_up_to_date_format
import kilo.composeapp.generated.resources.hevy_import_button
import kilo.composeapp.generated.resources.hevy_import_empty_error
import kilo.composeapp.generated.resources.hevy_import_merged_notice_format
import kilo.composeapp.generated.resources.hevy_imported_count_format
import kilo.composeapp.generated.resources.hevy_open_analytics_cta
import kilo.composeapp.generated.resources.hevy_section_title
import kilo.composeapp.generated.resources.hevy_sync_from_health_button
import kilo.composeapp.generated.resources.hevy_sync_mode_auto_health
import kilo.composeapp.generated.resources.hevy_sync_mode_why_csv
import kilo.composeapp.generated.resources.hevy_syncing_from_health
import kilo.composeapp.generated.resources.reminder_enable_subtitle
import kilo.composeapp.generated.resources.reminder_enable_title
import kilo.composeapp.generated.resources.reminder_time_title
import kilo.composeapp.generated.resources.settings_back
import kilo.composeapp.generated.resources.settings_backup_row_subtitle
import kilo.composeapp.generated.resources.settings_group_data
import kilo.composeapp.generated.resources.settings_group_general
import kilo.composeapp.generated.resources.settings_group_modules
import kilo.composeapp.generated.resources.settings_how_it_works
import kilo.composeapp.generated.resources.settings_push_weights_to_health
import kilo.composeapp.generated.resources.settings_replay_tour_subtitle
import kilo.composeapp.generated.resources.settings_replay_tour_title
import kilo.composeapp.generated.resources.settings_section_data
import kilo.composeapp.generated.resources.settings_status_connected
import kilo.composeapp.generated.resources.settings_status_off
import kilo.composeapp.generated.resources.settings_sync_now
import kilo.composeapp.generated.resources.settings_sync_now_loading
import kilo.composeapp.generated.resources.settings_sync_summary_android
import kilo.composeapp.generated.resources.settings_sync_summary_ios
import kilo.composeapp.generated.resources.settings_title
import kilo.composeapp.generated.resources.settings_unit_short_subtitle
import kilo.composeapp.generated.resources.settings_unit_title
import kilo.composeapp.generated.resources.settings_workout_count_badge
import kilo.composeapp.generated.resources.unit_kg
import kilo.composeapp.generated.resources.unit_lb
import kotlinx.coroutines.launch
import org.jetbrains.compose.resources.stringResource

object PickerType {
    fun File(extensions: List<String>) = FileKitType.File(extensions = extensions)
}

private enum class SettingsPage {
    MAIN,
    HEALTH,
    WORKOUTS,
    DATA,
}

@Composable
fun BackupSheet(
    isOpen: Boolean,
    notice: BackupNotice?,
    unit: WeightUnit = WeightUnit.KG,
    onUnitChange: (WeightUnit) -> Unit = {},
    isHealthSyncSupported: Boolean = false,
    healthProvider: app.kilo.platform.HealthProvider = app.kilo.platform.HealthProvider.NONE,
    healthSyncEnabled: Boolean = false,
    isSyncingHealth: Boolean = false,
    isImportingHealth: Boolean = false,
    healthSyncNotice: HealthSyncNotice? = null,
    onToggleHealthSync: (Boolean) -> Unit = {},
    onSyncAllToHealth: () -> Unit = {},
    onImportFromHealth: () -> Unit = {},
    reminderSupported: Boolean = false,
    reminderEnabled: Boolean = false,
    reminderMinutes: Int = 480,
    onToggleReminder: (Boolean) -> Unit = {},
    cycleEnabled: Boolean = false,
    isCycleCardVisible: Boolean = true,
    userGender: app.kilo.data.UserGender = app.kilo.data.UserGender.UNSPECIFIED,
    onToggleCycle: (Boolean) -> Unit = {},
    onToggleCycleCardVisible: (Boolean) -> Unit = {},
    onSelectUserGender: (app.kilo.data.UserGender) -> Unit = {},
    onOpenCycleSetup: () -> Unit = {},
    workoutCount: Int = 0,
    isSyncingWorkouts: Boolean = false,
    workoutImportNotice: BackupNotice? = null,
    onImportHevyCsv: (String) -> Unit = {},
    onSyncWorkoutsFromHealth: () -> Unit = {},
    onClearWorkouts: () -> Unit = {},
    onOpenCorrelation: () -> Unit = {},
    onExportCsv: () -> String,
    onExportJson: () -> String,
    onImport: (String) -> Unit,
    onReplayCoachMarks: () -> Unit = {},
    onDismiss: () -> Unit,
    hazeState: HazeState? = null,
    modifier: Modifier = Modifier,
) {
    val colors = KiloTheme.colors
    val typography = KiloTheme.type
    val scope = rememberCoroutineScope()

    var currentPage by remember { mutableStateOf(SettingsPage.MAIN) }
    var showWorkoutInfo by remember { mutableStateOf(false) }

    LaunchedEffect(isOpen) {
        if (!isOpen) {
            currentPage = SettingsPage.MAIN
            showWorkoutInfo = false
        }
    }

    val fileSaver = rememberFileSaver()

    val filePicker = rememberFilePickerLauncher { platformFile: PlatformFile? ->
        if (platformFile != null) {
            scope.launch {
                try {
                    val text = platformFile.readString()
                    if (text.isNotBlank()) {
                        onImport(text)
                    }
                } catch (_: Exception) {}
            }
        }
    }

    val hevyPicker = rememberFilePickerLauncher(
        type = PickerType.File(extensions = listOf("csv")),
    ) { platformFile: PlatformFile? ->
        if (platformFile != null) {
            scope.launch {
                try {
                    val text = platformFile.readString()
                    if (text.isNotBlank()) {
                        onImportHevyCsv(text)
                    }
                } catch (_: Exception) {}
            }
        }
    }

    val healthTitle = if (healthProvider == app.kilo.platform.HealthProvider.APPLE_HEALTH) {
        stringResource(Res.string.health_section_title_ios)
    } else {
        stringResource(Res.string.health_section_title_android)
    }

    val healthSummary = if (healthProvider == app.kilo.platform.HealthProvider.APPLE_HEALTH) {
        stringResource(Res.string.settings_sync_summary_ios)
    } else {
        stringResource(Res.string.settings_sync_summary_android)
    }

    AnimatedVisibility(
        visible = isOpen,
        enter = fadeIn(),
        exit = fadeOut(),
    ) {
        Box(
            modifier = modifier
                .fillMaxSize()
                .background(colors.scrim)
                .clickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = null,
                    onClick = onDismiss,
                ),
            contentAlignment = Alignment.BottomCenter,
        ) {
            AnimatedVisibility(
                visible = isOpen,
                enter = slideInVertically(initialOffsetY = { it }),
                exit = slideOutVertically(targetOffsetY = { it }),
            ) {
                GlassCard(
                    modifier = Modifier
                        .fillMaxWidth()
                        .statusBarsPadding()
                        .padding(top = 36.dp)
                        .clickable(
                            interactionSource = remember { MutableInteractionSource() },
                            indication = null,
                            onClick = {},
                        ),
                    shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp),
                    hazeState = hazeState,
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .verticalScroll(rememberScrollState())
                            .navigationBarsPadding()
                            .padding(horizontal = 20.dp)
                            .padding(top = 14.dp, bottom = 32.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                    ) {
                        // Drag pill
                        Box(
                            modifier = Modifier
                                .size(width = 36.dp, height = 4.dp)
                                .clip(RoundedCornerShape(2.dp))
                                .background(colors.glassBorder),
                        )

                        Spacer(Modifier.height(14.dp))

                        // Header (root title OR back button + subpage title)
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween,
                        ) {
                            if (currentPage == SettingsPage.MAIN) {
                                Text(
                                    text = stringResource(Res.string.settings_title),
                                    style = typography.title,
                                    color = colors.textPrimary,
                                )
                            } else {
                                Row(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(10.dp))
                                        .clickable(role = Role.Button) { currentPage = SettingsPage.MAIN }
                                        .padding(end = 8.dp, top = 4.dp, bottom = 4.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                ) {
                                    Text(
                                        text = "‹",
                                        style = typography.title.copy(fontSize = 24.sp),
                                        color = colors.accent,
                                    )
                                    Spacer(Modifier.width(4.dp))
                                    Text(
                                        text = stringResource(Res.string.settings_back),
                                        style = typography.body.copy(fontWeight = FontWeight.Medium),
                                        color = colors.accent,
                                    )
                                }
                            }

                            Text(
                                text = stringResource(Res.string.backup_close),
                                style = typography.subhead.copy(fontWeight = FontWeight.SemiBold),
                                color = colors.textSecondary,
                                modifier = Modifier
                                    .clip(RoundedCornerShape(10.dp))
                                    .clickable(role = Role.Button, onClick = onDismiss)
                                    .padding(horizontal = 8.dp, vertical = 4.dp),
                            )
                        }

                        Spacer(Modifier.height(16.dp))

                        AnimatedContent(
                            targetState = currentPage,
                            transitionSpec = {
                                if (targetState != SettingsPage.MAIN) {
                                    (slideInHorizontally { it / 3 } + fadeIn()) togetherWith
                                        (slideOutHorizontally { -it / 3 } + fadeOut())
                                } else {
                                    (slideInHorizontally { -it / 3 } + fadeIn()) togetherWith
                                        (slideOutHorizontally { it / 3 } + fadeOut())
                                }
                            },
                            label = "settings_page_anim",
                        ) { page ->
                            when (page) {
                                SettingsPage.MAIN -> Column(
                                    modifier = Modifier.fillMaxWidth(),
                                    verticalArrangement = Arrangement.spacedBy(18.dp),
                                ) {
                                    // Group 1: General (Units + Reminder)
                                    SettingsGroup(title = stringResource(Res.string.settings_group_general)) {
                                        Row(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .padding(horizontal = 16.dp, vertical = 12.dp),
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                        ) {
                                            Row(
                                                verticalAlignment = Alignment.CenterVertically,
                                                modifier = Modifier.weight(1f).padding(end = 10.dp),
                                            ) {
                                                SettingsIconBadge("⚖")
                                                Spacer(Modifier.width(12.dp))
                                                Column {
                                                    Text(
                                                        text = stringResource(Res.string.settings_unit_title),
                                                        style = typography.body.copy(fontWeight = FontWeight.Medium),
                                                        color = colors.textPrimary,
                                                    )
                                                    Text(
                                                        text = stringResource(Res.string.settings_unit_short_subtitle),
                                                        style = typography.caption,
                                                        color = colors.textSecondary,
                                                    )
                                                }
                                            }
                                            Row(
                                                modifier = Modifier
                                                    .clip(RoundedCornerShape(11.dp))
                                                    .background(colors.glassBorder.copy(alpha = 0.3f))
                                                    .padding(2.dp),
                                                horizontalArrangement = Arrangement.spacedBy(2.dp),
                                            ) {
                                                listOf(
                                                    WeightUnit.KG to Res.string.unit_kg,
                                                    WeightUnit.LB to Res.string.unit_lb,
                                                ).forEach { (targetUnit, labelRes) ->
                                                    val selected = unit == targetUnit
                                                    Box(
                                                        modifier = Modifier
                                                            .clip(RoundedCornerShape(9.dp))
                                                            .background(if (selected) colors.accent else Color.Transparent)
                                                            .clickable(role = Role.RadioButton) { onUnitChange(targetUnit) }
                                                            .padding(horizontal = 12.dp, vertical = 5.dp),
                                                        contentAlignment = Alignment.Center,
                                                    ) {
                                                        Text(
                                                            text = stringResource(labelRes),
                                                            style = typography.caption.copy(fontWeight = FontWeight.Bold),
                                                            color = if (selected) colors.onAccent else colors.textSecondary,
                                                        )
                                                    }
                                                }
                                            }
                                        }

                                        if (reminderSupported) {
                                            SettingsDivider()
                                            val hour = reminderMinutes / 60
                                            val min = reminderMinutes % 60
                                            val timeStr = "${hour.toString().padStart(2, '0')}:${min.toString().padStart(2, '0')}"
                                            SettingsToggleRow(
                                                icon = "🔔",
                                                title = stringResource(Res.string.reminder_enable_title),
                                                subtitle = if (reminderEnabled) {
                                                    "${stringResource(Res.string.reminder_time_title)}: $timeStr"
                                                } else {
                                                    stringResource(Res.string.reminder_enable_subtitle)
                                                },
                                                checked = reminderEnabled,
                                                onCheckedChange = onToggleReminder,
                                            )
                                        }

                                        SettingsDivider()

                                        SettingsNavRow(
                                            icon = "✨",
                                            title = stringResource(Res.string.settings_replay_tour_title),
                                            subtitle = stringResource(Res.string.settings_replay_tour_subtitle),
                                            onClick = onReplayCoachMarks,
                                        )
                                    }

                                    // Group 2: Optional Modules (Cycle + Workouts)
                                    SettingsGroup(title = stringResource(Res.string.settings_group_modules)) {
                                        SettingsToggleRow(
                                            icon = "🌸",
                                            title = stringResource(Res.string.cycle_settings_enable),
                                            subtitle = stringResource(Res.string.cycle_settings_enable_subtitle),
                                            checked = cycleEnabled,
                                            onCheckedChange = { checked ->
                                                if (checked) {
                                                    onToggleCycleCardVisible(true)
                                                    onOpenCycleSetup()
                                                } else {
                                                    onToggleCycle(false)
                                                }
                                            },
                                        )

                                        SettingsDivider()

                                        SettingsNavRow(
                                            icon = "💪",
                                            title = stringResource(Res.string.hevy_section_title),
                                            badge = if (workoutCount > 0) {
                                                stringResource(Res.string.settings_workout_count_badge, workoutCount)
                                            } else {
                                                stringResource(Res.string.settings_status_off)
                                            },
                                            badgeAccent = workoutCount > 0,
                                            onClick = { currentPage = SettingsPage.WORKOUTS },
                                        )
                                    }

                                    // Group 3: Data & Sync (Health + Backup)
                                    SettingsGroup(title = stringResource(Res.string.settings_group_data)) {
                                        if (isHealthSyncSupported) {
                                            SettingsNavRow(
                                                icon = "❤️",
                                                title = healthTitle,
                                                badge = if (healthSyncEnabled) {
                                                    stringResource(Res.string.settings_status_connected)
                                                } else {
                                                    stringResource(Res.string.settings_status_off)
                                                },
                                                badgeAccent = healthSyncEnabled,
                                                onClick = { currentPage = SettingsPage.HEALTH },
                                            )
                                            SettingsDivider()
                                        }

                                        SettingsNavRow(
                                            icon = "🗂",
                                            title = stringResource(Res.string.settings_section_data),
                                            subtitle = stringResource(Res.string.settings_backup_row_subtitle),
                                            onClick = { currentPage = SettingsPage.DATA },
                                        )
                                    }

                                    // Subtle privacy footer
                                    Text(
                                        text = stringResource(Res.string.backup_subtitle),
                                        style = typography.caption,
                                        color = colors.textSecondary,
                                        textAlign = TextAlign.Center,
                                        modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 2.dp),
                                    )
                                }

                                SettingsPage.HEALTH -> Column(
                                    modifier = Modifier.fillMaxWidth(),
                                    verticalArrangement = Arrangement.spacedBy(14.dp),
                                ) {
                                    Text(
                                        text = healthTitle,
                                        style = typography.title,
                                        color = colors.textPrimary,
                                    )
                                    Text(
                                        text = healthSummary,
                                        style = typography.subhead,
                                        color = colors.textSecondary,
                                    )

                                    if (healthSyncNotice != null) {
                                        val isSuccess = healthSyncNotice.isSuccess
                                        SettingsNoticeBanner(
                                            text = if (isSuccess) {
                                                stringResource(Res.string.health_sync_success, healthSyncNotice.count)
                                            } else {
                                                stringResource(Res.string.health_sync_denied)
                                            },
                                            isSuccess = isSuccess,
                                        )
                                    }

                                    SettingsGroup {
                                        SettingsToggleRow(
                                            icon = "🔄",
                                            title = stringResource(Res.string.health_auto_sync_title),
                                            subtitle = stringResource(Res.string.health_auto_sync_subtitle),
                                            checked = healthSyncEnabled,
                                            onCheckedChange = onToggleHealthSync,
                                        )
                                    }

                                    SettingsGroup {
                                        SettingsActionRow(
                                            icon = "📥",
                                            title = if (isImportingHealth) {
                                                stringResource(Res.string.settings_sync_now_loading)
                                            } else {
                                                stringResource(Res.string.settings_sync_now)
                                            },
                                            isAccent = true,
                                            onClick = onImportFromHealth,
                                        )
                                        SettingsDivider()
                                        SettingsActionRow(
                                            icon = "♥",
                                            title = if (isSyncingHealth) {
                                                stringResource(Res.string.health_sync_all_loading)
                                            } else {
                                                stringResource(Res.string.settings_push_weights_to_health)
                                            },
                                            onClick = onSyncAllToHealth,
                                        )
                                    }
                                }

                                SettingsPage.WORKOUTS -> Column(
                                    modifier = Modifier.fillMaxWidth(),
                                    verticalArrangement = Arrangement.spacedBy(14.dp),
                                ) {
                                    Text(
                                        text = stringResource(Res.string.hevy_section_title),
                                        style = typography.title,
                                        color = colors.textPrimary,
                                    )

                                    if (workoutImportNotice != null) {
                                        val wText = if (workoutImportNotice.isSuccess) {
                                            if (workoutImportNotice.addedCount > 0 || workoutImportNotice.upgradedCount > 0) {
                                                stringResource(
                                                    Res.string.hevy_import_merged_notice_format,
                                                    workoutImportNotice.addedCount,
                                                    workoutImportNotice.upgradedCount,
                                                    workoutImportNotice.count,
                                                )
                                            } else {
                                                stringResource(Res.string.hevy_health_sync_up_to_date_format, workoutImportNotice.count)
                                            }
                                        } else {
                                            stringResource(Res.string.hevy_import_empty_error)
                                        }
                                        SettingsNoticeBanner(text = wText, isSuccess = workoutImportNotice.isSuccess)
                                    }

                                    if (workoutCount > 0) {
                                        SettingsGroup {
                                            SettingsActionRow(
                                                icon = "📊",
                                                title = stringResource(Res.string.hevy_open_analytics_cta),
                                                subtitle = stringResource(Res.string.hevy_imported_count_format, workoutCount),
                                                isAccent = true,
                                                onClick = onOpenCorrelation,
                                            )
                                        }
                                    }

                                    SettingsGroup {
                                        SettingsActionRow(
                                            icon = "🏋️",
                                            title = stringResource(Res.string.hevy_import_button),
                                            isAccent = workoutCount == 0,
                                            onClick = { hevyPicker.launch() },
                                        )
                                        if (isHealthSyncSupported) {
                                            SettingsDivider()
                                            SettingsActionRow(
                                                icon = "🔄",
                                                title = if (isSyncingWorkouts) {
                                                    stringResource(Res.string.hevy_syncing_from_health)
                                                } else {
                                                    stringResource(Res.string.hevy_sync_from_health_button)
                                                },
                                                onClick = {
                                                    if (!isSyncingWorkouts) onSyncWorkoutsFromHealth()
                                                },
                                            )
                                        }
                                    }

                                    // Collapsible "How does it work?" row
                                    SettingsGroup {
                                        Row(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .clickable(role = Role.Button) { showWorkoutInfo = !showWorkoutInfo }
                                                .padding(horizontal = 16.dp, vertical = 14.dp),
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            verticalAlignment = Alignment.CenterVertically,
                                        ) {
                                            Text(
                                                text = stringResource(Res.string.settings_how_it_works),
                                                style = typography.subhead.copy(fontWeight = FontWeight.Medium),
                                                color = colors.accent,
                                            )
                                            Text(
                                                text = if (showWorkoutInfo) "▴" else "▾",
                                                style = typography.subhead,
                                                color = colors.accent,
                                            )
                                        }

                                        AnimatedVisibility(visible = showWorkoutInfo) {
                                            Column(
                                                modifier = Modifier
                                                    .fillMaxWidth()
                                                    .padding(horizontal = 16.dp)
                                                    .padding(bottom = 14.dp),
                                                verticalArrangement = Arrangement.spacedBy(8.dp),
                                            ) {
                                                Text(
                                                    text = stringResource(Res.string.hevy_benefit_doms),
                                                    style = typography.caption.copy(lineHeight = 16.sp),
                                                    color = colors.textSecondary,
                                                )
                                                Text(
                                                    text = stringResource(Res.string.hevy_benefit_cycle),
                                                    style = typography.caption.copy(lineHeight = 16.sp),
                                                    color = colors.textSecondary,
                                                )
                                                Text(
                                                    text = stringResource(Res.string.hevy_benefit_strength),
                                                    style = typography.caption.copy(lineHeight = 16.sp),
                                                    color = colors.textSecondary,
                                                )
                                                Spacer(Modifier.height(2.dp))
                                                Text(
                                                    text = stringResource(Res.string.hevy_sync_mode_auto_health),
                                                    style = typography.caption.copy(lineHeight = 16.sp),
                                                    color = colors.textSecondary,
                                                )
                                                Text(
                                                    text = stringResource(Res.string.hevy_sync_mode_why_csv),
                                                    style = typography.caption.copy(lineHeight = 16.sp),
                                                    color = colors.textSecondary,
                                                )
                                            }
                                        }
                                    }

                                    if (workoutCount > 0) {
                                        SettingsGroup {
                                            SettingsActionRow(
                                                icon = "🗑",
                                                title = stringResource(Res.string.hevy_clear_button),
                                                isDestructive = true,
                                                onClick = onClearWorkouts,
                                            )
                                        }
                                    }
                                }

                                SettingsPage.DATA -> Column(
                                    modifier = Modifier.fillMaxWidth(),
                                    verticalArrangement = Arrangement.spacedBy(14.dp),
                                ) {
                                    Text(
                                        text = stringResource(Res.string.settings_section_data),
                                        style = typography.title,
                                        color = colors.textPrimary,
                                    )
                                    Text(
                                        text = stringResource(Res.string.backup_subtitle),
                                        style = typography.subhead,
                                        color = colors.textSecondary,
                                    )

                                    if (notice != null) {
                                        SettingsNoticeBanner(
                                            text = if (notice.isSuccess) {
                                                stringResource(Res.string.backup_import_success, notice.count)
                                            } else {
                                                stringResource(Res.string.backup_import_empty)
                                            },
                                            isSuccess = notice.isSuccess,
                                        )
                                    }

                                    SettingsGroup {
                                        SettingsActionRow(
                                            icon = "CSV",
                                            title = stringResource(Res.string.backup_export_csv),
                                            onClick = {
                                                fileSaver.saveFile(
                                                    suggestedName = "kilom_backup",
                                                    extension = "csv",
                                                    data = onExportCsv(),
                                                )
                                            },
                                        )
                                        SettingsDivider()
                                        SettingsActionRow(
                                            icon = "JSON",
                                            title = stringResource(Res.string.backup_export_json),
                                            onClick = {
                                                fileSaver.saveFile(
                                                    suggestedName = "kilom_backup",
                                                    extension = "json",
                                                    data = onExportJson(),
                                                )
                                            },
                                        )
                                        SettingsDivider()
                                        SettingsActionRow(
                                            icon = "↑",
                                            title = stringResource(Res.string.backup_import),
                                            isAccent = true,
                                            onClick = { filePicker.launch() },
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun SettingsGroup(
    title: String? = null,
    content: @Composable ColumnScope.() -> Unit,
) {
    val colors = KiloTheme.colors
    val typography = KiloTheme.type

    Column(modifier = Modifier.fillMaxWidth()) {
        if (title != null) {
            Text(
                text = title.uppercase(),
                style = typography.caption.copy(fontWeight = FontWeight.SemiBold, letterSpacing = 0.6.sp),
                color = colors.textSecondary,
                modifier = Modifier.padding(start = 12.dp, bottom = 6.dp),
            )
        }
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(18.dp))
                .background(colors.glassTint)
                .border(0.5.dp, colors.glassBorder, RoundedCornerShape(18.dp)),
            content = content,
        )
    }
}

@Composable
private fun SettingsDivider() {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .padding(start = 58.dp)
            .height(0.5.dp)
            .background(KiloTheme.colors.glassBorder.copy(alpha = 0.7f)),
    )
}

@Composable
private fun SettingsIconBadge(
    label: String,
    isAccent: Boolean = false,
    isDestructive: Boolean = false,
) {
    val colors = KiloTheme.colors
    val typography = KiloTheme.type
    val bg = when {
        isDestructive -> colors.danger.copy(alpha = 0.14f)
        isAccent -> colors.accent.copy(alpha = 0.16f)
        else -> colors.glassBorder.copy(alpha = 0.35f)
    }
    val tint = when {
        isDestructive -> colors.danger
        isAccent -> colors.accent
        else -> colors.textPrimary
    }
    Box(
        modifier = Modifier
            .size(30.dp)
            .clip(CircleShape)
            .background(bg),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = label,
            style = typography.caption.copy(fontWeight = FontWeight.Bold, fontSize = if (label.length > 2) 9.sp else 13.sp),
            color = tint,
        )
    }
}

@Composable
private fun SettingsNavRow(
    icon: String,
    title: String,
    onClick: () -> Unit,
    subtitle: String? = null,
    badge: String? = null,
    badgeAccent: Boolean = false,
) {
    val colors = KiloTheme.colors
    val typography = KiloTheme.type

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(role = Role.Button, onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 13.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.weight(1f).padding(end = 8.dp),
        ) {
            SettingsIconBadge(icon)
            Spacer(Modifier.width(12.dp))
            Column {
                Text(
                    text = title,
                    style = typography.body.copy(fontWeight = FontWeight.Medium),
                    color = colors.textPrimary,
                )
                if (subtitle != null) {
                    Text(
                        text = subtitle,
                        style = typography.caption,
                        color = colors.textSecondary,
                    )
                }
            }
        }
        Row(verticalAlignment = Alignment.CenterVertically) {
            if (badge != null) {
                Text(
                    text = badge,
                    style = typography.caption.copy(fontWeight = FontWeight.SemiBold),
                    color = if (badgeAccent) colors.accent else colors.textSecondary,
                )
                Spacer(Modifier.width(6.dp))
            }
            Text(
                text = "›",
                style = typography.title.copy(fontWeight = FontWeight.Light),
                color = colors.textSecondary,
            )
        }
    }
}

@Composable
private fun SettingsToggleRow(
    icon: String,
    title: String,
    subtitle: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
) {
    val colors = KiloTheme.colors
    val typography = KiloTheme.type

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.weight(1f).padding(end = 12.dp),
        ) {
            SettingsIconBadge(icon)
            Spacer(Modifier.width(12.dp))
            Column {
                Text(
                    text = title,
                    style = typography.body.copy(fontWeight = FontWeight.Medium),
                    color = colors.textPrimary,
                )
                Text(
                    text = subtitle,
                    style = typography.caption,
                    color = colors.textSecondary,
                )
            }
        }
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            colors = SwitchDefaults.colors(
                checkedThumbColor = colors.onAccent,
                checkedTrackColor = colors.accent,
                uncheckedThumbColor = colors.textSecondary,
                uncheckedTrackColor = colors.glassTint,
            ),
        )
    }
}

@Composable
private fun SettingsActionRow(
    icon: String,
    title: String,
    onClick: () -> Unit,
    subtitle: String? = null,
    isAccent: Boolean = false,
    isDestructive: Boolean = false,
) {
    val colors = KiloTheme.colors
    val typography = KiloTheme.type
    val titleColor = when {
        isDestructive -> colors.danger
        isAccent -> colors.accent
        else -> colors.textPrimary
    }

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(role = Role.Button, onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 13.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.weight(1f).padding(end = 8.dp),
        ) {
            SettingsIconBadge(label = icon, isAccent = isAccent, isDestructive = isDestructive)
            Spacer(Modifier.width(12.dp))
            Column {
                Text(
                    text = title,
                    style = typography.body.copy(fontWeight = FontWeight.Medium),
                    color = titleColor,
                )
                if (subtitle != null) {
                    Text(
                        text = subtitle,
                        style = typography.caption,
                        color = colors.textSecondary,
                    )
                }
            }
        }
        Text(
            text = "›",
            style = typography.title.copy(fontWeight = FontWeight.Light),
            color = if (isDestructive) colors.danger.copy(alpha = 0.6f) else colors.textSecondary,
        )
    }
}

@Composable
private fun SettingsNoticeBanner(
    text: String,
    isSuccess: Boolean,
) {
    val colors = KiloTheme.colors
    val typography = KiloTheme.type
    val bg = if (isSuccess) colors.negative.copy(alpha = 0.14f) else colors.positive.copy(alpha = 0.14f)
    val border = if (isSuccess) colors.negative else colors.positive

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .background(bg)
            .border(0.5.dp, border.copy(alpha = 0.4f), RoundedCornerShape(12.dp))
            .padding(horizontal = 14.dp, vertical = 10.dp),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = text,
            style = typography.caption.copy(fontWeight = FontWeight.SemiBold, lineHeight = 16.sp),
            color = border,
            textAlign = TextAlign.Center,
        )
    }
}
