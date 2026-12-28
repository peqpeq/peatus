package app.peatus.ui.scene

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.rotate

const val BUS_LENGTH = 112f
const val WHEEL_RADIUS = 7.5f
private const val AXLE_HEIGHT = 39f

// Tallinn city bus colours.
private val outlineInk = Color(0xFF0B1418)
private val white = Color(0xFFF4F5F2)
private val teal = Color(0xFF14B3A2)
private val black = Color(0xFF1C2730)

private val body = svg("M2 39V9Q3 3 10 3H100Q108 4 110 14L112 33Q112 39 106 39Z")
private val skirt = svg("M2 24H111L112 33Q112 39 106 39H2Z")
private val glass = svg(
    "M6 8h16v13H6zM25 8h16v13H25zM59 8h16v13H59zM78 8h13v13H78zM95 8h11l3 17H95z",
)
private val door = svg("M44 8h12v29H44z")
private val doorGlass = svg("M47 10h2v25h-2zM51 10h2v25h-2z")
private val arches = svg("M14 39a11 11 0 0 1 22 0zM77 39a11 11 0 0 1 22 0z")
private val band = svg("M2 6H105Q109 8 110 14L111 24H2Z")
private val beam = svg("M111 30L140 25V41Z")

private val green = Brush.verticalGradient(
    listOf(Color(0xFF2CCBBA), teal, Color(0xFF0C8478)), startY = 24f, endY = 39f,
)
private val lamplight = Brush.linearGradient(
    listOf(Color(0xFFFFF3C4), Color(0xFFE3A94A)), Offset(0f, 8f), Offset(20f, 24f),
)
private val daylight = Brush.linearGradient(
    listOf(Color(0xFFDDEEF2), Color(0xFF86AFC0)), Offset(0f, 8f), Offset(20f, 24f),
)

/** The Tallinn city bus, facing right. [turn] is the wheel angle in degrees. */
fun DrawScope.omnibus(turn: Float, lit: Boolean) {
    val panes = if (lit) lamplight else daylight
    drawPath(body, white)
    drawPath(band, black)
    outline(body, outlineInk)
    drawPath(skirt, green)
    drawLine(white, Offset(2f, 24f), Offset(111f, 24f), strokeWidth = 1.5f)
    drawPath(glass, panes)
    outline(glass, black)
    drawPath(door, black)
    drawPath(doorGlass, panes)
    drawCircle(Color(0xFFFFF3B0), 2.4f, Offset(108f, 32f))
    if (lit) drawPath(beam, Color(0x38FFF3B0))
    drawPath(arches, outlineInk)
    wheel(25f, turn)
    wheel(88f, turn)
}

private fun DrawScope.wheel(x: Float, turn: Float) {
    val centre = Offset(x, AXLE_HEIGHT)
    drawCircle(Color(0xFF111111), WHEEL_RADIUS, centre)
    drawCircle(Color(0xFFCFD5DA), 4.6f, centre)
    rotate(turn, centre) {
        for (i in 0 until 4) {
            rotate(i * 45f, centre) {
                drawLine(Color(0xFF7C8790), centre + Offset(-4.5f, 0f), centre + Offset(4.5f, 0f), 0.7f)
            }
        }
    }
    drawCircle(teal, 1.3f, centre)
}
