import re

with open('app/src/main/java/com/example/ui/screens/JournalScreen.kt', 'r') as f:
    content = f.read()

scaffold_idx = content.find("LifeMaxxingDialogScaffold(")

if scaffold_idx != -1:
    derived_state = f"    val hasUnsavedChanges by remember {{ androidx.compose.runtime.derivedStateOf {{ editText != (editingEntry?.text ?: \"\") }} }}\n\n"
    content = content[:scaffold_idx] + derived_state + content[scaffold_idx:]
    
    confirm_idx = content.find("confirmText =", scaffold_idx)
    if confirm_idx != -1:
        end_of_line = content.find("\n", confirm_idx)
        content = content[:end_of_line] + ",\n        hasUnsavedChanges = hasUnsavedChanges" + content[end_of_line:]

with open('app/src/main/java/com/example/ui/screens/JournalScreen.kt', 'w') as f:
    f.write(content)
