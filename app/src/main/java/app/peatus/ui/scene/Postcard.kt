package app.peatus.ui.scene

import androidx.compose.animation.core.FastOutLinearInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.LinearOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.StartOffset
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.drawscope.clipRect
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.unit.dp

private const val DRIVE_MS = 9000
private const val ARRIVED = 0.35f
private const val LEAVING = 0.75f
private const val BUS_TOP = 20f

/** The little moving picture: the omnibus pulls up in front of the city, waits and leaves. */
@Composable
fun Postcard(time: DayTime, delayMs: Int, fromRight: Boolean, modifier: Modifier = Modifier) {
    val progress by rememberInfiniteTransition(label = "drive").animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            tween(DRIVE_MS, easing = LinearEasing),
            RepeatMode.Restart,
            StartOffset(delayMs),
        ),
        label = "progress",
    )
    Canvas(modifier.fillMaxWidth().height(96.dp)) {
        val unit = size.height / SCENE_HEIGHT
        val width = size.width / unit
        clipRect {
            scale(unit, pivot = Offset.Zero) {
                city(time, width)
                val stop = (width - BUS_LENGTH) / 2
                val shift = busShift(progress, stop, width)
                // Mirrored, the same drive brings the omnibus in from the right.
                scale(if (fromRight) -1f else 1f, 1f, pivot = Offset(width / 2, 0f)) {
                    translate(left = stop + shift, top = BUS_TOP) {
                        val turn = Math.toDegrees((shift / WHEEL_RADIUS).toDouble()).toFloat()
                        omnibus(turn, lit = time == DayTime.EVENING)
                    }
                }
            }
        }
    }
}

/** How far the omnibus is from its stopping place, in scene units. */
private fun busShift(progress: Float, stop: Float, width: Float): Float {
    // The headlight beam reaches past the bus, so it starts a little further out.
    val entry = stop + BUS_LENGTH + 30f
    val exit = width - stop
    return when {
        progress < ARRIVED -> -entry * (1 - LinearOutSlowInEasing.transform(progress / ARRIVED))
        progress < LEAVING -> 0f
        else -> exit * FastOutLinearInEasing.transform((progress - LEAVING) / (1 - LEAVING))
    }
}
