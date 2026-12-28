package app.peatus.ui.stops

import android.view.HapticFeedbackConstants
import androidx.compose.animation.animateContentSize
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.LocalOverscrollConfiguration
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.unit.dp
import app.peatus.board.Board
import app.peatus.data.StopGroup

/**
 * A stop with a postcard for each side of the street. Dragging brings the neighbouring card
 * into place, and only towards a side that exists: right for the next one, left for the previous.
 */
@OptIn(ExperimentalFoundationApi::class)
@Composable
fun StopCard(board: Board, stop: StopGroup) {
    val side = board.sideOf(stop)
    val pager = rememberPagerState(initialPage = side) { stop.sides.size }
    val group by rememberUpdatedState(stop)
    val view = LocalView.current

    LaunchedEffect(side) {
        if (pager.currentPage != side && !pager.isScrollInProgress) pager.scrollToPage(side)
    }
    LaunchedEffect(pager) {
        snapshotFlow { pager.settledPage }.collect { page ->
            val platform = group.sides.getOrNull(page) ?: return@collect
            if (page != board.sideOf(group)) {
                view.performHapticFeedback(HapticFeedbackConstants.CONTEXT_CLICK)
                board.select(group.name, platform.siri)
            }
        }
    }

    // No stretch at the ends: a card that cannot turn that way does not move at all.
    CompositionLocalProvider(LocalOverscrollConfiguration provides null) {
        HorizontalPager(
            state = pager,
            reverseLayout = true,
            userScrollEnabled = stop.sides.size > 1,
            pageSpacing = 14.dp,
            verticalAlignment = Alignment.Top,
            modifier = Modifier.animateContentSize(),
        ) { page ->
            SideCard(board, stop, page)
        }
    }
}
