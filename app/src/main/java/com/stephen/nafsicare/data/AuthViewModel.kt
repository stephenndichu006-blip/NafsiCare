package com.stephen.nafsicare.data

import android.content.Context
import android.widget.Toast
import androidx.navigation.NavController
import com.stephen.nafsicare.models.User
import com.stephen.nafsicare.navigation.HOME
import com.stephen.nafsicare.navigation.REGISTER
import com.stephen.nafsicare.navigation.LOGIN
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseAuthException
import com.google.firebase.firestore.FirebaseFirestore

class AuthViewModel(var navController: NavController, var context: Context) {
    private val mAuth: FirebaseAuth = FirebaseAuth.getInstance()
    private val db: FirebaseFirestore = FirebaseFirestore.getInstance()

    private fun normalizeEmail(email: String): String {
        return email.replace(Regex("\\s+"), "").lowercase()
    }

    private fun normalizePassword(password: String): String {
        return password.trim().replace(Regex("[\\u200B-\\u200D\\uFEFF]"), "")
    }

    fun signup(fullName: String, email: String, password: String, confirmpassword: String, onComplete: (Boolean) -> Unit = {}) {
        val cleanEmail = normalizeEmail(email)
        val cleanPassword = normalizePassword(password)
        val cleanName = fullName.trim()

        if (cleanEmail.isEmpty() || cleanPassword.isEmpty() || cleanName.isEmpty()) {
            Toast.makeText(context, "Please fill in all fields", Toast.LENGTH_SHORT).show()
            onComplete(false)
            return
        }
        if (cleanPassword != normalizePassword(confirmpassword)) {
            Toast.makeText(context, "Passwords do not match", Toast.LENGTH_SHORT).show()
            onComplete(false)
            return
        }
        if (cleanPassword.length < 6) {
            Toast.makeText(context, "Password must be at least 6 characters", Toast.LENGTH_SHORT).show()
            onComplete(false)
            return
        }

        mAuth.createUserWithEmailAndPassword(cleanEmail, cleanPassword).addOnCompleteListener { task ->
            if (task.isSuccessful) {
                val user = task.result?.user
                val uid = user?.uid ?: ""

                val userData = User(
                    fullName = cleanName,
                    email = cleanEmail,
                    uid = uid,
                    role = "user",
                    streak = 1
                )

                db.collection("users").document(uid).set(userData)
                    .addOnSuccessListener {
                        Toast.makeText(context, "Welcome to NafsiCare! 🌱", Toast.LENGTH_SHORT).show()
                        onComplete(true)
                        navController.navigate(HOME) {
                            popUpTo(0) { inclusive = true }
                        }
                    }
                    .addOnFailureListener { e ->
                        Toast.makeText(context, "Database error: ${e.message}", Toast.LENGTH_SHORT).show()
                        onComplete(false)
                    }
            } else {
                val errorCode = (task.exception as? FirebaseAuthException)?.errorCode ?: "Error"
                Toast.makeText(context, "$errorCode: ${task.exception?.message}", Toast.LENGTH_LONG).show()
                onComplete(false)
            }
        }
    }

    fun login(email: String, password: String, onResult: (Boolean) -> Unit = {}) {
        val cleanEmail = normalizeEmail(email)
        val cleanPassword = normalizePassword(password)

        if (cleanEmail.isEmpty() || cleanPassword.isEmpty()) {
            Toast.makeText(context, "Please enter email and password", Toast.LENGTH_SHORT).show()
            onResult(false)
            return
        }

        mAuth.signInWithEmailAndPassword(cleanEmail, cleanPassword).addOnCompleteListener { task ->
            if (task.isSuccessful) {
                onResult(true)
                navController.navigate(HOME) {
                    popUpTo(0) { inclusive = true }
                }
            } else {
                val errorCode = (task.exception as? FirebaseAuthException)?.errorCode ?: "Error"
                val message = task.exception?.message ?: "Login failed"
                Toast.makeText(context, "($errorCode) $message", Toast.LENGTH_LONG).show()
                onResult(false)
            }
        }
    }

    fun forgotPassword(email: String) {
        val cleanEmail = normalizeEmail(email)
        if (cleanEmail.isEmpty()) {
            Toast.makeText(context, "Please enter your email", Toast.LENGTH_SHORT).show()
            return
        }

        mAuth.sendPasswordResetEmail(cleanEmail).addOnCompleteListener { task ->
            if (task.isSuccessful) {
                Toast.makeText(context, "A reset link has been sent to your email", Toast.LENGTH_LONG).show()
            } else {
                Toast.makeText(context, "Error: ${task.exception?.message}", Toast.LENGTH_SHORT).show()
            }
        }
    }

    fun logout() {
        mAuth.signOut()
        navController.navigate(LOGIN) {
            popUpTo(0) { inclusive = true }
        }
    }

    fun isLoggedIn(): Boolean = mAuth.currentUser != null
}