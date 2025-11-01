package com.example.appletracker

import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.time.temporal.ChronoUnit

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ToDoScreen() {
    val todoList = TreeRepository.todoListState
    var showAddDialog by remember { mutableStateOf(false) }
    var filterCategory by remember { mutableStateOf<TaskCategory?>(null) }
    var showCompleted by remember { mutableStateOf(true) }

    val activeTasks = todoList.filter { !it.isCompleted }
    val completedTasks = todoList.filter { it.isCompleted }
    val displayTasks = if (showCompleted) todoList else activeTasks
    val filteredTasks = if (filterCategory != null) {
        displayTasks.filter { it.category == filterCategory }
    } else {
        displayTasks
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text("Task Schedule", fontWeight = FontWeight.Bold)
                        Text(
                            "${activeTasks.size} active • ${completedTasks.size} completed",
                            fontSize = 12.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                },
                actions = {
                    IconButton(onClick = { showCompleted = !showCompleted }) {
                        Icon(
                            if (showCompleted) Icons.Default.VisibilityOff else Icons.Default.Visibility,
                            contentDescription = "Toggle completed"
                        )
                    }
                }
            )
        },
        floatingActionButton = {
            ExtendedFloatingActionButton(
                onClick = { showAddDialog = true },
                icon = { Icon(Icons.Default.Add, contentDescription = null) },
                text = { Text("New Task") },
                containerColor = Color(0xFF4CAF50)
            )
        }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
        ) {
            // Progress indicator
            TaskProgressCard(
                completed = completedTasks.size,
                total = todoList.size
            )

            // Category filter chips
            LazyRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp)
            ) {
                item {
                    FilterChip(
                        selected = filterCategory == null,
                        onClick = { filterCategory = null },
                        label = { Text("All") }
                    )
                }
                TaskCategory.values().forEach { category ->
                    item {
                        FilterChip(
                            selected = filterCategory == category,
                            onClick = {
                                filterCategory = if (filterCategory == category) null else category
                            },
                            label = { Text(category.name.lowercase().capitalize()) }
                        )
                    }
                }
            }

            // Task list
            if (filteredTasks.isEmpty()) {
                EmptyTasksMessage()
            } else {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(horizontal = 16.dp, bottom = 80.dp, top = 8.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    items(filteredTasks.sortedBy { it.dueDate }, key = { it.id }) { task ->
                        EnhancedToDoCard(
                            item = task,
                            onToggle = { TreeRepository.toggleTodoCompletion(task.id) }
                        )
                    }
                }
            }
        }
    }

    if (showAddDialog) {
        AddTaskDialog(
            onDismiss = { showAddDialog = false },
            onAdd = { task, date, desc, priority, category ->
                TreeRepository.addTask(task, date, desc, priority, category)
                showAddDialog = false
            }
        )
    }
}

