package com.example.tustimepro.homePage

import android.util.Log
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
//noinspection UsingMaterialAndMaterial3Libraries
import androidx.compose.material.BottomNavigation
//noinspection UsingMaterialAndMaterial3Libraries
import androidx.compose.material.BottomNavigationItem
//noinspection UsingMaterialAndMaterial3Libraries
import androidx.compose.material.Button
//noinspection UsingMaterialAndMaterial3Libraries
import androidx.compose.material.ButtonDefaults
//noinspection UsingMaterialAndMaterial3Libraries
import androidx.compose.material.Card
//noinspection UsingMaterialAndMaterial3Libraries
import androidx.compose.material.Icon
//noinspection UsingMaterialAndMaterial3Libraries
import androidx.compose.material.IconButton
//noinspection UsingMaterialAndMaterial3Libraries
import androidx.compose.material.MaterialTheme
//noinspection UsingMaterialAndMaterial3Libraries
import androidx.compose.material.Scaffold
//noinspection UsingMaterialAndMaterial3Libraries
import androidx.compose.material.Text
//noinspection UsingMaterialAndMaterial3Libraries
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Map
import androidx.compose.material.icons.filled.Person
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.livedata.observeAsState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import com.example.tustimepro.authScreens.AuthState
import com.example.tustimepro.authScreens.AuthViewModel
import androidx.compose.runtime.remember
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.graphics.Color
import com.example.tustimepro.models.StudySession

@Composable
fun HomeScreen(
    modifier: Modifier = Modifier,
    navController: NavController,
    authViewModel: AuthViewModel
) {
    val authState by authViewModel.authState02.observeAsState()
    var studySessions by remember { mutableStateOf<List<StudySession>>(emptyList()) }
    var errorMessage by remember { mutableStateOf("") }

    LaunchedEffect(Unit) {
        authViewModel.fetchStudySessions(
            onSuccess = { sessions ->
                studySessions = sessions
            },
            onFailure = { exception ->
                errorMessage = exception.message ?: "Failed to fetch study sessions"
            }
        )
    }

    LaunchedEffect(authState) {
        if (authState is AuthState.NotSignedIn) {
            navController.navigate("login") {
                popUpTo("home") { inclusive = true }
            }
        }
    }

    Scaffold(
        bottomBar = {
            BottomNavigation {
                BottomNavigationItem(
                    icon = { Icon(Icons.Default.Home, contentDescription = "Home") },
                    selected = true,
                    onClick = {
                        navController.navigate("home") {
                            popUpTo("home") { inclusive = true }
                        }
                    }
                )
                BottomNavigationItem(
                    icon = { Icon(Icons.Default.Map, contentDescription = "map") },
                    selected = false,
                    onClick = {
                        navController.navigate("map")
                    }
                )
            }
        }
    ) { innerPadding ->
        Box(
            modifier = modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(16.dp),
                verticalArrangement = Arrangement.Top,
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = "TusTimePro - Home",
                    style = MaterialTheme.typography.h4,
                    modifier = Modifier.padding(bottom = 16.dp)
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceEvenly
                ) {
                    CardOne(title = "Study Session", buttonText = "Create") {
                        navController.navigate("studySession")
                    }
                    CardOne(title = "Study Goals", buttonText = "Set") {
                        navController.navigate("setGoal")
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                if (studySessions.isNotEmpty()) {
                    Text(
                        text = "Your Study Sessions:",
                        style = MaterialTheme.typography.h6,
                        modifier = Modifier.padding(bottom = 8.dp)
                    )
                    LazyColumn {
                        items(studySessions) { session ->
                            StudySessionItem(
                                session = session,
                                onDeleteClick = { sessionId ->
                                    authViewModel.deleteStudySession(
                                        sessionId = sessionId,
                                        onSuccess = {
                                            Log.d("DeleteDebug", "Successfully deleted session: $sessionId")
                                            studySessions = studySessions.filter { it.id != sessionId }
                                        },
                                        onFailure = { exception ->
                                            errorMessage = exception.message ?: "Failed to delete session"
                                            Log.e("DeleteDebug", "Error deleting session: $sessionId", exception)
                                        }
                                    )
                                }
                            )
                        }
                    }

                } else if (errorMessage.isNotEmpty()) {
                    Text(
                        text = errorMessage,
                        color = Color.Red,
                        style = MaterialTheme.typography.body1
                    )
                } else {
                    Text(
                        text = "No study sessions found. Start creating!",
                        style = MaterialTheme.typography.body1
                    )
                }

                Spacer(modifier = Modifier.weight(1f))

                Button(
                    onClick = { authViewModel.logout() },
                    modifier = Modifier.align(Alignment.CenterHorizontally)
                ) {
                    Text("Logout")
                }
            }
        }
    }
}

@Composable
fun StudySessionItem(
    session: StudySession,
    onDeleteClick: (String) -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        elevation = 4.dp
    ) {
        Row(
            modifier = Modifier
                .padding(8.dp)
                .fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column {
                Text(text = "Title: ${session.title}")
                Text(text = "Date: ${session.date}")
                Text(text = "Duration: ${session.duration}")
                Text(text = "Goals: ${session.goals}")
                Text(text = "Module: ${session.module}")
            }
            IconButton(onClick = {
                Log.d("DeleteDebug", "Delete button clicked for session ID: ${session.id}")
                onDeleteClick(session.id)
            }) {
                Icon(Icons.Default.Delete, contentDescription = "Delete")
            }
        }
    }
}


@Composable
fun CardOne(title: String, buttonText: String, onClick: () -> Unit) {
    Card(
        modifier = Modifier
            .width(160.dp)
            .height(100.dp)
            .padding(8.dp),
        elevation = 4.dp
    ) {
        Column(
            modifier = Modifier.fillMaxSize(),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.SpaceEvenly
        ) {
            Text(text = title, style = MaterialTheme.typography.h6)
            Button(onClick = onClick) {
                Text(text = buttonText)
            }
        }
    }
}







