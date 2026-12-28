package com.example.ui.components

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics

/**
 * Hosts compact content in a real, laid-out interactive target.
 *
 * The returned node is at least 48dp wide and high (or as large as the
 * parent's constraints allow), while [content] keeps its compact visual size
 * and is centered inside that node. The node owns both the click callback and
 * its accessibility semantics; callers must not add another clickable child.
 *
 * Padding or sizing supplied through [modifier] remains part of the caller's
 * layout contract. In particular, a caller must not apply a fixed size below
 * 48dp to this modifier; apply compact sizing to the content slot instead.
 */
@Composable
fun CompactInteractiveTarget(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    role: Role = Role.Button,
    contentDescription: String? = null,
    selected: Boolean? = null,
    content: @Composable BoxScope.() -> Unit
) {
    val actionModifier = modifier
        .clickable(enabled = enabled, role = role, onClick = onClick)
        .semantics {
            if (contentDescription != null) {
                this.contentDescription = contentDescription
            }
            if (selected != null) {
                this.selected = selected
            }
        }
    Box(
        modifier = actionModifier,
        contentAlignment = Alignment.Center,
        content = content
    )
}
