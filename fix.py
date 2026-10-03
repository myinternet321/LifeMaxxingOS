with open('app/src/main/java/com/example/MainActivity.kt', 'r') as f:
    lines = f.readlines()

# We need to find `// Active Modal Dialogs`
bad_idx = -1
for i, line in enumerate(lines):
    if '// Active Modal Dialogs' in line:
        bad_idx = i
        break

if bad_idx != -1:
    # 10 lines were moved down
    block = lines[bad_idx:bad_idx+10]
    
    # We remove them from their current position
    new_lines = lines[:bad_idx] + lines[bad_idx+10:]
    
    # And we insert them back at line 678 (where `visible = activeDialog != null` is)
    target_idx = -1
    for i, line in enumerate(new_lines):
        if 'visible = activeDialog != null' in line:
            target_idx = i
            break
            
    if target_idx != -1:
        new_lines = new_lines[:target_idx] + block + new_lines[target_idx:]
        
        # We also added `Box(modifier = Modifier.fillMaxSize()) {` at line 282
        # Let's remove it if it exists.
        if 'Box(modifier = Modifier.fillMaxSize()) {' in new_lines[281]:
            new_lines.pop(281)
            
            # Find the closing brace for that Box we added, it was before `// Global Creation Bottom Sheet`
            box_close_idx = -1
            for i, line in enumerate(new_lines):
                if '// Global Creation Bottom Sheet' in line:
                    box_close_idx = i - 1
                    break
            if box_close_idx != -1:
                # Remove the closing brace
                new_lines.pop(box_close_idx)
                
        with open('app/src/main/java/com/example/MainActivity.kt', 'w') as f:
            f.writelines(new_lines)
        print("Fixed!")
