package com.example.tustimepro.authScreens

import android.util.Log
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.example.tustimepro.models.StudySession
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.WorkManager
import androidx.work.Data
import com.example.tustimepro.models.Goal
import com.example.tustimepro.notification.StudySessionWorker
import java.util.concurrent.TimeUnit

class AuthViewModel : ViewModel() {
    private val auth : FirebaseAuth = FirebaseAuth.getInstance()
    private val db = FirebaseFirestore.getInstance()
    private val authState01 = MutableLiveData<AuthState>()
    val authState02: LiveData<AuthState> = authState01

    fun fetchGoals(
        onSuccess: (List<Goal>) -> Unit,
        onFailure: (Exception) -> Unit
    ) {
        val userId = auth.currentUser?.uid
        if (userId != null) {
            db.collection("users")
                .document(userId)
                .collection("goals")
                .get()
                .addOnSuccessListener { documents ->
                    val goals = documents.map { document ->
                        document.toObject(Goal::class.java).copy(id = document.id)
                    }
                    onSuccess(goals)
                }
                .addOnFailureListener { exception ->
                    onFailure(exception)
                }
        } else {
            onFailure(Exception("User is not signed in"))
        }
    }



    fun addGoal(
        title: String,
        description: String,
        onSuccess: () -> Unit,
        onFailure: (Exception) -> Unit
    ) {
        val userId = auth.currentUser?.uid
        if (userId != null) {
            val newGoal = mapOf(
                "title" to title,
                "description" to description,
                "isCompleted" to false
            )


            db.collection("users")
                .document(userId)
                .collection("goals")
                .add(newGoal)
                .addOnSuccessListener {
                    onSuccess()
                }
                .addOnFailureListener { exception ->
                    onFailure(exception)
                }
        } else {
            onFailure(Exception("User is not signed in"))
        }
    }

    fun updateGoalStatus(
        goalId: String,
        isCompleted: Boolean,
        onSuccess: () -> Unit,
        onFailure: (Exception) -> Unit
    ) {
        val userId = auth.currentUser?.uid
        if (userId != null) {
            db.collection("users")
                .document(userId)
                .collection("goals")
                .document(goalId)
                .update("isCompleted", isCompleted)
                .addOnSuccessListener { onSuccess() }
                .addOnFailureListener { exception -> onFailure(exception) }
        } else {
            onFailure(Exception("User is not signed in"))
        }
    }


    fun fetchStudySessions(
        onSuccess: (List<StudySession>) -> Unit,
        onFailure: (Exception) -> Unit
    ) {
        val userId = auth.currentUser?.uid
        if (userId != null) {
            db.collection("users").document(userId).collection("studySessions")
                .get()
                .addOnSuccessListener { documents ->
                    val sessions = documents.map { document ->
                        document.toObject(StudySession::class.java).copy(id = document.id)
                    }
                    onSuccess(sessions)
                }
                .addOnFailureListener { exception ->
                    onFailure(exception)
                }
        } else {
            onFailure(Exception("User is not signed in"))
        }
    }





    fun addStudySession(
        title: String,
        date: String,
        duration: String,
        goals: String,
        module: String,
        onSuccess: () -> Unit,
        onFailure: (Exception) -> Unit
    ) {
        val userId = auth.currentUser?.uid
        if (userId != null) {
            val newSession = mapOf(
                "title" to title,
                "date" to date,
                "duration" to duration,
                "goals" to goals,
                "module" to module
            )

            db.collection("users")
                .document(userId)
                .collection("studySessions")
                .add(newSession)
                .addOnSuccessListener {

                    scheduleNotifications(title, duration)
                    onSuccess()
                }
                .addOnFailureListener { exception ->
                    onFailure(exception)
                }
        } else {
            onFailure(Exception("User is not signed in"))
        }
    }

    fun deleteStudySession(
        sessionId: String,
        onSuccess: () -> Unit,
        onFailure: (Exception) -> Unit
    ) {
        val userId = auth.currentUser?.uid
        Log.d("DeleteDebug", "Attempting to delete session. User ID: $userId, Session ID: $sessionId")

        if (userId == null) {
            Log.e("DeleteDebug", "Failed to delete session: User is not signed in.")
            onFailure(Exception("User is not signed in"))
            return
        }

        if (sessionId.isEmpty()) {
            Log.e("DeleteDebug", "Failed to delete session: Invalid session ID.")
            onFailure(Exception("Invalid session ID"))
            return
        }

        db.collection("users")
            .document(userId)
            .collection("studySessions")
            .document(sessionId)
            .delete()
            .addOnSuccessListener {
                Log.d("DeleteDebug", "Successfully deleted session: $sessionId")
                onSuccess()
            }
            .addOnFailureListener { exception ->
                Log.e("DeleteDebug", "Failed to delete session: $sessionId", exception)
                onFailure(exception)
            }
    }






