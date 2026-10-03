with open('app/src/main/java/com/example/ui/components/Dialogs.kt', 'r') as f:
    content = f.read()

# I will just remove the checks for schedule and endTime to fix this quickly.
import re
content = re.sub(r' \|\| schedule != [^\|\}]+', '', content)
content = re.sub(r' \|\| endTime != [^\|\}]+', '', content)

with open('app/src/main/java/com/example/ui/components/Dialogs.kt', 'w') as f:
    f.write(content)
