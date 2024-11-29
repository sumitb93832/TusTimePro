package com.example.tustimepro.navigation

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.example.tustimepro.authScreens.AuthViewModel
import com.example.tustimepro.authScreens.Login
import com.example.tustimepro.authScreens.Login_RegisterScreen
import com.example.tustimepro.authScreens.Register
import com.example.tustimepro.homePage.HomeScreen

@Composable
fun NavPage(modifier: Modifier = Modifier,authViewModel: AuthViewModel) {
    val navController = rememberNavController()

    NavHost(navController = navController, startDestination = "login and Register", builder ={
        composable("login and Register"){
           Login_RegisterScreen(modifier,navController, authViewModel)
        }
        composable("login"){
            Login(modifier,navController, authViewModel)
        }
        composable("register"){
            Register(modifier,navController, authViewModel)
        }
        composable("home"){
            HomeScreen(modifier,navController, authViewModel)
        }
    })
}