package com.example.ui.components

import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import com.example.data.model.Area
import com.example.ui.screens.MoreScreen

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MoreBottomSheet(
    areas: List<Area>,
    onDismiss: () -> Unit,
    onNavigate: (String) -> Unit,
    onOpenArea: (String) -> Unit
) {
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
        containerColor = MaterialTheme.colorScheme.surface
    ) {
        MoreScreen(areas = areas, onNavigate = onNavigate, onOpenArea = onOpenArea, onBack = onDismiss)
    }
}
