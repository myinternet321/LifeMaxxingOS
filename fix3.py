with open('app/src/main/java/com/example/ui/components/Dialogs.kt', 'r') as f:
    content = f.read()

content = content.replace('date != (initialGoal?.date ?: "")', 'deadline != (initialGoal?.deadline ?: "")')

with open('app/src/main/java/com/example/ui/components/Dialogs.kt', 'w') as f:
    f.write(content)
