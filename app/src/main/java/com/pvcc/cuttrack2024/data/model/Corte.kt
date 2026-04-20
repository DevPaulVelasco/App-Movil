package com.pvcc.cuttrack2024.data.model

import com.google.gson.annotations.SerializedName

data class Corte(
    val id: Int? = null,
    @SerializedName("usuario_id") val usuarioId: Int,
    val estilo: String?,
    val precio: Double?,
    @SerializedName("fecha_corte") val fechaCorte: String,
    // Aceptamos prácticamente cualquier nombre común para el campo de imagen
    @SerializedName("imagen", alternate = ["imagen_url", "image", "image_url", "foto", "url", "path"]) 
    val imagenUrl: String? = null,
    @SerializedName("dias_transcurridos") val diasTranscurridos: Int? = null
)

data class Statistics(
    val estilo: String,
    @SerializedName("cantidad_cortes") val cantidadCortes: Int,
    @SerializedName("total_gastado") val totalGastado: Double
)
