package app.peatus.ui.scene

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.PathParser

/** A shape given as SVG path data, parsed once. */
fun svg(data: String): Path = PathParser().parsePathString(data).toPath()

fun DrawScope.outline(path: Path, color: Color, width: Float = 1f) = drawPath(path, color, style = Stroke(width))
