package app.peatus.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import app.peatus.board.Board
import app.peatus.ui.theme.Langs
import app.peatus.ui.theme.Looks
import app.peatus.ui.theme.Ornament
import app.peatus.ui.theme.head
import app.peatus.ui.theme.press
import kotlinx.coroutines.launch

/** Where the board is looking; a tap opens the address search. */
@Composable
fun AddressBar(board: Board, onSearch: suspend (String) -> String?) {
    val look = Looks.current
    var asking by remember { mutableStateOf(false) }
    val chosen = board.chosen
    val label = chosen?.label ?: board.here ?: Langs.text.myPosition

    Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.fillMaxWidth()) {
        Text(
            (if (chosen == null) Langs.text.youAreHere else Langs.text.watching) + label + "  ✎",
            style = press(15.sp, look.text),
            textAlign = TextAlign.Center,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.clickable { asking = true }.padding(horizontal = 10.dp, vertical = 6.dp),
        )
        if (chosen != null) {
            Text(
                Langs.text.backToMe,
                style = press(14.sp, look.accent),
                modifier = Modifier.clickable { board.lookAt(null) }.padding(horizontal = 10.dp, vertical = 4.dp),
            )
        }
    }
    if (asking) AddressDialog(onSearch) { asking = false }
}

@Composable
private fun AddressDialog(onSearch: suspend (String) -> String?, onDismiss: () -> Unit) {
    val look = Looks.current
    val scope = rememberCoroutineScope()
    val focus = remember { FocusRequester() }
    var query by remember { mutableStateOf("") }
    var message by remember { mutableStateOf<String?>(null) }

    val searching = Langs.text.searching

    fun submit() {
        if (query.isBlank()) return
        message = searching
        scope.launch {
            message = onSearch(query.trim())
            if (message == null) onDismiss()
        }
    }

    Dialog(onDismissRequest = onDismiss) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier.fillMaxWidth()
                .background(look.card, RoundedCornerShape(3.dp))
                .border(1.dp, look.accent, RoundedCornerShape(3.dp))
                .padding(16.dp),
        ) {
            Text(Langs.text.address, style = head(22.sp, look.accent))
            Ornament(look.accent, Modifier.padding(vertical = 6.dp))
            BasicTextField(
                value = query,
                onValueChange = { query = it; message = null },
                singleLine = true,
                textStyle = press(18.sp, look.text),
                cursorBrush = SolidColor(look.accent),
                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
                keyboardActions = KeyboardActions(onSearch = { submit() }),
                modifier = Modifier.fillMaxWidth()
                    .focusRequester(focus)
                    .border(1.dp, look.rule)
                    .padding(10.dp),
            )
            message?.let { Text(it, style = press(14.sp, look.faded), modifier = Modifier.padding(top = 8.dp)) }
            Row(horizontalArrangement = Arrangement.spacedBy(32.dp), modifier = Modifier.padding(top = 12.dp)) {
                Text(Langs.text.cancel, style = press(16.sp, look.faded), modifier = Modifier.clickable(onClick = onDismiss).padding(6.dp))
                Text(Langs.text.search, style = press(16.sp, look.accent, bold = true), modifier = Modifier.clickable { submit() }.padding(6.dp))
            }
        }
    }
    LaunchedEffect(Unit) { focus.requestFocus() }
}
