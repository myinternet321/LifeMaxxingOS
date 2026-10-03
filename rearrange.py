import sys

with open('app/src/main/java/com/example/MainActivity.kt', 'r') as f:
    lines = f.readlines()

# We know we added the Box at line 282 (index 281).
# We need to find the Active Modal Dialogs block.
start_idx = -1
end_idx = -1
for i, line in enumerate(lines):
    if '// Active Modal Dialogs' in line:
        start_idx = i
        break

if start_idx != -1:
    brace_count = 0
    in_anim_vis = False
    for i in range(start_idx, len(lines)):
        if 'AnimatedVisibility(' in lines[i]:
            in_anim_vis = True
        
        if in_anim_vis:
            brace_count += lines[i].count('{')
            brace_count -= lines[i].count('}')
            if brace_count == 0:
                end_idx = i
                break

if start_idx != -1 and end_idx != -1:
    print(f"Found dialog block from {start_idx} to {end_idx}")
    dialog_block = lines[start_idx:end_idx+1]
    
    # We need to find the end of the Scaffold.
    # The block we just extracted is inside a Box which is inside the Scaffold.
    # Wait, the Scaffold ends at the line right after `end_idx` + 2?
    # Let's find the `// Global Creation Bottom Sheet`
    global_idx = -1
    for i, line in enumerate(lines):
        if '// Global Creation Bottom Sheet' in line:
            global_idx = i
            break
            
    # The Scaffold ends just before global_idx
    scaffold_end_idx = global_idx - 1
    while lines[scaffold_end_idx].strip() == '':
        scaffold_end_idx -= 1
        
    print(f"Scaffold end is at {scaffold_end_idx}")
    
    # Wait, the dialog block is currently BEFORE scaffold_end_idx.
    # We want to remove dialog_block, and insert it AFTER scaffold_end_idx, and then add '}' to close the Box.
    
    new_lines = lines[:start_idx] + lines[end_idx+1:scaffold_end_idx+1]
    
    # Add the dialog block
    new_lines.extend(dialog_block)
    
    # Close the Box
    new_lines.append("    }\n")
    
    # Add the rest
    new_lines.extend(lines[scaffold_end_idx+1:])
    
    with open('app/src/main/java/com/example/MainActivity.kt', 'w') as f:
        f.writelines(new_lines)
    print("Rearranged successfully")
else:
    print("Could not find dialog block")
