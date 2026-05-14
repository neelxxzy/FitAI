package com.fitai.fitai.ui.workout

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.fitai.fitai.data.model.Workout
import com.fitai.fitai.viewmodel.AuthViewModel
import com.fitai.fitai.viewmodel.WorkoutViewModel
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddWorkoutScreen(
    onSaved: () -> Unit,
    onNavigateBack: () -> Unit,
    existingWorkout: Workout? = null,       // null = create, non-null = edit
    workoutViewModel: WorkoutViewModel = viewModel(),
    authViewModel: AuthViewModel = viewModel()
) {
    val isEditing = existingWorkout != null
    val userId = authViewModel.currentUserId

    // Form state — pre-fill if editing
    var title by remember { mutableStateOf(existingWorkout?.title ?: "") }
    var selectedType by remember { mutableStateOf(existingWorkout?.type ?: "Strength") }
    var duration by remember { mutableStateOf(existingWorkout?.durationMinutes?.toString() ?: "") }
    var calories by remember { mutableStateOf(existingWorkout?.calories?.toString() ?: "") }
    var notes by remember { mutableStateOf(existingWorkout?.notes ?: "") }
    var typeMenuExpanded by remember { mutableStateOf(false) }

    // Validation errors
    var titleError by remember { mutableStateOf("") }
    var durationError by remember { mutableStateOf("") }
    var caloriesError by remember { mutableStateOf("") }

    val workoutTypes = listOf("Strength", "Cardio", "Flexibility", "HIIT", "Sports", "Other")

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(if (isEditing) "Edit workout" else "Log workout")
                },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Back")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.primary,
                    titleContentColor = MaterialTheme.colorScheme.onPrimary,
                    navigationIconContentColor = MaterialTheme.colorScheme.onPrimary
                )
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {

            Text(
                text = if (isEditing) "Update your workout details"
                       else "What did you work on today?",
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            // ── Workout title ─────────────────────────────────────
            OutlinedTextField(
                value = title,
                onValueChange = { title = it; titleError = "" },
                label = { Text("Workout title") },
                placeholder = { Text("e.g. Chest day, Morning run") },
                leadingIcon = { Icon(Icons.Default.FitnessCenter, contentDescription = null) },
                isError = titleError.isNotEmpty(),
                supportingText = { if (titleError.isNotEmpty()) Text(titleError) },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )

            // ── Workout type dropdown ─────────────────────────────
            ExposedDropdownMenuBox(
                expanded = typeMenuExpanded,
                onExpandedChange = { typeMenuExpanded = it }
            ) {
                OutlinedTextField(
                    value = selectedType,
                    onValueChange = {},
                    readOnly = true,
                    label = { Text("Workout type") },
                    leadingIcon = { Icon(Icons.Default.Category, contentDescription = null) },
                    trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = typeMenuExpanded) },
                    modifier = Modifier.fillMaxWidth().menuAnchor()
                )
                ExposedDropdownMenu(
                    expanded = typeMenuExpanded,
                    onDismissRequest = { typeMenuExpanded = false }
                ) {
                    workoutTypes.forEach { type ->
                        DropdownMenuItem(
                            text = { Text(type) },
                            onClick = { selectedType = type; typeMenuExpanded = false },
                            leadingIcon = {
                                Icon(
                                    imageVector = when (type) {
                                        "Cardio" -> Icons.Default.DirectionsRun
                                        "Flexibility" -> Icons.Default.SelfImprovement
                                        else -> Icons.Default.FitnessCenter
                                    },
                                    contentDescription = null
                                )
                            }
                        )
                    }
                }
            }

            // ── Duration + Calories row ───────────────────────────
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                OutlinedTextField(
                    value = duration,
                    onValueChange = { duration = it; durationError = "" },
                    label = { Text("Duration (min)") },
                    leadingIcon = { Icon(Icons.Default.Timer, contentDescription = null) },
                    isError = durationError.isNotEmpty(),
                    supportingText = { if (durationError.isNotEmpty()) Text(durationError) },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true,
                    modifier = Modifier.weight(1f)
                )
                OutlinedTextField(
                    value = calories,
                    onValueChange = { calories = it; caloriesError = "" },
                    label = { Text("Calories") },
                    leadingIcon = { Icon(Icons.Default.Whatshot, contentDescription = null) },
                    isError = caloriesError.isNotEmpty(),
                    supportingText = { if (caloriesError.isNotEmpty()) Text(caloriesError) },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true,
                    modifier = Modifier.weight(1f)
                )
            }

            // ── Notes ─────────────────────────────────────────────
            OutlinedTextField(
                value = notes,
                onValueChange = { notes = it },
                label = { Text("Notes (optional)") },
                placeholder = { Text("e.g. PRs, how you felt, exercises done") },
                leadingIcon = { Icon(Icons.Default.Notes, contentDescription = null) },
                minLines = 3,
                maxLines = 5,
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(modifier = Modifier.height(8.dp))

            // ── Save button ───────────────────────────────────────
            Button(
                onClick = {
                    // Validate inputs
                    var valid = true
                    if (title.isBlank()) { titleError = "Title is required"; valid = false }
                    if (duration.isBlank()) { durationError = "Required"; valid = false }
                    else if (duration.toIntOrNull() == null || duration.toInt() <= 0) {
                        durationError = "Enter a valid number"; valid = false
                    }
                    if (calories.isBlank()) { caloriesError = "Required"; valid = false }
                    else if (calories.toIntOrNull() == null || calories.toInt() < 0) {
                        caloriesError = "Enter a valid number"; valid = false
                    }

                    if (valid) {
                        if (isEditing && existingWorkout != null) {
                            // UPDATE existing workout
                            workoutViewModel.updateWorkout(
                                existingWorkout.copy(
                                    title = title.trim(),
                                    type = selectedType,
                                    durationMinutes = duration.toInt(),
                                    calories = calories.toInt(),
                                    notes = notes.trim()
                                )
                            )
                        } else {
                            // CREATE new workout
                            workoutViewModel.addWorkout(
                                userId = userId,
                                title = title.trim(),
                                type = selectedType,
                                durationMinutes = duration.toInt(),
                                calories = calories.toInt(),
                                notes = notes.trim()
                            )
                        }
                        onSaved()
                    }
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp)
            ) {
                Icon(
                    imageVector = if (isEditing) Icons.Default.Save else Icons.Default.Add,
                    contentDescription = null
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = if (isEditing) "Save changes" else "Log workout",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold
                )
            }

            // Cancel button
            OutlinedButton(
                onClick = onNavigateBack,
                modifier = Modifier.fillMaxWidth().height(52.dp)
            ) {
                Text("Cancel")
            }

            Spacer(modifier = Modifier.height(16.dp))
        }
    }
}
