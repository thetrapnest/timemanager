package ru.thetrapnest.timemanager.viewmodel

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import ru.thetrapnest.timemanager.auth.AuthService
import ru.thetrapnest.timemanager.di.ServiceLocator
import ru.thetrapnest.timemanager.models.AuthResponse
import ru.thetrapnest.timemanager.models.User

class AuthViewModel(
    private val authService: AuthService = ServiceLocator.provideAuthService()
) : ViewModel() {
    var isAuthenticated by mutableStateOf(false)
        private set
    
    var currentUser by mutableStateOf<User?>(null)
        private set
    
    var authError by mutableStateOf<String?>(null)
        private set
    
    fun login(username: String, password: String) {
        authError = null
        val response = authService.login(username, password)
        handleAuthResponse(response)
    }
    
    fun register(username: String, email: String, password: String) {
        authError = null
        val response = authService.register(username, email, password)
        if (response == null) {
            authError = "User already exists"
        } else {
            handleAuthResponse(response)
        }
    }
    
    private fun handleAuthResponse(response: AuthResponse?) {
        if (response != null) {
            isAuthenticated = true
            currentUser = response.user
            // In a real app, we would store the tokens securely
        } else {
            authError = "Invalid credentials"
        }
    }
    
    fun logout() {
        isAuthenticated = false
        currentUser = null
        authError = null
    }
}