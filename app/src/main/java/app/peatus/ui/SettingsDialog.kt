package app.peatus.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import app.peatus.ui.theme.Lang
import app.peatus.ui.theme.Langs
import app.peatus.ui.theme.Look
import app.peatus.ui.theme.Looks
import app.peatus.ui.theme.Ornament
import app.peatus.ui.theme.head
import app.peatus.ui.theme.press

/** Language and colour theme on one sheet; a choice applies at once. */
@Composable
fun SettingsDialog(onDismiss: () -> Unit) {
    val context = LocalContext.current
    val look = Looks.current
    val text = Langs.text

    Dialog(onDismissRequest = onDismiss) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier.fillMaxWidth()
                .background(look.card, RoundedCornerShape(3.dp))
                .border(1.dp, look.accent, RoundedCornerShape(3.dp))
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
        ) {
            Heading(text.languageHeading)
            Lang.entries.forEach {
                // Each language is named in its own face: the blackletter has no Cyrillic.
                Choice(it.texts.language, chosen = it == Langs.current, lang = it) { Langs.choose(context, it) }
            }
            Heading(text.lookHeading)
            Look.entries.forEach {
                Choice(text.looks.getValue(it), chosen = it == look) { Looks.choose(context, it) }
            }
            Text(
                text.close,
                style = press(16.sp, look.accent, bold = true),
                modifier = Modifier.clickable(onClick = onDismiss).padding(top = 14.dp, start = 12.dp, end = 12.dp),
            )
        }
    }
}

@Composable
private fun Heading(title: String) {
    val look = Looks.current
    Text(title, style = head(22.sp, look.accent), modifier = Modifier.padding(top = 8.dp))
    Ornament(look.accent, Modifier.padding(vertical = 6.dp))
}

@Composable
private fun Choice(title: String, chosen: Boolean, lang: Lang = Langs.current, onClick: () -> Unit) {
    val look = Looks.current
    Text(
        (if (chosen) "❖ " else "") + title,
        style = press(17.sp, if (chosen) look.accent else look.text, lang = lang),
        textAlign = TextAlign.Center,
        modifier = Modifier.fillMaxWidth().clickable(onClick = onClick).padding(vertical = 7.dp),
    )
}
