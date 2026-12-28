package app.peatus.ui.stops

import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import app.peatus.board.Board
import app.peatus.data.StopGroup
import app.peatus.data.headline
import app.peatus.ui.scene.Postcard
import app.peatus.ui.scene.dayTimeAt
import app.peatus.ui.theme.Langs
import app.peatus.ui.theme.Looks
import app.peatus.ui.theme.head
import app.peatus.ui.theme.press
import kotlin.math.absoluteValue

/** The postcard of one side of the street. A long press opens the pin and hide menu. */
@OptIn(ExperimentalFoundationApi::class)
@Composable
fun SideCard(board: Board, stop: StopGroup, side: Int) {
    val look = Looks.current
    var menu by remember { mutableStateOf(false) }
    val platform = stop.sides[side]
    val lines = board.lines(platform.siri)
    val data = board.live[platform.siri]
    val pinned = stop.name in board.pinned

    Box {
        Column(
            Modifier.fillMaxWidth()
                .clip(RoundedCornerShape(3.dp))
                .background(look.card)
                .border(1.dp, look.accent, RoundedCornerShape(3.dp))
                .combinedClickable(onClick = {}, onLongClick = { menu = true })
                .padding(6.dp),
        ) {
            Box {
                Postcard(
                    dayTimeAt(board.now),
                    // Cards start out of step with each other.
                    delayMs = (stop.name.hashCode().absoluteValue + side * 700) % 3000,
                    // The omnibus heads for the lit sign, which is on the left for even sides.
                    fromRight = side % 2 == 0,
                )
                SideSigns(board, stop, side)
            }
            Column(Modifier.padding(horizontal = 4.dp, vertical = 3.dp)) {
                Text(
                    (if (pinned) "★ " else "") + stop.name,
                    style = head(20.sp, look.accent),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                val towards = headline(lines)?.let { Langs.text.towards(it) + " · " } ?: ""
                Text(
                    towards + Langs.text.metres(platform.meters),
                    style = press(12.sp, look.text),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
            if (lines.isEmpty()) {
                val status = when {
                    data == null -> Langs.text.loading
                    data.failed -> Langs.text.noLink
                    else -> Langs.text.noTrips
                }
                Text(
                    status,
                    style = press(14.sp, look.faded),
                    modifier = Modifier.align(Alignment.CenterHorizontally).padding(4.dp),
                )
            }
            lines.forEach { DepartureRow(it) }
        }
        DropdownMenu(
            expanded = menu,
            onDismissRequest = { menu = false },
            modifier = Modifier.background(look.card),
        ) {
            DropdownMenuItem(
                text = { Text(if (pinned) Langs.text.unpin else Langs.text.pin, style = press(16.sp, look.text)) },
                onClick = { board.togglePin(stop.name); menu = false },
            )
            DropdownMenuItem(
                text = { Text(Langs.text.hide, style = press(16.sp, look.text)) },
                onClick = { board.toggleHidden(stop.name); menu = false },
            )
        }
    }
}
