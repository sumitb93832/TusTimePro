package com.example.tustimepro.navigation

import android.app.Application
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.livedata.observeAsState
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.example.tustimepro.authScreens.AuthState
import com.example.tustimepro.authScreens.AuthViewModel
import com.example.tustimepro.authScreens.Login
import com.example.tustimepro.authScreens.Login_RegisterScreen
import com.example.tustimepro.authScreens.Register
import com.example.tustimepro.goalPage.SetGoalsScreen
import com.example.tustimepro.homePage.HomeScreen
import com.example.tustimepro.map.LocationViewModel
import com.example.tustimepro.map.MapScreen
import com.example.tustimepro.studyPage.StudySessionScreen

@Composable
fun NavPage(modifier: Modifier = Modifier, authViewModel: AuthViewModel) {
    val navController = rememberNavController()
    val authState by authViewModel.authState02.observeAsState()


    LaunchedEffect(Unit) {
        authViewModel.checkSignIn(
            signedIn = { println("User is signed in") },
            signedOut = { println("User is signed out") }
        )
    }


    LaunchedEffect(authState) {
        when (authState) {
            is AuthState.SignedIn -> navController.navigate("home") {
                popUpTo("login and Register") { inclusive = true }
            }
            is AuthState.NotSignedIn -> navController.navigate("login and Register") {
                popUpTo("home") { inclusive = true }
            }
            else -> {}
        }
    }


    NavHost(
        navController = navController,
        startDestination = "login and Register",
        modifier = modifier
    ) {

        composable("login and Register") {
            Login_RegisterScreen(navController = navController, authViewModel = authViewModel)
        }

        composable("login") {
            Login(navController = navController, authViewModel = authViewModel)
        }


        composable("register") {
            Register(navController = navController, authViewModel = authViewModel)
        }


        composable("home") {
            HomeScreen(navController = navController, authViewModel = authViewModel)
        }


        composable("studySession") {
            StudySessionScreen(navController = navController, authViewModel = authViewModel)
        }


        composable("setGoal") {
            SetGoalsScreen(navController = navController, authViewModel = authViewModel)
       }

        composable(route = "map") {
            val locationViewModel = LocationViewModel(application = LocalContext.current.applicationContext as Application)
            MapScreen(navController = navController, locationViewModel = locationViewModel)
        }



    }
}
