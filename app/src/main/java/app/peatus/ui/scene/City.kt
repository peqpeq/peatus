package app.peatus.ui.scene

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.translate

/** Height of the picture in its own units; the buildings repeat every [CITY_TILE] units across. */
const val SCENE_HEIGHT = 70f
private const val CITY_TILE = 182f

private class Sky(
    val sky: Color, val sun: Color, val far: Color, val wall: Color, val window: Color, val road: Color,
)

private val skies = mapOf(
    DayTime.MORNING to Sky(Color(0xFFF6CDB8), Color(0xFFFFF1C4), Color(0xFFB99AA8), Color(0xFFECD9BD), Color(0xFF6A5A6A), Color(0xFF98918C)),
    DayTime.DAY to Sky(Color(0xFFBCD8E4), Color(0xFFFFE9A0), Color(0xFF8FA9B8), Color(0xFFE6D3AE), Color(0xFF3D4A55), Color(0xFF8D8A86)),
    DayTime.EVENING to Sky(Color(0xFF1D2B52), Color(0xFFF4EFD0), Color(0xFF3A4A78), Color(0xFF4A4560), Color(0xFFFFD36B), Color(0xFF2B2B36)),
)

private val towers = svg(
    "M0 58V38l12-11 12 11v5h14V30h3l4-20 4 20h3v18h14V38l13-11 13 11v10h16V24h2l3-21 3 21h2v24h18V36" +
        "l14-10 14 10v8h20v14z",
)
private val houses = svg("M0 58V46l16-10 16 10h24l14-12 14 12h30l16-11 16 11h14l11-8 11 8v12z")
private val windows = svg(
    "M9 47h4v5H9zM20 47h4v5h-4zM64 46h4v5h-4zM75 46h4v5h-4zM120 46h4v5h-4zM131 46h4v5h-4z",
)

/** Old Tallinn across [width] units, lit according to the time of day. */
fun DrawScope.city(time: DayTime, width: Float) {
    val c = skies.getValue(time)
    drawRect(c.sky, size = Size(width, SCENE_HEIGHT))
    val disc = Offset(width - 22f, if (time == DayTime.MORNING) 24f else 14f)
    drawCircle(c.sun, 8f, disc)
    if (time == DayTime.EVENING) {
        drawCircle(c.sky, 7f, disc + Offset(4f, -3f))
        for (i in 0 until (width / 40f).toInt()) {
            drawCircle(Color.White, 0.8f, Offset(18f + i * 40f, 6f + (i * 7) % 11))
        }
    }
    var x = 0f
    while (x < width) {
        translate(left = x) {
            drawPath(towers, c.far)
            drawPath(houses, c.wall)
            drawPath(windows, c.window)
        }
        x += CITY_TILE
    }
    drawRect(c.road, Offset(0f, 58f), Size(width, SCENE_HEIGHT - 58f))
    drawLine(Color(0xFFDFE6F5), Offset(0f, 58.5f), Offset(width, 58.5f), strokeWidth = 2f)
}