    private fun scheduleNotifications(title: String, duration: String) {
        val workManager = WorkManager.getInstance()
        val startData = Data.Builder()
            .putString("title", "Session Starting")
            .putString("message", "$title is starting now!")
            .build()

        val startWorkRequest = OneTimeWorkRequestBuilder<StudySessionWorker>()
            .setInitialDelay(0, TimeUnit.SECONDS)
            .setInputData(startData)
            .build()

        val durationInMinutes = duration.toIntOrNull() ?: 0
        val endData = Data.Builder()
            .putString("title", "Session Ended")
            .putString("message", "$title has ended. Well done!")
            .build()

        val endWorkRequest = OneTimeWorkRequestBuilder<StudySessionWorker>()
            .setInitialDelay(durationInMinutes.toLong(), TimeUnit.MINUTES)
            .setInputData(endData)
            .build()

        workManager.enqueue(startWorkRequest)
        workManager.enqueue(endWorkRequest)
    }







    fun checkSignIn(
        signedIn: (Map<String, Any>) -> Unit,
        signedOut: () -> Unit
    ) {
        val user = auth.currentUser
        Log.d("checkSignIn", "Current User: $user")

        if (user != null) {
            val userId = user.uid
            Log.d("checkSignIn", "User ID: $userId")

            db.collection("users").document(userId).get()
                .addOnSuccessListener { document ->
                    if (document.exists()) {
                        val userData = document.data ?: emptyMap()
                        authState01.value = AuthState.SignedIn
                        Log.d("checkSignIn", "Document exists: $userData")
                        signedIn(userData)
                    } else {
                        authState01.value = AuthState.NotSignedIn
                        Log.d("checkSignIn", "Document does not exist")
                        signedOut()
                    }
                }
                .addOnFailureListener { exception ->
                    authState01.value = AuthState.ErrorMessage("Error fetching user data")
                    Log.e("checkSignIn", "Error: ${exception.message}")
                    signedOut()
                }
        } else {
            authState01.value = AuthState.NotSignedIn
            Log.d("checkSignIn", "User is null")
            signedOut()
        }
    }




    fun login(
        email: String,
        password: String,
        onSuccess: (Map<String, Any>) -> Unit,
        onFailure: (Exception) -> Unit
    ) {
        authState01.value = AuthState.Loading

        auth.signInWithEmailAndPassword(email, password)
            .addOnCompleteListener { task ->
                if (task.isSuccessful) {
                    val userId = auth.currentUser?.uid
                    userId?.let { uid ->
                        db.collection("users").document(uid).get()
                            .addOnSuccessListener { document ->
                                if (document.exists()) {
                                    val userData = document.data ?: emptyMap()
                                    authState01.value = AuthState.SignedIn
                                    onSuccess(userData)
                                } else {
                                    authState01.value = AuthState.ErrorMessage("User data not found")
                                    onFailure(Exception("User data not found"))
                                }
                            }
                            .addOnFailureListener { exception ->
                                authState01.value = AuthState.ErrorMessage("Firestore error: ${exception.message}")
                                onFailure(exception)
                            }
                    }
                } else {
                    authState01.value = AuthState.ErrorMessage("Authentication failed: ${task.exception?.message}")
                    onFailure(task.exception ?: Exception("Login failed"))
                }
            }
    }




    fun register(
        firstName: String,
        surname: String,
        email: String,
        password: String,
        course: String,
        onSuccess: () -> Unit,
        onFailure: (Exception) -> Unit
    ) {
        auth.fetchSignInMethodsForEmail(email)
            .addOnCompleteListener { task ->
                if (task.isSuccessful) {
                    val signInMethods = task.result?.signInMethods
                    if (signInMethods.isNullOrEmpty()) {
                        auth.createUserWithEmailAndPassword(email, password)
                            .addOnCompleteListener { authTask ->
                                if (authTask.isSuccessful) {
                                    val user = auth.currentUser
                                    val userMap = hashMapOf(
                                        "first_name" to firstName,
                                        "surname" to surname,
                                        "email" to email,
                                        "course" to course
                                    )
                                    db.collection("users").document(user!!.uid).set(userMap)
                                        .addOnSuccessListener {
                                            authState01.value = AuthState.SignedIn
                                            onSuccess()
                                        }
                                        .addOnFailureListener { exception ->
                                            authState01.value = AuthState.ErrorMessage("Error saving user data: ${exception.message}")
                                            onFailure(exception)
                                        }
                                } else {
                                    authState01.value = AuthState.ErrorMessage("Registration failed: ${authTask.exception?.message}")
                                    onFailure(authTask.exception ?: Exception("Registration failed"))
                                }
                            }
                    } else {
                        authState01.value = AuthState.ErrorMessage("The email address is already in use")
                        onFailure(Exception("The email address is already in use"))
                    }
                } else {
                    authState01.value = AuthState.ErrorMessage("Failed to check email existence: ${task.exception?.message}")
                    onFailure(task.exception ?: Exception("Failed to check email existence"))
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