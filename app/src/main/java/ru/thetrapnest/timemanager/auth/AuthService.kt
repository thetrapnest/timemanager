package ru.thetrapnest.timemanager.auth

import ru.thetrapnest.timemanager.models.AuthResponse
import ru.thetrapnest.timemanager.models.User
import java.util.*

class AuthService {
    private val users = mutableMapOf<String, User>()
    
    init {
        // Add some sample users for testing
        users["user1"] = User("1", "user1", "user1@example.com", "password1")
        users["user2"] = User("2", "user2", "user2@example.com", "password2")
    }
    
    fun register(username: String, email: String, password: String): AuthResponse? {
        // Check if user already exists
        if (users.values.any { it.username == username || it.email == email }) {
            return null
        }
        
        // Create new user
        val userId = (users.size + 1).toString()
        val user = User(userId, username, email, password)
        users[userId] = user
        
        // Generate tokens (simulated)
        val accessToken = generateAccessToken(userId)
        val refreshToken = generateRefreshToken(userId)
        
        return AuthResponse(accessToken, refreshToken, user)
    }
    
    fun login(username: String, password: String): AuthResponse? {
        val user = users.values.find { 
            (it.username == username || it.email == username) && it.password == password 
        }
        
        return if (user != null) {
            val accessToken = generateAccessToken(user.id)
            val refreshToken = generateRefreshToken(user.id)
            AuthResponse(accessToken, refreshToken, user)
        } else {
            null
        }
    }
    
    fun validateToken(token: String): String? {
        // In a real implementation, we would verify the JWT signature and expiration
        // For simulation, we'll just extract the user ID from the token
        return try {
            // Simple simulation - in real JWT, this would be decoded
            token.split("-").last()
        } catch (e: Exception) {
            null
        }
    }
    
    private fun generateAccessToken(userId: String): String {
        // Simulate JWT token generation
        return "access-token-${UUID.randomUUID()}-$userId"
    }
    
    private fun generateRefreshToken(userId: String): String {
        // Simulate JWT token generation
        return "refresh-token-${UUID.randomUUID()}-$userId"
    }
    
    fun getUserById(userId: String): User? {
        return users[userId]
    }
}