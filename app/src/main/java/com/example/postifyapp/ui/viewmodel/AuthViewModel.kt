package com.example.postifyapp.ui.viewmodel

import androidx.lifecycle.ViewModel
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.userProfileChangeRequest // Yeh import zaroori hai
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

class AuthViewModel : ViewModel() {
    private val auth = FirebaseAuth.getInstance()

    // State management for UI
    private val _authState = MutableStateFlow<AuthResult?>(null)
    val authState: StateFlow<AuthResult?> = _authState.asStateFlow()

    fun login(email: String, pass: String, onSuccess: () -> Unit) {
        if (email.isBlank() || pass.isBlank()) return
        auth.signInWithEmailAndPassword(email, pass).addOnCompleteListener { task ->
            if (task.isSuccessful) onSuccess()
        }
    }

    fun signup(email: String, pass: String, name: String, onSuccess: () -> Unit) {
        if (email.isBlank() || pass.isBlank() || name.isBlank()) return
        auth.createUserWithEmailAndPassword(email, pass).addOnCompleteListener { task ->
            if (task.isSuccessful) {
                // Sahi Builder format
                val profileUpdates = userProfileChangeRequest {
                    displayName = name
                }
                auth.currentUser?.updateProfile(profileUpdates)?.addOnCompleteListener {
                    onSuccess()
                }
            }
        }
    }

    fun logout() = auth.signOut()
    fun validateLoginInput(email: String, password: String): Boolean {
        // Agar email ya password khali ho toh false return karega
        return email.isNotEmpty() && password.isNotEmpty()
    }
}

sealed class AuthResult {
    object Success : AuthResult()
    data class Error(val message: String) : AuthResult()
}