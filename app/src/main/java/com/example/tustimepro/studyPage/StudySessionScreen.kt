package com.example.tustimepro.studyPage

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import com.example.tustimepro.authScreens.AuthViewModel
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
//noinspection UsingMaterialAndMaterial3Libraries
import androidx.compose.material.DropdownMenu
//noinspection UsingMaterialAndMaterial3Libraries
import androidx.compose.material.DropdownMenuItem
//noinspection UsingMaterialAndMaterial3Libraries
import androidx.compose.material.Text
//noinspection UsingMaterialAndMaterial3Libraries
import androidx.compose.material.TextField
import androidx.compose.ui.Modifier
//noinspection UsingMaterialAndMaterial3Libraries
import androidx.compose.material.Button
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
//noinspection UsingMaterialAndMaterial3Libraries,UsingMaterialAndMaterial3Libraries
import androidx.compose.material.MaterialTheme
//noinspection UsingMaterialAndMaterial3Libraries
//noinspection UsingMaterialAndMaterial3Libraries
import androidx.compose.material.TextButton
import androidx.compose.ui.Alignment
import androidx.navigation.NavController
import com.example.tustimepro.models.StudySession
@Composable
fun StudySessionScreen(
    navController: NavController,
    authViewModel: AuthViewModel
) {
    val modules = listOf(
        "Entrepreneurship",
        "Final Year Project",
        "Secure Public Cloud Services",
        "Web Analytics"
    )

    var title by remember { mutableStateOf("") }
    var date by remember { mutableStateOf("") }
    var duration by remember { mutableStateOf("") }
    var goals by remember { mutableStateOf("") }
    var selectedModule by remember { mutableStateOf(modules[0]) }
    var errorMessage by remember { mutableStateOf("") }

    Column(
        modifier = Modifier
            .padding(16.dp)
            .fillMaxSize(),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text("Create Study Session", style = MaterialTheme.typography.h5)

        TextField(value = title, onValueChange = { title = it }, label = { Text("Title") })
        TextField(value = date, onValueChange = { date = it }, label = { Text("Date") })
        TextField(value = duration, onValueChange = { duration = it }, label = { Text("Duration") })
        TextField(value = goals, onValueChange = { goals = it }, label = { Text("Goals") })

        Text("Select Module:")
        var expanded by remember { mutableStateOf(false) }
        Box {
            Text(selectedModule, modifier = Modifier.clickable { expanded = true })
            DropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }) {
                modules.forEach { module ->
                    DropdownMenuItem(onClick = {
                        selectedModule = module
                        expanded = false
                    }) {
                        Text(module)
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))


        Button(onClick = {
            if (title.isNotBlank() && date.isNotBlank() && duration.isNotBlank() && goals.isNotBlank()) {
                authViewModel.addStudySession(
                    title = title,
                    date = date,
                    duration = duration,
                    goals = goals,
                    module = selectedModule,
                    onSuccess = {
                        navController.popBackStack("home", inclusive = false)
                    },
                    onFailure = { exception ->
                        errorMessage = exception.message ?: "Failed to save session"
                    }
                )
            } else {
                errorMessage = "Please fill all fields!"
            }
        }) {
            Text("Save Study Session")
        }


        if (errorMessage.isNotEmpty()) {
            Text("Error: $errorMessage", color = Color.Red)
        }


        TextButton(onClick = { navController.popBackStack() }) {
            Text("Back to Home")
        }
    }
}
