package com.example.tustimepro.authScreens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
//noinspection UsingMaterialAndMaterial3Libraries
import androidx.compose.material.Button
//noinspection UsingMaterialAndMaterial3Libraries
import androidx.compose.material.CircularProgressIndicator
//noinspection UsingMaterialAndMaterial3Libraries
import androidx.compose.material.MaterialTheme
//noinspection UsingMaterialAndMaterial3Libraries
//noinspection UsingMaterialAndMaterial3Libraries
import androidx.compose.material.Text
//noinspection UsingMaterialAndMaterial3Libraries
import androidx.compose.material.TextButton
//noinspection UsingMaterialAndMaterial3Libraries
import androidx.compose.material.TextField
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.livedata.observeAsState
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController

@Composable
fun Register(
    modifier: Modifier = Modifier,
    navController: NavController,
    authViewModel: AuthViewModel
) {
    val authState by authViewModel.authState02.observeAsState()

    var firstName by remember { mutableStateOf("") }
    var surname by remember { mutableStateOf("") }
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var course by remember { mutableStateOf("") }
    var errorMessage by remember { mutableStateOf("") }

    Column(
        modifier = modifier
            .padding(16.dp)
            .fillMaxSize(),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text("Register", style = MaterialTheme.typography.h4)

        TextField(value = firstName, onValueChange = { firstName = it }, label = { Text("First Name") })
        TextField(value = surname, onValueChange = { surname = it }, label = { Text("Surname") })
        TextField(value = email, onValueChange = { email = it }, label = { Text("Email") })
        TextField(
            value = password,
            onValueChange = { password = it },
            label = { Text("Password") },
            visualTransformation = PasswordVisualTransformation()
        )
        TextField(value = course, onValueChange = { course = it }, label = { Text("Course") })

        Spacer(modifier = Modifier.height(8.dp))
        Button(
            onClick = {

                if (firstName.isBlank() || surname.isBlank() || email.isBlank() || password.isBlank() || course.isBlank()) {
                    errorMessage = "Please fill in all fields!"
                } else {
                    errorMessage = ""
                    authViewModel.register(
                        firstName = firstName,
                        surname = surname,
                        email = email,
                        password = password,
                        course = course,
                        onSuccess = {
                            navController.navigate("home") {
                                popUpTo("register") { inclusive = true }
                            }
                        },
                        onFailure = { exception ->
                            errorMessage = exception.message ?: "Registration failed"
                        }
                    )
                }
            },
            enabled = authState !is AuthState.Loading
        ) {
            if (authState is AuthState.Loading) {
                CircularProgressIndicator(color = Color.White, strokeWidth = 2.dp, modifier = Modifier.size(18.dp))
            } else {
                Text("Register")
            }
        }


        if (errorMessage.isNotEmpty()) {
            Text("Error: $errorMessage", color = Color.Red)
        }


        when (authState) {
            is AuthState.Loading -> CircularProgressIndicator()
            is AuthState.SignedIn -> {
                Text("Registration Successful!", color = Color.Green)
                LaunchedEffect(Unit) {

                    navController.navigate("home") {
                        popUpTo("register") { inclusive = true }
                    }
                }
            }
            is AuthState.ErrorMessage -> {
                val authErrorMessage = (authState as AuthState.ErrorMessage).message
                Text("Error: $authErrorMessage", color = Color.Red)
            }
            else -> {}
        }
        TextButton(onClick = {
            navController.navigate("login")
        }) {
            Text(text= "login")
        }
    }
}

