import re

with open('app/src/main/java/com/example/ui/components/Dialogs.kt', 'r') as f:
    content = f.read()

# Add imports
if 'import androidx.activity.compose.BackHandler' not in content:
    content = content.replace('import androidx.compose.runtime.Composable', 'import androidx.compose.runtime.Composable\nimport androidx.activity.compose.BackHandler\nimport androidx.compose.material3.AlertDialog\nimport androidx.compose.material3.TextButton')

# Modify signature
old_sig = """fun LifeMaxxingDialogScaffold(
    title: String,
    onDismiss: () -> Unit,
    onConfirm: () -> Unit,
    confirmText: String,
    onDelete: (() -> Unit)? = null,
    onReset: (() -> Unit)? = null,
    content: @Composable () -> Unit
) {"""

new_sig = """fun LifeMaxxingDialogScaffold(
    title: String,
    onDismiss: () -> Unit,
    onConfirm: () -> Unit,
    confirmText: String,
    onDelete: (() -> Unit)? = null,
    onReset: (() -> Unit)? = null,
    hasUnsavedChanges: Boolean = false,
    content: @Composable () -> Unit
) {
    var showConfirmDialog by remember { mutableStateOf(false) }

    val handleDismiss = {
        if (hasUnsavedChanges) {
            showConfirmDialog = true
        } else {
            onDismiss()
        }
    }

    BackHandler {
        handleDismiss()
    }
    
    if (showConfirmDialog) {
        AlertDialog(
            onDismissRequest = { showConfirmDialog = false },
            title = { Text("Discard changes?", fontWeight = FontWeight.Bold) },
            text = { Text("You have unsaved changes. Are you sure you want to discard them?") },
            confirmButton = {
                TextButton(onClick = {
                    showConfirmDialog = false
                    onDismiss()
                }) { Text("Discard") }
            },
            dismissButton = {
                TextButton(onClick = { showConfirmDialog = false }) { Text("Cancel") }
            }
        )
    }"""

content = content.replace(old_sig, new_sig)

# Replace onDismiss with handleDismiss in AppTopBar and OutlinedButton
# Note: we should only replace the ones inside LifeMaxxingDialogScaffold
# We can do this with regex.
# Actually we can just find 'onBack = onDismiss,' and change it to 'onBack = handleDismiss,'
content = content.replace('onBack = onDismiss,', 'onBack = handleDismiss,')
# For OutlinedButton, it has `onClick = onDismiss,` in LifeMaxxingDialogScaffold footer.
content = content.replace('onClick = onDismiss,\n                            shape = RoundedCornerShape(12.dp),\n                            colors = ButtonDefaults.outlinedButtonColors(contentColor = MaterialTheme.colorScheme.onSurfaceVariant)',
'onClick = handleDismiss,\n                            shape = RoundedCornerShape(12.dp),\n                            colors = ButtonDefaults.outlinedButtonColors(contentColor = MaterialTheme.colorScheme.onSurfaceVariant)')


with open('app/src/main/java/com/example/ui/components/Dialogs.kt', 'w') as f:
    f.write(content)
