package com.example.spot.auth.data.remote
data class User(val email: String, val password: String)
data class RegisterUser(val name: String, val email: String, val password: String)
data class PublicUser(val _id: String, val name: String, val email: String, val createdAt: String)