package com.example.spot.auth.data.remote
import com.example.spot.core.data.remote.Api
import retrofit2.http.*
class AuthDataSource {
    interface Service {
        @POST("api/auth/login") suspend fun login(@Body user: User): TokenHolder
        @POST("api/auth/register") suspend fun register(@Body user: RegisterUser): TokenHolder
    }
    private val service = Api.retrofit.create(Service::class.java)
    suspend fun login(email: String, password: String) = service.login(User(email,password))
    suspend fun register(name: String,email: String,password: String) = service.register(RegisterUser(name,email,password))
}