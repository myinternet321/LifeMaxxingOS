import re

with open('app/src/main/java/com/example/ui/components/Dialogs.kt', 'r') as f:
    content = f.read()

def patch_dialog(content, dialog_name, state_vars, initial_vars_checks):
    # state_vars is a list of variables we are tracking
    # initial_vars_checks is the boolean condition string
    # We find where LifeMaxxingDialogScaffold is called inside the dialog
    # We insert `val hasUnsavedChanges by remember { derivedStateOf { ... } }` just before it
    # We insert `hasUnsavedChanges = hasUnsavedChanges,` into the call
    
    search_pattern = f"fun {dialog_name}("
    dialog_idx = content.find(search_pattern)
    if dialog_idx == -1: return content
    
    scaffold_call_idx = content.find("LifeMaxxingDialogScaffold(", dialog_idx)
    
    if scaffold_call_idx != -1:
        derived_state = f"    val hasUnsavedChanges by remember {{ androidx.compose.runtime.derivedStateOf {{ {initial_vars_checks} }} }}\n\n"
        content = content[:scaffold_call_idx] + derived_state + content[scaffold_call_idx:]
        
        # Now find the end of LifeMaxxingDialogScaffold parameters
        # insert hasUnsavedChanges = hasUnsavedChanges,
        # It's easier to replace `confirmText = "...",` with `confirmText = "...",\n        hasUnsavedChanges = hasUnsavedChanges,`
        
        # We need to find `confirmText = ` in the current dialog block
        confirm_idx = content.find("confirmText =", scaffold_call_idx)
        if confirm_idx != -1:
            end_of_line = content.find("\n", confirm_idx)
            content = content[:end_of_line] + ",\n        hasUnsavedChanges = hasUnsavedChanges" + content[end_of_line:]
            
    return content

content = patch_dialog(content, "TaskDialog", [], 'title != (initialTask?.title ?: "") || cat != initialCat || date != (initialTask?.date ?: defaultDate ?: com.example.util.DateUtils.today()) || time != (initialTask?.time ?: "") || priority != (initialTask?.priority ?: "Medium") || notes != (initialTask?.notes ?: "")')

content = patch_dialog(content, "HabitDialog", [], 'name != (initialHabit?.name ?: "") || cat != initialCat || frequency != (initialHabit?.frequency ?: "daily")')

content = patch_dialog(content, "GoalDialog", [], 'title != (initialGoal?.title ?: "") || cat != initialCat || targetDate != (initialGoal?.targetDate ?: "") || status != (initialGoal?.status ?: "active")')

content = patch_dialog(content, "EventDialog", [], 'title != (initialEvent?.title ?: "") || cat != initialCat || date != (initialEvent?.date ?: defaultDate ?: com.example.util.DateUtils.today()) || startTime != (initialEvent?.startTime ?: "09:00") || endTime != (initialEvent?.endTime ?: "10:00")')

content = patch_dialog(content, "AreaDialog", [], 'name != (initialArea?.name ?: "") || active != (initialArea?.active ?: true)')

content = patch_dialog(content, "ReminderDialog", [], 'title != (initialReminder?.title ?: defaultTitle ?: "") || date != (initialReminder?.date ?: defaultDate ?: com.example.util.DateUtils.today()) || time != (initialReminder?.time ?: defaultTime ?: "09:00") || priority != (initialReminder?.priority ?: "Medium") || recurrence != (initialReminder?.recurrence ?: "none")')

with open('app/src/main/java/com/example/ui/components/Dialogs.kt', 'w') as f:
    f.write(content)

