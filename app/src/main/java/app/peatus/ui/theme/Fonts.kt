package app.peatus.ui.theme

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.TextUnit
import app.peatus.R

/** Newspaper face for the Russian small text. */
private val newspaper = FontFamily(
    Font(R.font.old_standard, FontWeight.Normal),
    Font(R.font.old_standard_bold, FontWeight.Bold),
)

/** Old Russian display face for the Russian headings and stop names. */
private val russianHead = FontFamily(Font(R.font.ruslan, FontWeight.Normal))

/** Blackletter, as in old Estonian newspapers; used for all Estonian text. */
private val blackletter = FontFamily(Font(R.font.fraktur, FontWeight.Normal))

/** Blackletter looks smaller than the other faces at the same size. */
private const val BLACKLETTER_SCALE = 1.1f
private const val HEAD_LINE_HEIGHT = 1.5f

fun press(size: TextUnit, color: Color, bold: Boolean = false, lang: Lang = Langs.current): TextStyle {
    val old = lang == Lang.ET
    return TextStyle(
        fontFamily = if (old) blackletter else newspaper,
        fontSize = if (old) size * BLACKLETTER_SCALE else size,
        color = color,
        fontWeight = if (bold) FontWeight.Bold else FontWeight.Normal,
    )
}

fun head(size: TextUnit, color: Color): TextStyle {
    val old = Langs.current == Lang.ET
    return TextStyle(
        fontFamily = if (old) blackletter else russianHead,
        fontSize = if (old) size * BLACKLETTER_SCALE else size,
        // These faces rise high above the line, and the default line height cuts them off.
        lineHeight = size * HEAD_LINE_HEIGHT,
        color = color,
    )
}
