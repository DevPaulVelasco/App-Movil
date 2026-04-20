package com.pvcc.cuttrack2024.data.network

import com.pvcc.cuttrack2024.data.model.*
import okhttp3.MultipartBody
import okhttp3.RequestBody
import retrofit2.Response
import retrofit2.http.*

interface ApiService {
    @POST("register")
    suspend fun register(@Body body: Map<String, String>): Response<RegisterResponse>

    @POST("login")
    suspend fun login(@Body body: Map<String, String>): Response<LoginResponse>

    @PUT("usuarios/{id}/frecuencia")
    suspend fun updateFrecuencia(
        @Path("id") id: Int,
        @Body body: Map<String, Int>
    ): Response<Map<String, String>>

    @PUT("usuarios/{id}/token")
    suspend fun updateToken(
        @Path("id") id: Int,
        @Body body: Map<String, String>
    ): Response<Map<String, String>>

    @Multipart
    @POST("cortes")
    suspend fun addCorte(
        @Part("usuario_id") usuarioId: RequestBody,
        @Part("estilo") estilo: RequestBody,
        @Part("precio") precio: RequestBody,
        @Part("fecha_corte") fechaCorte: RequestBody,
        @Part imagen: MultipartBody.Part?
    ): Response<Map<String, Any>>

    @GET("cortes/historial/{usuario_id}")
    suspend fun getHistorial(@Path("usuario_id") usuarioId: Int): Response<List<Corte>>

    @GET("cortes/estadisticas/{usuario_id}")
    suspend fun getEstadisticas(@Path("usuario_id") usuarioId: Int): Response<List<Statistics>>

    @GET("barberias")
    suspend fun getBarberias(): Response<List<Barberia>>

    @GET("barberias/cercanas")
    suspend fun getBarberiasCercanas(
        @Query("lat") lat: Double,
        @Query("lng") lng: Double
    ): Response<List<Barberia>>

    @GET("barberias/{id}")
    suspend fun getBarberiaDetalle(@Path("id") id: Int): Response<Barberia>
}

data class Barberia(
    val id: Int,
    val nombre: String,
    val direccion: String,
    val telefono: String?,
    val latitud: Double?,
    val longitud: Double?,
    val imagen_url: String?
)
