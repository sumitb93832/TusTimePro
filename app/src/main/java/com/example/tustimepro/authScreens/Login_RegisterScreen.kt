package com.example.tustimepro.authScreens

import androidx.compose.foundation.Image
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
//noinspection UsingMaterialAndMaterial3Libraries
import androidx.compose.material.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import com.example.tustimepro.R

@Composable
fun Login_RegisterScreen(modifier: Modifier = Modifier, navController: NavController, authViewModel: AuthViewModel) {

        Box(
            modifier = modifier
                .fillMaxSize(),
            contentAlignment = Alignment.Center
        ) {
            Image(
                painter = painterResource(id = R.drawable.frame_1),
                contentDescription = "Tus Logo",
                contentScale = ContentScale.FillBounds,
                modifier = Modifier.fillMaxSize()
            )

            Column(
                modifier = Modifier
                    .fillMaxSize(),
                verticalArrangement = Arrangement.Center,
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Spacer(modifier = Modifier.weight(1f))

               Button(onClick = {
                    navController.navigate("login")
               }) {
                   Text(text= "Login")
               }

                Spacer(modifier = Modifier.height(16.dp))

                Button(onClick = {
                    navController.navigate("register")
                }) {
                    Text(text= "register")
                }

                Spacer(modifier = Modifier.weight(1f))
            }
        }
    }



