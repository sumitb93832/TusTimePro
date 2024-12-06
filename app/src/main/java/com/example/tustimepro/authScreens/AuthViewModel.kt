package com.example.tustimepro.authScreens

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import com.google.firebase.auth.FirebaseAuth

class AuthViewModel : ViewModel() {
    private val auth : FirebaseAuth = FirebaseAuth.getInstance()

    private val authState01 = MutableLiveData<AuthState>()
    val authState02: LiveData<AuthState> = authState01

    init {
        checkSignIn()
    }

    fun checkSignIn() {
        if(auth.currentUser == null) {
            authState01.value = AuthState.NotSignedIn
        }else{
            authState01.value = AuthState.SignedIn
        }
    }

    fun login(email : String,password :String){

        if(email.isEmpty() || password.isEmpty()){
            authState01.value = AuthState.ErrorMessage("Please enter your details")
            return
        }
        authState01.value = AuthState.Loading
        auth.signInWithEmailAndPassword(email,password)
            .addOnCompleteListener{task->
                if(task.isSuccessful){
                    authState01.value = AuthState.SignedIn
                }else{
                    authState01.value = AuthState.ErrorMessage(task.exception?.message?:"You have entered incorrect details. Please try again")
                }
            }
    }

    fun register(firstName : String,surname : String,email : String,password :String,course : String){

        if(firstName.isEmpty() || surname.isEmpty() || email.isEmpty() || password.isEmpty() || course.isEmpty()){
            authState01.value = AuthState.ErrorMessage("Please enter your details")
            return
        }
        authState01.value = AuthState.Loading
        auth.createUserWithEmailAndPassword(email,password)
            .addOnCompleteListener{task->
                if(task.isSuccessful){
                    authState01.value = AuthState.SignedIn
                }else{
                    authState01.value = AuthState.ErrorMessage(task.exception?.message?:"You have entered incorrect details. Please try again")
                }
            }
    }

    fun logout(){
        auth.signOut()
        authState01.value = AuthState.NotSignedIn
    }
}





sealed class AuthState{
    object SignedIn : AuthState()
    object NotSignedIn : AuthState()
    object Loading : AuthState()
    data class ErrorMessage(val message : String) : AuthState()


}