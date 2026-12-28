package app.peatus.ui.theme

import android.content.Context
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.graphics.Color

/** Colour themes; their names are in [Texts]. */
enum class Look(
    val backdrop: Color,
    val card: Color,
    val accent: Color,
    val text: Color,
    val faded: Color,
    val rule: Color,
) {
    STATION(Color(0xFF101A30), Color(0xFF182446), Color(0xFFE2B95C), Color(0xFFFFFFFF), Color(0xFFAAB6D6), Color(0xFF33426E)),
    EMERALD(Color(0xFF0C2F28), Color(0xFF123F35), Color(0xFFD9B45B), Color(0xFFF5EDDA), Color(0xFFA9BFB2), Color(0xFF2A5A4C)),
    BORDEAUX(Color(0xFF4A0F1A), Color(0xFF5E1824), Color(0xFFD9B45B), Color(0xFFF3E9D2), Color(0xFFCBAAA2), Color(0xFF7E3440)),
    PAPER(Color(0xFFE8D9B5), Color(0xFFF6EFDC), Color(0xFF8E2430), Color(0xFF3A1F14), Color(0xFF7A6A4A), Color(0xFFCDB98C)),
}

/** The chosen theme, remembered between launches. */
object Looks {
    var current by mutableStateOf(Look.STATION)
        private set

    private fun prefs(context: Context) = context.getSharedPreferences("ui", Context.MODE_PRIVATE)

    fun load(context: Context) {
        val name = prefs(context).getString("look", null)
        current = Look.entries.firstOrNull { it.name == name } ?: Look.STATION
    }

    fun choose(context: Context, look: Look) {
        current = look
        prefs(context).edit().putString("look", look.name).apply()
    }
}
