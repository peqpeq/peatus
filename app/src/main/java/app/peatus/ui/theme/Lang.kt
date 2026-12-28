package app.peatus.ui.theme

import android.content.Context
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue

enum class Lang(val texts: Texts) { RU(russian), ET(estonian) }

/** The chosen language, remembered between launches. */
object Langs {
    var current by mutableStateOf(Lang.RU)
        private set

    val text get() = current.texts

    private fun prefs(context: Context) = context.getSharedPreferences("ui", Context.MODE_PRIVATE)

    fun load(context: Context) {
        val name = prefs(context).getString("lang", null)
        current = Lang.entries.firstOrNull { it.name == name } ?: Lang.RU
    }

    fun choose(context: Context, lang: Lang) {
        current = lang
        prefs(context).edit().putString("lang", lang.name).apply()
    }
}
