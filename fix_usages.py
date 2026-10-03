with open('app/src/main/java/com/example/ui/components/Dialogs.kt', 'r') as f:
    content = f.read()

content = content.replace(",,\n        hasUnsavedChanges = hasUnsavedChanges", ",\n        hasUnsavedChanges = hasUnsavedChanges")
content = content.replace(",\n        hasUnsavedChanges = hasUnsavedChanges\n", ",\n        hasUnsavedChanges = hasUnsavedChanges,\n")

content = content.replace("com.example.util.DateUtils.today()", "DateUtils.today()")
content = content.replace("initialHabit?.frequency ?: \"daily\"", "initialHabit?.frequency ?: \"Daily\"")

with open('app/src/main/java/com/example/ui/components/Dialogs.kt', 'w') as f:
    f.write(content)