@Composable
fun TaskProgressCard(completed: Int, total: Int) {
    val progress = if (total > 0) completed.toFloat() / total else 0f
    val animatedProgress by animateFloatAsState(
        targetValue = progress,
        animationSpec = tween(1000)
    )

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(16.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.primaryContainer
        )
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    "Overall Progress",
                    fontWeight = FontWeight.Bold,
                    fontSize = 16.sp
                )
                Text(
                    "${(animatedProgress * 100).toInt()}%",
                    fontWeight = FontWeight.Bold,
                    fontSize = 20.sp,
                    color = Color(0xFF4CAF50)
                )
            }
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                "No tasks match your current filter",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }

    @OptIn(ExperimentalMaterial3Api::class)
    @Composable
    fun AddTaskDialog(
        onDismiss: () -> Unit,
        onAdd: (String, LocalDate, String, Priority, TaskCategory) -> Unit
    ) {
        var taskName by remember { mutableStateOf("") }
        var description by remember { mutableStateOf("") }
        var dueDate by remember { mutableStateOf(LocalDate.now().plusDays(7)) }
        var selectedPriority by remember { mutableStateOf(Priority.MEDIUM) }
        var selectedCategory by remember { mutableStateOf(TaskCategory.GENERAL) }

        AlertDialog(
            onDismissRequest = onDismiss,
            title = { Text("New Task", fontWeight = FontWeight.Bold) },
            text = {
                LazyColumn(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    item {
                        OutlinedTextField(
                            value = taskName,
                            onValueChange = { taskName = it },
                            label = { Text("Task Name") },
                            placeholder = { Text("e.g., Water the tree") },
                            modifier = Modifier.fillMaxWidth(),
                            singleLine = true
                        )
                    }

                    item {
                        OutlinedTextField(
                            value = description,
                            onValueChange = { description = it },
                            label = { Text("Description") },
                            placeholder = { Text("Add details...") },
                            modifier = Modifier.fillMaxWidth(),
                            minLines = 3,
                            maxLines = 5
                        )
                    }

                    item {
                        Text(
                            "Priority",
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.Bold
                        )
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Priority.values().forEach { priority ->
                                FilterChip(
                                    selected = selectedPriority == priority,
                                    onClick = { selectedPriority = priority },
                                    label = { Text(priority.name, fontSize = 12.sp) },
                                    modifier = Modifier.weight(1f)
                                )
                            }
                        }
                    }

                    item {
                        Text(
                            "Category",
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.Bold
                        )
                        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                FilterChip(
                                    selected = selectedCategory == TaskCategory.WATERING,
                                    onClick = { selectedCategory = TaskCategory.WATERING },
                                    label = { Text("Watering", fontSize = 11.sp) },
                                    modifier = Modifier.weight(1f)
                                )
                                FilterChip(
                                    selected = selectedCategory == TaskCategory.FERTILIZING,
                                    onClick = { selectedCategory = TaskCategory.FERTILIZING },
                                    label = { Text("Fertilizing", fontSize = 11.sp) },
                                    modifier = Modifier.weight(1f)
                                )
                            }
                            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                FilterChip(
                                    selected = selectedCategory == TaskCategory.PRUNING,
                                    onClick = { selectedCategory = TaskCategory.PRUNING },
                                    label = { Text("Pruning", fontSize = 11.sp) },
                                    modifier = Modifier.weight(1f)
                                )
                                FilterChip(
                                    selected = selectedCategory == TaskCategory.PEST_CONTROL,
                                    onClick = { selectedCategory = TaskCategory.PEST_CONTROL },
                                    label = { Text("Pest Control", fontSize = 11.sp) },
                                    modifier = Modifier.weight(1f)
                                )
                            }
                            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                FilterChip(
                                    selected = selectedCategory == TaskCategory.TRANSPLANTING,
                                    onClick = { selectedCategory = TaskCategory.TRANSPLANTING },
                                    label = { Text("Transplanting", fontSize = 11.sp) },
                                    modifier = Modifier.weight(1f)
                                )
                                FilterChip(
                                    selected = selectedCategory == TaskCategory.GENERAL,
                                    onClick = { selectedCategory = TaskCategory.GENERAL },
                                    label = { Text("General", fontSize = 11.sp) },
                                    modifier = Modifier.weight(1f)
                                )
                            }
                        }
                    }

                    item {
                        OutlinedCard(
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(16.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text("Due Date", fontWeight = FontWeight.Medium)
                                Text(
                                    dueDate.format(DateTimeFormatter.ofPattern("MMM dd, yyyy")),
                                    color = Color(0xFF4CAF50),
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        onAdd(taskName, dueDate, description, selectedPriority, selectedCategory)
                    },
                    enabled = taskName.isNotBlank()
                ) {
                    Text("Add Task")
                }
            },
            dismissButton = {
                TextButton(onClick = onDismiss) {
                    Text("Cancel")
                }
            }
        )
    }(modifier = Modifier.height(12.dp))
    LinearProgressIndicator(
        progress = animatedProgress,
        modifier = Modifier
            .fillMaxWidth()
            .height(8.dp)
            .clip(RoundedCornerShape(4.dp)),
        color = Color(0xFF4CAF50),
        trackColor = MaterialTheme.colorScheme.surfaceVariant
    )
    Spacer(modifier = Modifier.height(8.dp))
    Text(
        "$completed of $total tasks completed",
        fontSize = 13.sp,
        color = MaterialTheme.colorScheme.onSurfaceVariant
    )
}
}
}

