package com.pvcc.cuttrack2024.data.model

data class User(
    val id: Int,
    val nombre: String,
    val email: String? = null,
    val frecuencia_corte: Int? = null
)

data class LoginResponse(
    val mensaje: String,
    val usuario: User
)

data class RegisterResponse(
    val mensaje: String,
    val id: Int
)
