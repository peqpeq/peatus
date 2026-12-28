package app.peatus.ui.stops

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import app.peatus.data.Line
import app.peatus.ui.theme.Langs
import app.peatus.ui.theme.Looks
import app.peatus.ui.theme.press

/** One line: route medallion, destination, the first departure and the next. */
@Composable
fun DepartureRow(line: Line) {
    val look = Looks.current
    Column {
        Box(Modifier.fillMaxWidth().height(1.dp).background(look.rule))
        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.padding(horizontal = 2.dp, vertical = 3.dp)) {
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier.size(24.dp)
                    .background(medallion(line.type), CircleShape)
                    .border(1.dp, look.accent, CircleShape),
            ) {
                Text(line.route, style = press(if (line.route.length > 2) 9.sp else 12.sp, Color.White, bold = true), maxLines = 1)
            }
            Text(
                line.dest,
                style = press(14.sp, look.text),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f).padding(horizontal = 8.dp),
            )
            Text(wait(line.times.first()), style = press(15.sp, look.accent, bold = true), maxLines = 1)
            Text(
                line.times.getOrNull(1)?.let(::wait) ?: "",
                style = press(12.sp, look.faded),
                textAlign = TextAlign.End,
                maxLines = 1,
                modifier = Modifier.width(56.dp),
            )
        }
    }
}

/** Buses in teal like the omnibus, trams in red, trolleybuses in blue. */
private fun medallion(type: String): Color = when (type) {
    "tram" -> Color(0xFF8E2430)
    "trol", "trolleybus" -> Color(0xFF2B4C7E)
    else -> Color(0xFF0C8478)
}

private fun wait(seconds: Int) =
    if (seconds < 60) Langs.text.now else Langs.text.minutes(seconds / 60)
