package com.example.spot.spot.data.remote
import com.example.spot.spot.data.*
import retrofit2.http.*
interface SpotService {
    @GET("api/spots") suspend fun find(@Header("Authorization") auth:String,@Query("page") page:Int=1,@Query("limit") limit:Int=50):SpotPage
    @GET("api/spots/{id}") suspend fun read(@Header("Authorization") auth:String,@Path("id") id:String):Spot
    @POST("api/spots") suspend fun create(@Header("Authorization") auth:String,@Body spot:SpotRequest):Spot
    @PUT("api/spots/{id}") suspend fun update(@Header("Authorization") auth:String,@Path("id") id:String,@Body spot:SpotRequest):Spot
}