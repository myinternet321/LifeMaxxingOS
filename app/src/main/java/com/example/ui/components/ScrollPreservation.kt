package com.example.ui.components

import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue

/**
 * Ensures that applying, changing, or clearing any Filter or Sort
 * NEVER unexpectedly jumps the list to the bottom or end.
 *
 * Preserves the user's current scroll position (index & offset) across
 * filtering and sorting changes, moving only to the nearest valid position
 * if the item count shrinks.
 */
@Composable
fun rememberPreservedLazyListState(
    itemCount: Int,
    filterOrSortKey: Any?
): LazyListState {
    val listState = rememberLazyListState()
    var savedIndex by remember { mutableIntStateOf(0) }
    var savedOffset by remember { mutableIntStateOf(0) }
    var lastKey by remember { mutableStateOf(filterOrSortKey) }

    // Continuously track user's active scroll position
    LaunchedEffect(listState.firstVisibleItemIndex, listState.firstVisibleItemScrollOffset) {
        savedIndex = listState.firstVisibleItemIndex
        savedOffset = listState.firstVisibleItemScrollOffset
    }

    // When the filter/sort criteria change, request scroll to the nearest valid position
    if (lastKey != filterOrSortKey) {
        lastKey = filterOrSortKey
        val maxValidIndex = (itemCount - 1).coerceAtLeast(0)
        val targetIndex = if (itemCount > 0) savedIndex.coerceIn(0, maxValidIndex) else 0
        val targetOffset = if (targetIndex == savedIndex) savedOffset else 0
        listState.requestScrollToItem(targetIndex, targetOffset)
    }

    return listState
}
