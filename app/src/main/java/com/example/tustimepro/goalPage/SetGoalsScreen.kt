package com.example.tustimepro.goalPage

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
//noinspection UsingMaterialAndMaterial3Libraries
import androidx.compose.material.Button
//noinspection UsingMaterialAndMaterial3Libraries
import androidx.compose.material.Card
//noinspection UsingMaterialAndMaterial3Libraries
import androidx.compose.material.Checkbox
//noinspection UsingMaterialAndMaterial3Libraries
import androidx.compose.material.MaterialTheme
//noinspection UsingMaterialAndMaterial3Libraries
import androidx.compose.material.Text
//noinspection UsingMaterialAndMaterial3Libraries
import androidx.compose.material.TextField
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import com.example.tustimepro.authScreens.AuthViewModel
import com.example.tustimepro.models.Goal

@Composable
fun SetGoalsScreen(navController: NavController, authViewModel: AuthViewModel) {
    var title by remember { mutableStateOf("") }
    var description by remember { mutableStateOf("") }
    var errorMessage by remember { mutableStateOf("") }
    var successMessage by remember { mutableStateOf("") }
    var goals by remember { mutableStateOf(listOf<Goal>()) }

    LaunchedEffect(Unit) {
        authViewModel.fetchGoals(
            onSuccess = { fetchedGoals ->
                goals = fetchedGoals
            },
            onFailure = { exception ->
                errorMessage = exception.message ?: "Failed to fetch goals"
            }
        )
    }

    Column(modifier = Modifier
        .fillMaxSize()
        .padding(16.dp)) {

        Text("Set Goals", style = MaterialTheme.typography.h4, modifier = Modifier.padding(bottom = 16.dp))

        // Input Fields
        TextField(
            value = title,
            onValueChange = { title = it },
            label = { Text("Goal Title") },
            modifier = Modifier.fillMaxWidth()
        )
        TextField(
            value = description,
            onValueChange = { description = it },
            label = { Text("Goal Description") },
            modifier = Modifier.fillMaxWidth().padding(top = 8.dp)
        )


        Button(
            onClick = {
                if (title.isNotEmpty() && description.isNotEmpty()) {
                    authViewModel.addGoal(
                        title = title,
                        description = description,
                        onSuccess = {
                            successMessage = "Goal added successfully!"
                            title = ""
                            description = ""
                            authViewModel.fetchGoals(
                                onSuccess = { fetchedGoals -> goals = fetchedGoals },
                                onFailure = { exception ->
                                    errorMessage = exception.message ?: "Failed to fetch updated goals"
                                }
                            )
                        },
                        onFailure = { exception ->
                            errorMessage = exception.message ?: "Error adding goal"
                        }
                    )
                } else {
                    errorMessage = "Please enter both title and description."
                }
            },
            modifier = Modifier.padding(top = 8.dp)
        ) {
            Text("Add Goal")
        }


        if (errorMessage.isNotEmpty()) {
            Text(errorMessage, color = Color.Red, modifier = Modifier.padding(top = 8.dp))
        }
        if (successMessage.isNotEmpty()) {
            Text(successMessage, color = Color.Green, modifier = Modifier.padding(top = 8.dp))
        }

        Spacer(modifier = Modifier.height(16.dp))


        LazyColumn {
            items(goals) { goal ->
                GoalItem(goal = goal, onCheckChanged = { isChecked ->
                    authViewModel.updateGoalStatus(
                        goalId = goal.id,
                        isCompleted = isChecked,
                        onSuccess = {
                            successMessage = "Goal updated successfully!"
                        },
                        onFailure = { exception ->
                            errorMessage = exception.message ?: "Failed to update goal"
                        }
                    )
                })
            }
        }
    }
}
@Composable
fun GoalItem(goal: Goal, onCheckChanged: (Boolean) -> Unit) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(8.dp),
        elevation = 4.dp
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column {
                Text(text = goal.title, style = MaterialTheme.typography.h6)
            }
            Checkbox(
                checked = goal.isCompleted,
                onCheckedChange = onCheckChanged
            )
        }
    }
}




