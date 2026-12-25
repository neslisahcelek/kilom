package app.kilo.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import app.kilo.domain.CycleState
import app.kilo.domain.GoalProgress
import app.kilo.domain.PeriodSummary
import app.kilo.domain.StreakInfo
import app.kilo.domain.WeightUnit
import app.kilo.domain.formatWeight
import app.kilo.domain.label
import app.kilo.ui.theme.KiloTheme
import dev.chrisbanes.haze.HazeState
import kilo.composeapp.generated.resources.Res
import kilo.composeapp.generated.resources.insights_cycle_day
import kilo.composeapp.generated.resources.insights_cycle_title
import kilo.composeapp.generated.resources.insights_goal_remaining
import kilo.composeapp.generated.resources.insights_goal_title
import kilo.composeapp.generated.resources.insights_manage
import kilo.composeapp.generated.resources.insights_streak_days
import kilo.composeapp.generated.resources.insights_streak_title
import kilo.composeapp.generated.resources.insights_summary_week
import kilo.composeapp.generated.resources.insights_title
import kilo.composeapp.generated.resources.insights_workout_sessions
import kilo.composeapp.generated.resources.insights_workout_title
import org.jetbrains.compose.resources.stringResource
import kotlin.math.abs

/**
 * Compact horizontal insights strip for progressive disclosure.
 * Only renders pills for active modules (or modules with data), plus a
 * lightweight customize button that opens Settings & Data.
 */
@Composable
fun InsightsStrip(
    unit: WeightUnit,
    goal: GoalProgress?,
    streak: StreakInfo?,
    summary: PeriodSummary?,
    cycle: CycleState,
    workoutCount: Int,
    hazeState: HazeState?,
    onGoalClick: () -> Unit,
    onStreakClick: () -> Unit,
    onSummaryClick: () -> Unit,
    onCycleClick: () -> Unit,
    onWorkoutClick: () -> Unit,
    onCustomizeClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = KiloTheme.colors
    val typography = KiloTheme.type

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 4.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = stringResource(Res.string.insights_title),
                style = typography.subhead.copy(fontWeight = FontWeight.SemiBold),
                color = colors.textSecondary,
            )
            Text(
                text = stringResource(Res.string.insights_manage),
                style = typography.caption.copy(fontWeight = FontWeight.Medium),
                color = colors.accent,
                modifier = Modifier
                    .clip(RoundedCornerShape(8.dp))
                    .clickable(role = Role.Button, onClick = onCustomizeClick)
                    .padding(horizontal = 6.dp, vertical = 2.dp),
            )
        }

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            // Goal pill (shown only when a goal is set)
            if (goal != null) {
                val remKg = abs(goal.remainingKg)
                InsightMiniCard(
                    emoji = "🎯",
                    label = stringResource(Res.string.insights_goal_title),
                    value = stringResource(
                        Res.string.insights_goal_remaining,
                        formatWeight(remKg, unit),
                        unit.label,
                    ),
                    hazeState = hazeState,
                    onClick = onGoalClick,
                )
            }

            // Streak pill (shown when streak > 0)
            if (streak != null && streak.currentStreak > 0) {
                InsightMiniCard(
                    emoji = "🔥",
                    label = stringResource(Res.string.insights_streak_title),
                    value = stringResource(Res.string.insights_streak_days, streak.currentStreak),
                    hazeState = hazeState,
                    onClick = onStreakClick,
                )
            }

            // 7-day average pill (shown when summary has data)
            if (summary != null) {
                InsightMiniCard(
                    emoji = "📊",
                    label = stringResource(Res.string.insights_summary_week),
                    value = "${formatWeight(summary.averageKg, unit)} ${unit.label}",
                    hazeState = hazeState,
                    onClick = onSummaryClick,
                )
            }

            // Cycle pill (shown only when enabled)
            val cycleDay = cycle.currentDayInfo?.cycleDay
            if (cycle.isEnabled && cycleDay != null) {
                InsightMiniCard(
                    emoji = "🌸",
                    label = stringResource(Res.string.insights_cycle_title),
                    value = stringResource(Res.string.insights_cycle_day, cycleDay),
                    hazeState = hazeState,
                    onClick = onCycleClick,
                )
            }

            // Strength / Workout pill (shown only when workout data exists)
            if (workoutCount > 0) {
                InsightMiniCard(
                    emoji = "💪",
                    label = stringResource(Res.string.insights_workout_title),
                    value = stringResource(Res.string.insights_workout_sessions, workoutCount),
                    hazeState = hazeState,
                    onClick = onWorkoutClick,
                )
            }

            // Always offer a compact "+ Customize" chip if few pills are visible
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(18.dp))
                    .background(colors.glassTint)
                    .border(0.5.dp, colors.glassBorder, RoundedCornerShape(18.dp))
                    .clickable(role = Role.Button, onClick = onCustomizeClick)
                    .padding(horizontal = 14.dp, vertical = 12.dp),
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    text = "+ ${stringResource(Res.string.insights_manage)}",
                    style = typography.caption.copy(fontWeight = FontWeight.Medium),
                    color = colors.textSecondary,
                )
            }
        }
    }
}

@Composable
private fun InsightMiniCard(
    emoji: String,
    label: String,
    value: String,
    hazeState: HazeState?,
    onClick: () -> Unit,
) {
    val colors = KiloTheme.colors
    val typography = KiloTheme.type

    GlassCard(
        hazeState = hazeState,
        shape = RoundedCornerShape(18.dp),
        modifier = Modifier
            .clip(RoundedCornerShape(18.dp))
            .clickable(role = Role.Button, onClick = onClick),
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(text = emoji, fontSize = 15.sp)
            Spacer(Modifier.width(8.dp))
            Column {
                Text(
                    text = label,
                    style = typography.caption,
                    color = colors.textSecondary,
                )
                Spacer(Modifier.height(1.dp))
                Text(
                    text = value,
                    style = typography.subhead.copy(fontWeight = FontWeight.SemiBold),
                    color = colors.textPrimary,
                )
            }
        }
    }
}
