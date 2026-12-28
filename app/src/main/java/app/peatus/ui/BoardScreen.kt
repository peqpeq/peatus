package app.peatus.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import app.peatus.board.Board
import app.peatus.ui.stops.StopCard
import app.peatus.ui.theme.Langs
import app.peatus.ui.theme.Looks
import app.peatus.ui.theme.Ornament
import app.peatus.ui.theme.head
import app.peatus.ui.theme.press

enum class Access { OK, NO_PERMISSION, LOCATION_OFF }

// The interface is in pre-reform spelling; stop names stay as the city gives them.
@Composable
fun BoardScreen(
    board: Board,
    access: Access,
    onFixAccess: () -> Unit,
    onRefresh: () -> Unit,
    onSearch: suspend (String) -> String?,
) {
    Column(Modifier.fillMaxSize().background(Looks.current.backdrop).padding(horizontal = 14.dp)) {
        Header(onRefresh)
        AddressBar(board, onSearch)
        val own = board.chosen == null
        val text = Langs.text
        val message = when {
            own && access == Access.NO_PERMISSION -> text.noPermission
            own && access == Access.LOCATION_OFF -> text.locationOff
            board.offline -> text.offline
            own && !board.located -> text.locating
            board.outside -> text.outside
            else -> null
        }
        if (message != null) {
            Text(
                message,
                style = press(17.sp, Looks.current.text),
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth()
                    .clickable(enabled = own && access != Access.OK, onClick = onFixAccess)
                    .padding(16.dp),
            )
        }
        LazyColumn(
            verticalArrangement = Arrangement.spacedBy(12.dp),
            contentPadding = PaddingValues(vertical = 10.dp),
        ) {
            items(board.shown(), key = { it.name }) { StopCard(board, it) }
            items(board.hiddenNearby(), key = { "hidden " + it.name }) { stop ->
                Text(
                    text.hiddenStop(stop.name, stop.meters),
                    style = press(14.sp, Looks.current.accent),
                    textAlign = TextAlign.Center,
                    modifier = Modifier.fillMaxWidth()
                        .clickable { board.toggleHidden(stop.name) }
                        .padding(8.dp),
                )
            }
        }
    }
}

@Composable
private fun Header(onRefresh: () -> Unit) {
    val look = Looks.current
    var settings by remember { mutableStateOf(false) }
    Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.fillMaxWidth().padding(top = 12.dp)) {
        Text(Langs.text.title, style = head(26.sp, look.accent), letterSpacing = 3.sp)
        Ornament(look.accent, Modifier.padding(vertical = 3.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(24.dp)) {
            Text(
                Langs.text.refresh,
                style = press(14.sp, look.accent),
                modifier = Modifier.clickable(onClick = onRefresh).padding(horizontal = 8.dp, vertical = 3.dp),
            )
            Text(
                Langs.text.settings,
                style = press(14.sp, look.accent),
                modifier = Modifier.clickable { settings = true }.padding(horizontal = 8.dp, vertical = 3.dp),
            )
        }
    }
    if (settings) SettingsDialog { settings = false }
}
