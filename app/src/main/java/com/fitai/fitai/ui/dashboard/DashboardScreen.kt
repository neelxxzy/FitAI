package com.fitai.fitai.ui.dashboard

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.fitai.fitai.viewmodel.AuthViewModel
import com.fitai.fitai.viewmodel.WorkoutUiState
import com.fitai.fitai.viewmodel.WorkoutViewModel
import java.text.SimpleDateFormat
import java.util.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DashboardScreen(
    onNavigateToWorkouts: () -> Unit,
    onNavigateToAiCoach: () -> Unit,
    onLogout: () -> Unit = {},
    authViewModel: AuthViewModel = viewModel(),
    workoutViewModel: WorkoutViewModel = viewModel()
) {
    val userId = authViewModel.currentUserId
    val uiState by workoutViewModel.uiState.collectAsState()

    // Load workouts when screen opens
    LaunchedEffect(userId) {
        if (userId.isNotEmpty()) workoutViewModel.loadWorkouts(userId)
    }

    // Derived stats from loaded workouts
    val totalWorkouts = if (uiState is WorkoutUiState.Success)
        (uiState as WorkoutUiState.Success).workouts.size else 0
    val totalCalories = if (uiState is WorkoutUiState.Success)
        (uiState as WorkoutUiState.Success).workouts.sumOf { it.calories } else 0
    val totalMinutes = if (uiState is WorkoutUiState.Success)
        (uiState as WorkoutUiState.Success).workouts.sumOf { it.durationMinutes } else 0

    // Today's date greeting
    val greeting = remember {
        val hour = Calendar.getInstance().get(Calendar.HOUR_OF_DAY)
        when {
            hour < 12 -> "Good morning"
            hour < 17 -> "Good afternoon"
            else      -> "Good evening"
        }
    }
    val today = remember {
        SimpleDateFormat("EEEE, d MMMM", Locale.getDefault()).format(Date())
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("FitAI", style = MaterialTheme.typography.titleLarge) },
                actions = {
                    IconButton(onClick = {
                        authViewModel.logout()
                        onLogout()
                    }) {
                        Icon(Icons.Default.Logout, contentDescription = "Log out")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.primary,
                    titleContentColor = MaterialTheme.colorScheme.onPrimary,
                    actionIconContentColor = MaterialTheme.colorScheme.onPrimary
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

            // ── Greeting ─────────────────────────────────────────
            Column {
                Text(
                    text = "$greeting 👋",
                    style = MaterialTheme.typography.headlineMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onBackground
                )
                Text(
                    text = today,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            // ── Stats row ────────────────────────────────────────
            Text(
                text = "Your progress",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold
            )
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                StatCard(
                    modifier = Modifier.weight(1f),
                    icon = Icons.Default.FitnessCenter,
                    value = totalWorkouts.toString(),
                    label = "Workouts",
                    containerColor = MaterialTheme.colorScheme.primaryContainer
                )
                StatCard(
                    modifier = Modifier.weight(1f),
                    icon = Icons.Default.Whatshot,
                    value = totalCalories.toString(),
                    label = "Calories",
                    containerColor = MaterialTheme.colorScheme.secondaryContainer
                )
                StatCard(
                    modifier = Modifier.weight(1f),
                    icon = Icons.Default.Timer,
                    value = "${totalMinutes}m",
                    label = "Minutes",
                    containerColor = MaterialTheme.colorScheme.tertiaryContainer
                )
            }

            Divider(modifier = Modifier.padding(vertical = 4.dp))

            // ── Quick actions ─────────────────────────────────────
            Text(
                text = "Quick actions",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold
            )

            // Workout log card
            ActionCard(
                icon = Icons.Default.FitnessCenter,
                title = "Workout log",
                subtitle = "Log, view and manage your workouts",
                onClick = onNavigateToWorkouts,
                containerColor = MaterialTheme.colorScheme.primaryContainer,
                contentColor = MaterialTheme.colorScheme.onPrimaryContainer
            )

            // AI Coach card
            ActionCard(
                icon = Icons.Default.Psychology,
                title = "AI coach",
                subtitle = "Get personalised fitness advice from Gemini",
                onClick = onNavigateToAiCoach,
                containerColor = MaterialTheme.colorScheme.secondaryContainer,
                contentColor = MaterialTheme.colorScheme.onSecondaryContainer
            )

            // ── Recent workouts preview ───────────────────────────
            if (uiState is WorkoutUiState.Success) {
                val recent = (uiState as WorkoutUiState.Success).workouts.take(3)
                if (recent.isNotEmpty()) {
                    Divider(modifier = Modifier.padding(vertical = 4.dp))
                    Text(
                        text = "Recent workouts",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.SemiBold
                    )
                    recent.forEach { workout ->
                        RecentWorkoutRow(
                            title = workout.title,
                            type = workout.type,
                            duration = "${workout.durationMinutes} min",
                            calories = "${workout.calories} kcal"
                        )
                    }
                    TextButton(
                        onClick = onNavigateToWorkouts,
                        modifier = Modifier.align(Alignment.End)
                    ) {
                        Text("See all workouts")
                        Icon(Icons.Default.ArrowForward, contentDescription = null,
                            modifier = Modifier.size(16.dp).padding(start = 4.dp))
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))
        }
    }
}

// ── Reusable stat card ────────────────────────────────────────────────────────
@Composable
private fun StatCard(
    modifier: Modifier = Modifier,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    value: String,
    label: String,
    containerColor: androidx.compose.ui.graphics.Color
) {
    Card(
        modifier = modifier,
        colors = CardDefaults.cardColors(containerColor = containerColor)
    ) {
        Column(
            modifier = Modifier.padding(12.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Icon(icon, contentDescription = null, modifier = Modifier.size(22.dp))
            Spacer(modifier = Modifier.height(4.dp))
            Text(text = value, style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold)
            Text(text = label, style = MaterialTheme.typography.labelSmall)
        }
    }
}

// ── Reusable action card ──────────────────────────────────────────────────────
@Composable
private fun ActionCard(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    title: String,
    subtitle: String,
    onClick: () -> Unit,
    containerColor: androidx.compose.ui.graphics.Color,
    contentColor: androidx.compose.ui.graphics.Color
) {
    Card(
        onClick = onClick,
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = containerColor)
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Icon(icon, contentDescription = null,
                modifier = Modifier.size(32.dp), tint = contentColor)
            Column(modifier = Modifier.weight(1f)) {
                Text(text = title, style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold, color = contentColor)
                Text(text = subtitle, style = MaterialTheme.typography.bodySmall,
                    color = contentColor.copy(alpha = 0.8f))
            }
            Icon(Icons.Default.ChevronRight, contentDescription = null, tint = contentColor)
        }
    }
}

// ── Recent workout row ────────────────────────────────────────────────────────
@Composable
private fun RecentWorkoutRow(
    title: String,
    type: String,
    duration: String,
    calories: String
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceVariant
        )
    ) {
        Row(
            modifier = Modifier.padding(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(Icons.Default.FitnessCenter, contentDescription = null,
                modifier = Modifier.size(20.dp),
                tint = MaterialTheme.colorScheme.primary)
            Spacer(modifier = Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(text = title, style = MaterialTheme.typography.bodyMedium,
                    fontWeight = FontWeight.Medium)
                Text(text = type, style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            Column(horizontalAlignment = Alignment.End) {
                Text(text = duration, style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant)
                Text(text = calories, style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.primary)
            }
        }
    }
}