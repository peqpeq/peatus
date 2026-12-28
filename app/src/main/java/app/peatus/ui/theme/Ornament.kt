package app.peatus.ui.theme

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.dp

/** A vignette: two rules with curls and a diamond in the middle. */
@Composable
fun Ornament(color: Color, modifier: Modifier = Modifier) {
    Canvas(modifier.fillMaxWidth().height(12.dp)) {
        val u = 1.dp.toPx()
        val cx = size.width / 2
        val cy = size.height / 2
        val half = minOf(size.width / 2, 90 * u)
        for (side in listOf(-1f, 1f)) {
            val path = Path().apply {
                moveTo(cx + side * half, cy)
                lineTo(cx + side * 18 * u, cy)
                cubicTo(cx + side * 10 * u, cy, cx + side * 10 * u, cy - 5 * u, cx + side * 6 * u, cy - 4 * u)
                cubicTo(cx + side * 3 * u, cy - 2 * u, cx + side * 8 * u, cy + 2 * u, cx + side * 11 * u, cy - u)
            }
            drawPath(path, color, style = Stroke(u))
        }
        val diamond = Path().apply {
            moveTo(cx, cy - 4 * u)
            lineTo(cx + 4 * u, cy)
            lineTo(cx, cy + 4 * u)
            lineTo(cx - 4 * u, cy)
            close()
        }
        drawPath(diamond, color)
    }
}

