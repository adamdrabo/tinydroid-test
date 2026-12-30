package com.adamdrabo.eggtimer

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.GenericShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.BiasAlignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

private const val DIAL_MINUTES = 12
private const val TICKS_PER_MINUTE = 5

private val EggWhite = Color(0xFFFFFDF7)
private val RawYolk = Color(0xFFFF7A00)
private val YolkIcon = Color(0xFF3A2400)

private val EggShape = GenericShape { size, _ ->
    val w = size.width
    val h = size.height
    moveTo(w * 0.5f, 0f)
    cubicTo(w * 0.80f, 0f, w, h * 0.34f, w, h * 0.60f)
    cubicTo(w, h * 0.84f, w * 0.78f, h, w * 0.5f, h)
    cubicTo(w * 0.22f, h, 0f, h * 0.84f, 0f, h * 0.60f)
    cubicTo(0f, h * 0.34f, w * 0.20f, 0f, w * 0.5f, 0f)
    close()
}

private val Doneness.yolk: Color
    get() = when (this) {
        Doneness.SOFT -> Color(0xFFFF9A1F)
        Doneness.MEDIUM -> Color(0xFFFFB733)
        Doneness.HARD -> Color(0xFFF8D568)
    }

@Composable
fun EggDial(timer: EggTimer, onToggle: () -> Unit, modifier: Modifier = Modifier) {
    val running = timer.status == TimerStatus.RUNNING
    Box(modifier = modifier, contentAlignment = Alignment.Center) {
        DialTicks(remainingMinutes = timer.remainingMillis / 60_000f)
        Box(
            modifier = Modifier
                .fillMaxHeight(0.62f)
                .aspectRatio(0.78f)
                .shadow(elevation = 12.dp, shape = EggShape)
                .background(EggWhite, EggShape)
        ) {
            Box(
                modifier = Modifier
                    .align(BiasAlignment(horizontalBias = 0f, verticalBias = 0.36f))
                    .fillMaxWidth(0.58f)
                    .aspectRatio(1f)
                    .clip(CircleShape)
                    .background(lerp(RawYolk, timer.doneness.yolk, timer.progress))
                    .clickable(role = Role.Button, onClick = onToggle),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    painter = painterResource(if (running) R.drawable.ic_pause else R.drawable.ic_play),
                    contentDescription = stringResource(if (running) R.string.pause else R.string.start),
                    modifier = Modifier.fillMaxSize(0.42f),
                    tint = YolkIcon
                )
            }
        }
    }
}

@Composable
private fun DialTicks(remainingMinutes: Float) {
    val active = MaterialTheme.colorScheme.primary
    val inactive = MaterialTheme.colorScheme.outline
    val inactiveLabel = MaterialTheme.colorScheme.onSurfaceVariant
    val textMeasurer = rememberTextMeasurer()
    Canvas(modifier = Modifier.fillMaxSize()) {
        val labelRadius = size.minDimension / 2 - 12.dp.toPx()
        val tickRadius = labelRadius - 16.dp.toPx()
        repeat(DIAL_MINUTES * TICKS_PER_MINUTE) { index ->
            val minute = index.toFloat() / TICKS_PER_MINUTE
            val isMajor = index % TICKS_PER_MINUTE == 0
            val isActive = remainingMinutes > 0f && minute <= remainingMinutes
            val angle = 2 * PI * minute / DIAL_MINUTES - PI / 2
            val direction = Offset(cos(angle).toFloat(), sin(angle).toFloat())
            val tickLength = if (isMajor) 12.dp.toPx() else 6.dp.toPx()
            drawLine(
                color = if (isActive) active else inactive,
                start = center + direction * tickRadius,
                end = center + direction * (tickRadius - tickLength),
                strokeWidth = if (isMajor) 2.5.dp.toPx() else 1.5.dp.toPx(),
                cap = StrokeCap.Round
            )
            if (isMajor) {
                val label = textMeasurer.measure(
                    text = minute.toInt().toString(),
                    style = TextStyle(
                        color = if (isActive) active else inactiveLabel,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Medium
                    )
                )
                drawText(
                    textLayoutResult = label,
                    topLeft = center + direction * labelRadius -
                        Offset(label.size.width / 2f, label.size.height / 2f)
                )
            }
        }
    }
}
