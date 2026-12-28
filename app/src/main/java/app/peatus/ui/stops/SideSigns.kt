package app.peatus.ui.stops

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import app.peatus.board.Board
import app.peatus.data.StopGroup
import app.peatus.data.headline
import app.peatus.ui.theme.Langs
import app.peatus.ui.theme.Looks
import app.peatus.ui.theme.press

/**
 * Both directions in the top corners of the picture, the shown one lit. The omnibus drives
 * towards the lit corner.
 */
@Composable
fun BoxScope.SideSigns(board: Board, stop: StopGroup, side: Int) {
    val sides = stop.sides
    val other = when {
        sides.size < 2 -> null
        side + 1 < sides.size -> side + 1
        else -> side - 1
    }
    Box(Modifier.fillMaxWidth().align(Alignment.TopCenter).padding(4.dp)) {
        listOfNotNull(side, other).forEach { index ->
            val onRight = if (index == side) side % 2 == 1 else side % 2 == 0
            val destination = headline(board.lines(sides[index].siri))
            Sign(
                text = destination?.let(Langs.text.towards) ?: Langs.text.noTripsShort,
                lit = index == side,
                modifier = Modifier.align(if (onRight) Alignment.TopEnd else Alignment.TopStart),
            )
        }
    }
}

@Composable
private fun Sign(text: String, lit: Boolean, modifier: Modifier) {
    val look = Looks.current
    Text(
        text,
        style = press(12.sp, if (lit) look.card else Color.White, bold = lit),
        maxLines = 1,
        overflow = TextOverflow.Ellipsis,
        modifier = modifier
            .widthIn(max = 160.dp)
            .background(if (lit) look.accent else Color(0x8C101A30), RoundedCornerShape(3.dp))
            .padding(horizontal = 7.dp, vertical = 2.dp),
    )
}
