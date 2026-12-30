package com.adamdrabo.eggtimer

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@Composable
fun EggTimerScreen(
    timer: EggTimer,
    onSelect: (Doneness) -> Unit,
    onToggle: () -> Unit,
    onReset: () -> Unit
) {
    KeepScreenOn(enabled = timer.status == TimerStatus.RUNNING)

    Surface(modifier = Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) {
        BoxWithConstraints(
            modifier = Modifier
                .safeDrawingPadding()
                .padding(horizontal = 24.dp, vertical = 16.dp)
        ) {
            val dialSize = minOf(maxWidth, maxHeight, 340.dp)
            if (maxWidth > maxHeight) {
                Row(
                    modifier = Modifier.fillMaxSize(),
                    horizontalArrangement = Arrangement.spacedBy(32.dp, Alignment.CenterHorizontally),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    EggDial(timer = timer, onToggle = onToggle, modifier = Modifier.size(dialSize))
                    Column(
                        modifier = Modifier.width(300.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        TimeDisplay(timer = timer)
                        Spacer(modifier = Modifier.height(16.dp))
                        Controls(timer = timer, onSelect = onSelect, onReset = onReset)
                    }
                }
            } else {
                Column(
                    modifier = Modifier.fillMaxSize(),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.SpaceBetween
                ) {
                    TimeDisplay(timer = timer)
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxWidth()
                            .padding(vertical = 16.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        BoxWithConstraints(contentAlignment = Alignment.Center) {
                            EggDial(
                                timer = timer,
                                onToggle = onToggle,
                                modifier = Modifier.size(minOf(maxWidth, maxHeight, 340.dp))
                            )
                        }
                    }
                    Controls(timer = timer, onSelect = onSelect, onReset = onReset)
                }
            }
        }
    }
}

@Composable
private fun TimeDisplay(timer: EggTimer) {
    val status = when (timer.status) {
        TimerStatus.READY -> R.string.status_ready
        TimerStatus.RUNNING -> R.string.status_running
        TimerStatus.PAUSED -> R.string.status_paused
        TimerStatus.DONE -> R.string.status_done
    }
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(
            text = formatTime(timer.remainingMillis),
            color = MaterialTheme.colorScheme.primary,
            style = TextStyle(
                fontSize = 76.sp,
                lineHeight = 84.sp,
                fontWeight = FontWeight.Bold,
                fontFeatureSettings = "tnum"
            )
        )
        Text(
            text = stringResource(status),
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            style = MaterialTheme.typography.bodyLarge,
            textAlign = TextAlign.Center
        )
    }
}

@Composable
private fun Controls(timer: EggTimer, onSelect: (Doneness) -> Unit, onReset: () -> Unit) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .selectableGroup(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Doneness.entries.forEach { doneness ->
                DonenessCard(
                    doneness = doneness,
                    selected = timer.doneness == doneness,
                    enabled = timer.status != TimerStatus.RUNNING,
                    onClick = { onSelect(doneness) },
                    modifier = Modifier.weight(1f)
                )
            }
        }
        Spacer(modifier = Modifier.height(8.dp))
        TextButton(onClick = onReset, enabled = timer.status != TimerStatus.READY) {
            Icon(
                painter = painterResource(R.drawable.ic_reset),
                contentDescription = null,
                modifier = Modifier.size(20.dp)
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text(text = stringResource(R.string.reset))
        }
    }
}

@Composable
private fun DonenessCard(
    doneness: Doneness,
    selected: Boolean,
    enabled: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = MaterialTheme.colorScheme
    Surface(
        selected = selected,
        onClick = onClick,
        modifier = modifier,
        enabled = enabled,
        shape = RoundedCornerShape(12.dp),
        color = colors.surface,
        contentColor = if (enabled || selected) colors.onSurface else colors.onSurfaceVariant,
        border = if (selected) BorderStroke(2.dp, colors.primary) else null
    ) {
        Column(modifier = Modifier.padding(horizontal = 12.dp, vertical = 14.dp)) {
            Text(
                text = stringResource(doneness.label),
                fontWeight = FontWeight.Bold,
                style = MaterialTheme.typography.titleMedium,
                maxLines = 1
            )
            Text(
                text = stringResource(R.string.minutes, doneness.minutes),
                color = colors.onSurfaceVariant,
                style = MaterialTheme.typography.bodyMedium,
                maxLines = 1
            )
        }
    }
}

private val Doneness.label: Int
    get() = when (this) {
        Doneness.SOFT -> R.string.soft
        Doneness.MEDIUM -> R.string.medium
        Doneness.HARD -> R.string.hard
    }

@Composable
private fun KeepScreenOn(enabled: Boolean) {
    val view = LocalView.current
    DisposableEffect(view, enabled) {
        view.keepScreenOn = enabled
        onDispose { view.keepScreenOn = false }
    }
}

@Preview(showBackground = true)
@Composable
private fun RunningPreview() {
    EggTimerTheme(darkTheme = false) {
        EggTimerScreen(
            timer = EggTimer(Doneness.MEDIUM, TimerStatus.RUNNING, remainingMillis = 252_000L),
            onSelect = {},
            onToggle = {},
            onReset = {}
        )
    }
}

@Preview(showBackground = true)
@Composable
private fun DarkPreview() {
    EggTimerTheme(darkTheme = true) {
        EggTimerScreen(timer = EggTimer(), onSelect = {}, onToggle = {}, onReset = {})
    }
}
