package com.example.tustimepro.authScreens


import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
//noinspection UsingMaterialAndMaterial3Libraries
import androidx.compose.material.Button
//noinspection UsingMaterialAndMaterial3Libraries,UsingMaterialAndMaterial3Libraries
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
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController

@Composable
fun Login(
    modifier: Modifier = Modifier,
    navController: NavController,
    authViewModel: AuthViewModel
) {
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var errorMessage by remember { mutableStateOf("") }
    val authState by authViewModel.authState02.observeAsState()

    Column(modifier = modifier.padding(16.dp)) {
        Text("Login", style = MaterialTheme.typography.h4)

        TextField(
            value = email,
            onValueChange = { email = it },
            label = { Text("Email") }
        )
        TextField(
            value = password,
            onValueChange = { password = it },
            label = { Text("Password") },
            visualTransformation = PasswordVisualTransformation()
        )

        Button(onClick = {
            authViewModel.login(
                email = email,
                password = password,
                onSuccess = {
                    println("Login successful")
                },
                onFailure = { exception ->
                    errorMessage = exception.message ?: "Login failed"
                }
            )
        }) {
            Text("Login")
        }


        when (authState) {
            is AuthState.Loading -> CircularProgressIndicator()
            is AuthState.SignedIn -> {
                Text("Login Successful!", color = Color.Green)
                LaunchedEffect(Unit) {
                    navController.navigate("home") {
                        popUpTo("login") { inclusive = true }
                    }
                }
            }
            is AuthState.ErrorMessage -> {
                val authErrorMessage = (authState as AuthState.ErrorMessage).message
                Text("Error: $authErrorMessage", color = Color.Red)
            }
            else -> {}
        }


        if (errorMessage.isNotEmpty()) {
            Text("Error: $errorMessage", color = Color.Red)
        }

        TextButton(onClick = {
            navController.navigate("register")
        }) {
            Text(text= "Register Now!!")
        }
    }
}