@Composable
fun EnhancedToDoCard(item: ToDoItem, onToggle: () -> Unit) {
    var expanded by remember { mutableStateOf(false) }
    val daysUntilDue = ChronoUnit.DAYS.between(LocalDate.now(), item.dueDate)
    val isOverdue = daysUntilDue < 0 && !item.isCompleted
    val isDueSoon = daysUntilDue in 0..3 && !item.isCompleted

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .animateContentSize(animationSpec = tween(300)),
        colors = CardDefaults.cardColors(
            containerColor = when {
                item.isCompleted -> MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)
                isOverdue -> Color(0xFFFFF3F3)
                isDueSoon -> Color(0xFFFFF8E1)
                else -> MaterialTheme.colorScheme.surface
            }
        )
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { expanded = !expanded },
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Completion checkbox
                Box(
                    modifier = Modifier
                        .size(32.dp)
                        .clip(CircleShape)
                        .background(
                            when {
                                item.isCompleted -> Color(0xFF4CAF50)
                                else -> when (item.priority) {
                                    Priority.URGENT -> Color(0xFFF44336).copy(alpha = 0.15f)
                                    Priority.HIGH -> Color(0xFFFF9800).copy(alpha = 0.15f)
                                    Priority.MEDIUM -> Color(0xFF2196F3).copy(alpha = 0.15f)
                                    Priority.LOW -> Color.Gray.copy(alpha = 0.15f)
                                }
                            }
                        )
                        .clickable(onClick = onToggle),
                    contentAlignment = Alignment.Center
                ) {
                    if (item.isCompleted) {
                        Icon(
                            Icons.Default.Check,
                            contentDescription = "Completed",
                            tint = Color.White,
                            modifier = Modifier.size(20.dp)
                        )
                    } else {
                        Box(
                            modifier = Modifier
                                .size(20.dp)
                                .clip(CircleShape)
                                .background(
                                    when (item.priority) {
                                        Priority.URGENT -> Color(0xFFF44336)
                                        Priority.HIGH -> Color(0xFFFF9800)
                                        Priority.MEDIUM -> Color(0xFF2196F3)
                                        Priority.LOW -> Color.Gray
                                    }
                                )
                        )
                    }
                }

                Spacer(modifier = Modifier.width(12.dp))

                // Task details
                Column(modifier = Modifier.weight(1f)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            item.task,
                            fontWeight = FontWeight.Bold,
                            fontSize = 15.sp,
                            textDecoration = if (item.isCompleted) TextDecoration.LineThrough else null,
                            color = if (item.isCompleted)
                                MaterialTheme.colorScheme.onSurfaceVariant
                            else
                                MaterialTheme.colorScheme.onSurface
                        )
                        if (item.reminderEnabled) {
                            Spacer(modifier = Modifier.width(6.dp))
                            Icon(
                                Icons.Default.Notifications,
                                contentDescription = "Reminder set",
                                modifier = Modifier.size(14.dp),
                                tint = Color(0xFFFF9800)
                            )
                        }
                    }
                    Spacer(modifier = Modifier.height(4.dp))
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            when (item.category) {
                                TaskCategory.WATERING -> Icons.Default.WaterDrop
                                TaskCategory.FERTILIZING -> Icons.Default.Grass
                                TaskCategory.PRUNING -> Icons.Default.ContentCut
                                TaskCategory.PEST_CONTROL -> Icons.Default.BugReport
                                TaskCategory.TRANSPLANTING -> Icons.Default.Agriculture
                                else -> Icons.Default.CheckCircle
                            },
                            contentDescription = null,
                            modifier = Modifier.size(14.dp),
                            tint = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            item.category.name.lowercase().capitalize(),
                            fontSize = 12.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            "•",
                            fontSize = 12.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            when {
                                item.dueDate == LocalDate.now() -> "Due today"
                                daysUntilDue < 0 -> "Overdue by ${-daysUntilDue} days"
                                daysUntilDue == 1L -> "Due tomorrow"
                                daysUntilDue < 7 -> "Due in $daysUntilDue days"
                                else -> item.dueDate.format(DateTimeFormatter.ofPattern("MMM dd"))
                            },
                            fontSize = 12.sp,
                            color = when {
                                isOverdue -> Color(0xFFF44336)
                                isDueSoon -> Color(0xFFFF9800)
                                else -> MaterialTheme.colorScheme.onSurfaceVariant
                            },
                            fontWeight = if (isOverdue || isDueSoon) FontWeight.Bold else FontWeight.Normal
                        )
                    }
                }

                // Expand icon
                Icon(
                    Icons.Default.ChevronRight,
                    contentDescription = if (expanded) "Collapse" else "Expand",
                    modifier = Modifier.rotate(if (expanded) 90f else 0f)
                )
            }

            // Expanded content
            AnimatedVisibility(visible = expanded) {
                Column(modifier = Modifier.padding(top = 12.dp)) {
                    Divider()
                    Spacer(modifier = Modifier.height(12.dp))
                    Text(
                        "Details",
                        fontWeight = FontWeight.Bold,
                        fontSize = 13.sp
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        item.description,
                        fontSize = 14.sp,
                        lineHeight = 20.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )

                    Spacer(modifier = Modifier.height(12.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        AssistChip(
                            onClick = { },
                            label = {
                                Text(
                                    item.priority.name,
                                    fontSize = 11.sp
                                )
                            },
                            leadingIcon = {
                                Icon(
                                    Icons.Default.Flag,
                                    contentDescription = null,
                                    modifier = Modifier.size(14.dp)
                                )
                            },
                            colors = AssistChipDefaults.assistChipColors(
                                containerColor = when (item.priority) {
                                    Priority.URGENT -> Color(0xFFF44336).copy(alpha = 0.15f)
                                    Priority.HIGH -> Color(0xFFFF9800).copy(alpha = 0.15f)
                                    Priority.MEDIUM -> Color(0xFF2196F3).copy(alpha = 0.15f)
                                    Priority.LOW -> Color.Gray.copy(alpha = 0.15f)
                                }
                            )
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun EmptyTasksMessage() {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(32.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Icon(
            Icons.Default.TaskAlt,
            contentDescription = null,
            modifier = Modifier.size(80.dp),
            tint = MaterialTheme.colorScheme.outline
        )
        Spacer(modifier = Modifier.height(24.dp))
        Text(
            "All caught up!",
            style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.Bold
        )
        Spacer