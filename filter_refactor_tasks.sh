#!/bin/bash
cat << 'INNER_EOF' > /tmp/task_screen_patch.txt
--- app/src/main/java/com/example/ui/screens/TasksScreen.kt
+++ app/src/main/java/com/example/ui/screens/TasksScreen.kt
@@ -19,6 +19,7 @@
 import androidx.compose.foundation.layout.width
 import androidx.compose.foundation.lazy.LazyColumn
 import androidx.compose.foundation.lazy.items
+import androidx.compose.animation.AnimatedVisibility
 import androidx.compose.foundation.rememberScrollState
 import androidx.compose.foundation.shape.CircleShape
 import androidx.compose.foundation.shape.RoundedCornerShape
@@ -99,6 +100,7 @@
     var areaMenuExpanded by remember { mutableStateOf(false) }
     var statusMenuExpanded by remember { mutableStateOf(false) }
     var priorityMenuExpanded by remember { mutableStateOf(false) }
+    var showFilterDrawer by remember { mutableStateOf(false) }
 
     val isFilterActive = searchQuery.isNotBlank() ||
             areaFilter != "all" ||
@@ -148,111 +150,119 @@
             }
         )
 
-        // Comprehensive Filter Toolbar
-        Column(
+        // Search Bar & Filter Toggle Button
+        Row(
             modifier = Modifier
                 .fillMaxWidth()
-                .background(MaterialTheme.colorScheme.surface)
-                .border(0.5.dp, extended.line)
-                .padding(horizontal = 14.dp, vertical = 8.dp),
-            verticalArrangement = Arrangement.spacedBy(8.dp)
+                .padding(horizontal = 16.dp, vertical = 8.dp),
+            verticalAlignment = Alignment.CenterVertically,
+            horizontalArrangement = Arrangement.spacedBy(8.dp)
         ) {
-            // Search field
             OutlinedTextField(
                 value = searchQuery,
                 onValueChange = onSearchChange,
-                placeholder = { Text("Search tasks...", fontSize = 13.sp) },
-                leadingIcon = { Icon(Icons.Default.Search, contentDescription = "Search", modifier = Modifier.size(18.dp)) },
+                placeholder = { Text("Search tasks, notes...", fontSize = 13.sp) },
+                leadingIcon = {
+                    Icon(Icons.Default.Search, contentDescription = null, modifier = Modifier.size(18.dp))
+                },
                 trailingIcon = {
-                    if (searchQuery.isNotEmpty()) {
+                    if (searchQuery.isNotBlank()) {
                         IconButton(onClick = { onSearchChange("") }) {
-                            Icon(Icons.Default.Clear, contentDescription = "Clear", modifier = Modifier.size(16.dp))
+                            Icon(Icons.Default.Clear, contentDescription = "Clear", modifier = Modifier.size(18.dp))
                         }
                     }
                 },
-                modifier = Modifier.fillMaxWidth().height(48.dp).testTag("task_search_input"),
                 singleLine = true,
-                shape = RoundedCornerShape(12.dp)
+                shape = RoundedCornerShape(12.dp),
+                modifier = Modifier
+                    .weight(1f)
+                    .height(48.dp)
+                    .testTag("task_search_input")
             )
-
-            // Date Quick Filter Chips
-            Row(
-                modifier = Modifier
-                    .fillMaxWidth()
-                    .horizontalScroll(rememberScrollState()),
-                horizontalArrangement = Arrangement.spacedBy(6.dp)
-            ) {
-                listOf(
-                    "all" to "All Dates",
-                    "today" to "Today",
-                    "upcoming" to "Upcoming",
-                    "overdue" to "Overdue"
-                ).forEach { (key, label) ->
-                    val selected = dateFilter.equals(key, ignoreCase = true)
-                    FilterChip(
-                        selected = selected,
-                        onClick = { onDateFilterChange(if (selected && key != "all") "all" else key) },
-                        label = { Text(label, fontSize = 11.sp, fontWeight = if (selected) FontWeight.Bold else FontWeight.Normal) },
-                        shape = RoundedCornerShape(8.dp),
-                        colors = FilterChipDefaults.filterChipColors(
-                            selectedContainerColor = MaterialTheme.colorScheme.primary,
-                            selectedLabelColor = MaterialTheme.colorScheme.onPrimary
-                        )
-                    )
-                }
+            
+            val activeFilterCount = (if (statusFilter != "all") 1 else 0) +
+                (if (areaFilter != "all") 1 else 0) +
+                (if (priorityFilter != "all") 1 else 0) +
+                (if (dateFilter != "all") 1 else 0)
+                
+            OutlinedButton(
+                onClick = { showFilterDrawer = !showFilterDrawer },
+                shape = RoundedCornerShape(12.dp),
+                contentPadding = PaddingValues(horizontal = 10.dp, vertical = 0.dp),
+                colors = ButtonDefaults.outlinedButtonColors(
+                    containerColor = if (showFilterDrawer || activeFilterCount > 0)
+                        MaterialTheme.colorScheme.primary.copy(alpha = 0.12f)
+                    else MaterialTheme.colorScheme.surface,
+                    contentColor = if (showFilterDrawer || activeFilterCount > 0)
+                        MaterialTheme.colorScheme.primary
+                    else MaterialTheme.colorScheme.onSurfaceVariant
+                ),
+                border = androidx.compose.foundation.BorderStroke(
+                    1.dp,
+                    if (showFilterDrawer || activeFilterCount > 0) MaterialTheme.colorScheme.primary else extended.line
+                ),
+                modifier = Modifier
+                    .height(48.dp)
+                    .testTag("filter_toggle_button")
+            ) {
+                Icon(
+                    imageVector = Icons.Default.FilterList,
+                    contentDescription = "Toggle Filters",
+                    modifier = Modifier.size(18.dp)
+                )
+                Spacer(modifier = Modifier.width(6.dp))
+                Text(
+                    text = if (showFilterDrawer) "Hide" else "Filters",
+                    fontSize = 12.sp,
+                    fontWeight = FontWeight.SemiBold
+                )
+                if (activeFilterCount > 0) {
+                    Spacer(modifier = Modifier.width(4.dp))
+                    Box(
+                        modifier = Modifier
+                            .clip(CircleShape)
+                            .background(MaterialTheme.colorScheme.primary)
+                            .padding(horizontal = 5.dp, vertical = 1.dp),
+                        contentAlignment = Alignment.Center
+                    ) {
+                        Text(
+                            text = "$activeFilterCount",
+                            fontSize = 10.sp,
+                            fontWeight = FontWeight.Bold,
+                            color = MaterialTheme.colorScheme.onPrimary
+                        )
+                    }
+                }
             }
-
-            // Dropdown Filters Row: Area + Status + Priority
-            Row(
-                modifier = Modifier.fillMaxWidth(),
-                horizontalArrangement = Arrangement.spacedBy(6.dp)
+        }
+        
+        val activeFiltersSummary = mutableListOf<String>()
+        if (statusFilter != "all") activeFiltersSummary.add(statusFilter.replaceFirstChar { it.uppercase() })
+        if (areaFilter != "all") activeFiltersSummary.add(areas.find { it.id == areaFilter }?.name ?: areaFilter)
+        if (priorityFilter != "all") activeFiltersSummary.add(priorityFilter)
+        if (dateFilter != "all") activeFiltersSummary.add(dateFilter.replaceFirstChar { it.uppercase() })
+        
+        if (!showFilterDrawer && activeFiltersSummary.isNotEmpty()) {
+            Row(
+                modifier = Modifier
+                    .fillMaxWidth()
+                    .padding(horizontal = 16.dp, vertical = 2.dp),
+                verticalAlignment = Alignment.CenterVertically,
+                horizontalArrangement = Arrangement.SpaceBetween
             ) {
-                // Area Dropdown
-                Box(modifier = Modifier.weight(1f)) {
-                    val currentAreaName = if (areaFilter == "all") "Area: All" else activeAreas.find { it.id == areaFilter }?.name ?: "Area"
-                    OutlinedButton(
-                        onClick = { areaMenuExpanded = true },
-                        shape = RoundedCornerShape(10.dp),
-                        contentPadding = PaddingValues(horizontal = 8.dp, vertical = 4.dp),
-                        modifier = Modifier.fillMaxWidth().height(34.dp)
-                    ) {
-                        Text(currentAreaName, maxLines = 1, fontSize = 11.sp, overflow = TextOverflow.Ellipsis)
-                        Icon(Icons.Default.ArrowDropDown, contentDescription = null, modifier = Modifier.size(14.dp))
-                    }
-                    DropdownMenu(
-                        expanded = areaMenuExpanded,
-                        onDismissRequest = { areaMenuExpanded = false }
-                    ) {
-                        DropdownMenuItem(
-                            text = { Text("All areas") },
-                            onClick = {
-                                onAreaFilterChange("all")
-                                areaMenuExpanded = false
-                            }
-                        )
-                        activeAreas.forEach { a ->
-                            DropdownMenuItem(
-                                text = { Text(a.name) },
-                                onClick = {
-                                    onAreaFilterChange(a.id)
-                                    areaMenuExpanded = false
-                                }
-                            )
-                        }
-                    }
-                }
-
-                // Status Dropdown
-                Box(modifier = Modifier.weight(1f)) {
-                    val currentStatusName = when (statusFilter.lowercase()) {
-                        "open" -> "Status: Open"
-                        "done" -> "Status: Done"
-                        else -> "Status: All"
-                    }
-                    OutlinedButton(
-                        onClick = { statusMenuExpanded = true },
-                        shape = RoundedCornerShape(10.dp),
-                        contentPadding = PaddingValues(horizontal = 8.dp, vertical = 4.dp),
-                        modifier = Modifier.fillMaxWidth().height(34.dp)
-                    ) {
-                        Text(currentStatusName, maxLines = 1, fontSize = 11.sp, overflow = TextOverflow.Ellipsis)
-                        Icon(Icons.Default.ArrowDropDown, contentDescription = null, modifier = Modifier.size(14.dp))
-                    }
-                    DropdownMenu(
-                        expanded = statusMenuExpanded,
-                        onDismissRequest = { statusMenuExpanded = false }
-                    ) {
-                        DropdownMenuItem(text = { Text("All status") }, onClick = { onStatusFilterChange("all"); statusMenuExpanded = false })
-                        DropdownMenuItem(text = { Text("Open") }, onClick = { onStatusFilterChange("open"); statusMenuExpanded = false })
-                        DropdownMenuItem(text = { Text("Done") }, onClick = { onStatusFilterChange("done"); statusMenuExpanded = false })
-                    }
-                }
-
-                // Priority Dropdown
-                Box(modifier = Modifier.weight(1f)) {
-                    val currentPriorityName = if (priorityFilter == "all") "Priority: All" else "Prio: $priorityFilter"
-                    OutlinedButton(
-                        onClick = { priorityMenuExpanded = true },
-                        shape = RoundedCornerShape(10.dp),
-                        contentPadding = PaddingValues(horizontal = 8.dp, vertical = 4.dp),
-                        modifier = Modifier.fillMaxWidth().height(34.dp)
-                    ) {
-                        Text(currentPriorityName, maxLines = 1, fontSize = 11.sp, overflow = TextOverflow.Ellipsis)
-                        Icon(Icons.Default.ArrowDropDown, contentDescription = null, modifier = Modifier.size(14.dp))
-                    }
-                    DropdownMenu(
-                        expanded = priorityMenuExpanded,
-                        onDismissRequest = { priorityMenuExpanded = false }
-                    ) {
-                        listOf("all" to "All priorities", "High" to "High", "Medium" to "Medium", "Low" to "Low").forEach { (key, label) ->
-                            DropdownMenuItem(text = { Text(label) }, onClick = { onPriorityFilterChange(key); priorityMenuExpanded = false })
-                        }
-                    }
-                }
-            }
-
-            // Reset filters row when active
-            if (isFilterActive) {
-                Row(
-                    modifier = Modifier.fillMaxWidth(),
-                    horizontalArrangement = Arrangement.SpaceBetween,
-                    verticalAlignment = Alignment.CenterVertically
-                ) {
-                    Text(
-                        text = "Filtered (${filteredTasks.size} tasks)",
-                        fontSize = 11.sp,
-                        color = MaterialTheme.colorScheme.primary,
-                        fontWeight = FontWeight.SemiBold
-                    )
-                    Text(
-                        text = "Reset all",
-                        fontSize = 11.sp,
-                        color = extended.bad,
-                        fontWeight = FontWeight.Bold,
-                        modifier = Modifier
-                            .minimumInteractiveComponentSize().clickable {
-                                onSearchChange("")
-                                onAreaFilterChange("all")
-                                onStatusFilterChange("all")
-                                onPriorityFilterChange("all")
-                                onDateFilterChange("all")
-                            }
-                            .padding(4.dp)
-                    )
-                }
+                Text(
+                    text = "Filtered by: ${activeFiltersSummary.joinToString(", ")}",
+                    style = MaterialTheme.typography.labelSmall.copy(
+                        color = MaterialTheme.colorScheme.primary,
+                        fontWeight = FontWeight.SemiBold
+                    ),
+                    maxLines = 1,
+                    modifier = Modifier.weight(1f)
+                )
+                Text(
+                    text = "Clear",
+                    style = MaterialTheme.typography.labelSmall.copy(
+                        color = extended.bad,
+                        fontWeight = FontWeight.Bold
+                    ),
+                    modifier = Modifier
+                        .minimumInteractiveComponentSize().clickable {
+                            onStatusFilterChange("all")
+                            onAreaFilterChange("all")
+                            onPriorityFilterChange("all")
+                            onDateFilterChange("all")
+                        }
+                        .padding(horizontal = 4.dp, vertical = 2.dp)
+                )
+            }
+        }
+        
+        // Entire Collapsible Filter Section
+        AnimatedVisibility(visible = showFilterDrawer) {
+            Column(modifier = Modifier.fillMaxWidth()) {
+                // Horizontal Status Filter Chips Row
+                Row(
+                    modifier = Modifier
+                        .fillMaxWidth()
+                        .horizontalScroll(rememberScrollState())
+                        .padding(horizontal = 16.dp, vertical = 4.dp),
+                    horizontalArrangement = Arrangement.spacedBy(6.dp)
+                ) {
+                    listOf(
+                        "all" to "All Status",
+                        "open" to "Open Tasks",
+                        "done" to "Done Tasks"
+                    ).forEach { (code, label) ->
+                        val isSelected = statusFilter == code
+                        FilterChip(
+                            selected = isSelected,
+                            onClick = { onStatusFilterChange(code) },
+                            label = { Text(label, fontSize = 12.sp, fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal) },
+                            colors = FilterChipDefaults.filterChipColors(
+                                selectedContainerColor = MaterialTheme.colorScheme.primary,
+                                selectedLabelColor = MaterialTheme.colorScheme.onPrimary
+                            ),
+                            modifier = Modifier.height(32.dp)
+                        )
+                    }
+                }
+                
+                // Secondary Filters Collapsible Drawer
+                Card(
+                    shape = RoundedCornerShape(16.dp),
+                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
+                    border = androidx.compose.foundation.BorderStroke(1.dp, extended.line),
+                    modifier = Modifier
+                        .fillMaxWidth()
+                        .padding(horizontal = 16.dp, vertical = 6.dp)
+                ) {
+                    Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
+                        Text(
+                            text = "Detailed Filters",
+                            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold, color = extended.muted)
+                        )
+                        
+                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
+                            // Area Filter Dropdown
+                            Box(modifier = Modifier.weight(1f)) {
+                                OutlinedButton(
+                                    onClick = { areaMenuExpanded = true },
+                                    shape = RoundedCornerShape(10.dp),
+                                    modifier = Modifier.fillMaxWidth().height(36.dp)
+                                ) {
+                                    val areaName = areas.find { it.id == areaFilter }?.name ?: if (areaFilter == "all") "All Areas" else areaFilter
+                                    Text(areaName, fontSize = 11.sp, maxLines = 1)
+                                }
+                                DropdownMenu(expanded = areaMenuExpanded, onDismissRequest = { areaMenuExpanded = false }) {
+                                    DropdownMenuItem(text = { Text("All Areas") }, onClick = { onAreaFilterChange("all"); areaMenuExpanded = false })
+                                    areas.forEach { a ->
+                                        DropdownMenuItem(text = { Text(a.name) }, onClick = { onAreaFilterChange(a.id); areaMenuExpanded = false })
+                                    }
+                                }
+                            }
+                            
+                            // Priority Filter Dropdown
+                            Box(modifier = Modifier.weight(1f)) {
+                                OutlinedButton(
+                                    onClick = { priorityMenuExpanded = true },
+                                    shape = RoundedCornerShape(10.dp),
+                                    modifier = Modifier.fillMaxWidth().height(36.dp)
+                                ) {
+                                    Text(if (priorityFilter == "all") "All Priorities" else priorityFilter, fontSize = 11.sp, maxLines = 1)
+                                }
+                                DropdownMenu(expanded = priorityMenuExpanded, onDismissRequest = { priorityMenuExpanded = false }) {
+                                    listOf("all" to "All Priorities", "Low" to "Low", "Medium" to "Medium", "High" to "High").forEach { (code, lbl) ->
+                                        DropdownMenuItem(text = { Text(lbl) }, onClick = { onPriorityFilterChange(code); priorityMenuExpanded = false })
+                                    }
+                                }
+                            }
+                        }
+                        
+                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
+                            // Date Filter Dropdown
+                            var dateMenuOpen by remember { mutableStateOf(false) }
+                            Box(modifier = Modifier.weight(1f)) {
+                                OutlinedButton(
+                                    onClick = { dateMenuOpen = true },
+                                    shape = RoundedCornerShape(10.dp),
+                                    modifier = Modifier.fillMaxWidth().height(36.dp)
+                                ) {
+                                    val label = when (dateFilter) {
+                                        "today" -> "Today"
+                                        "upcoming" -> "Upcoming"
+                                        "overdue" -> "Overdue"
+                                        else -> "All Dates"
+                                    }
+                                    Text(label, fontSize = 11.sp, maxLines = 1)
+                                }
+                                DropdownMenu(expanded = dateMenuOpen, onDismissRequest = { dateMenuOpen = false }) {
+                                    listOf(
+                                        "all" to "All Dates",
+                                        "today" to "Today",
+                                        "upcoming" to "Upcoming",
+                                        "overdue" to "Overdue"
+                                    ).forEach { (code, lbl) ->
+                                        DropdownMenuItem(text = { Text(lbl) }, onClick = { onDateFilterChange(code); dateMenuOpen = false })
+                                    }
+                                }
+                            }
+                        }
+                        
+                        // Reset Filters Button
+                        if (statusFilter != "all" || areaFilter != "all" || priorityFilter != "all" || dateFilter != "all" || searchQuery.isNotBlank()) {
+                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
+                                Button(
+                                    onClick = {
+                                        onSearchChange("")
+                                        onStatusFilterChange("all")
+                                        onAreaFilterChange("all")
+                                        onPriorityFilterChange("all")
+                                        onDateFilterChange("all")
+                                    },
+                                    shape = RoundedCornerShape(8.dp),
+                                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 2.dp),
+                                    modifier = Modifier.height(28.dp)
+                                ) {
+                                    Text("Reset All Filters", fontSize = 11.sp)
+                                }
+                            }
+                        }
+                    }
+                }
             }
         }
 
INNER_EOF
patch -p0 < /tmp/task_screen_patch.txt
