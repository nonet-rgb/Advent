package com.ivin.advent.models

import android.content.Context
import android.widget.Toast
import androidx.compose.runtime.mutableStateOf
import androidx.navigation.NavHostController
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.database.DataSnapshot
import com.google.firebase.database.DatabaseError
import com.google.firebase.database.FirebaseDatabase
import com.google.firebase.database.ValueEventListener
import com.ivin.advent.data.Users
import com.ivin.advent.navigation.ROUTE_HOME
import com.ivin.advent.navigation.ROUTE_LOGIN
import com.ivin.advent.navigation.ROUTE_REGISTER

class AuthViewModel(var navController: NavHostController, var context: Context) {

    private val mAuth: FirebaseAuth by lazy { FirebaseAuth.getInstance() }
    var isLoading = mutableStateOf(false)
    var userName = mutableStateOf("faithful steward")

    fun signup(fullname: String, email: String, pass: String, confpass: String) {
        if (fullname.isBlank() || email.isBlank() || pass.isBlank() || confpass.isBlank()) {
            Toast.makeText(context, "All fields must be filled", Toast.LENGTH_LONG).show()
            return
        } else if (pass != confpass) {
            Toast.makeText(context, "Passwords do not match", Toast.LENGTH_LONG).show()
            return
        }

        isLoading.value = true
        mAuth.createUserWithEmailAndPassword(email, pass).addOnCompleteListener { task ->
            if (task.isSuccessful) {
                val userid = mAuth.currentUser?.uid ?: ""
                val userdata = Users(fullname, email, pass, confpass, userid)
                val regRef = FirebaseDatabase.getInstance().getReference().child("Users/$userid")

                regRef.setValue(userdata).addOnCompleteListener { dbTask ->
                    isLoading.value = false
                    if (dbTask.isSuccessful) {
                        Toast.makeText(context, "Registered Successfully", Toast.LENGTH_LONG).show()
                        // Navigate directly to Home instead of Login
                        navController.navigate(ROUTE_HOME) {
                            popUpTo(ROUTE_REGISTER) { inclusive = true }
                        }
                    } else {
                        Toast.makeText(context, "${dbTask.exception?.message}", Toast.LENGTH_LONG)
                            .show()
                    }
                }
            } else {
                isLoading.value = false
                Toast.makeText(context, "${task.exception?.message}", Toast.LENGTH_LONG).show()
                navController.navigate(ROUTE_REGISTER)
            }
        }
    }

    fun login(email: String, pass: String) {
        if (email.isBlank() || pass.isBlank()) {
            Toast.makeText(context, "Please fill all fields", Toast.LENGTH_SHORT).show()
            return
        }

        isLoading.value = true
        mAuth.signInWithEmailAndPassword(email, pass).addOnCompleteListener { task ->
            isLoading.value = false
            if (task.isSuccessful) {
                Toast.makeText(context, "Successfully Logged in", Toast.LENGTH_LONG).show()
                navController.navigate(ROUTE_HOME) {
                    popUpTo(ROUTE_LOGIN) { inclusive = true }
                }
            } else {
                Toast.makeText(context, "${task.exception?.message}", Toast.LENGTH_LONG).show()
            }
        }
    }

    fun logout() {
        mAuth.signOut()
        navController.navigate(ROUTE_LOGIN) {
            popUpTo(ROUTE_HOME) { inclusive = true }
        }
    }

    fun isLoggedIn(): Boolean {
        return mAuth.currentUser != null
    }

    fun fetchUserName() {
        val currentUser = mAuth.currentUser
        if (currentUser != null) {
            val uid = currentUser.uid
            val userRef = FirebaseDatabase.getInstance().getReference().child("Users/$uid")

            userRef.addValueEventListener(object : ValueEventListener {
                override fun onDataChange(snapshot: DataSnapshot) {
                    if (snapshot.exists()) {
                        val nameFromDb = snapshot.child("fullName").value?.toString()
                        if (!nameFromDb.isNullOrBlank()) {
                            userName.value = nameFromDb
                        } else {
                            val user = snapshot.getValue(Users::class.java)
                            if (!user?.fullName.isNullOrBlank()) {
                                userName.value = user!!.fullName
                            }
                        }
                    }
                }

                override fun onCancelled(error: DatabaseError) {
                    userName.value = "faithful steward"
                }
            })
        }
    }
}
