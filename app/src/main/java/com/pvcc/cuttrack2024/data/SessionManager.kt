package com.pvcc.cuttrack2024.data

import android.content.Context
import android.content.SharedPreferences
import com.pvcc.cuttrack2024.data.model.User
import com.google.gson.Gson

class SessionManager(context: Context) {
    private val prefs: SharedPreferences = context.getSharedPreferences("cuttrack_prefs", Context.MODE_PRIVATE)
    private val gson = Gson()

    fun saveUser(user: User) {
        prefs.edit().putString("user", gson.toJson(user)).apply()
    }

    fun getUser(): User? {
        val userJson = prefs.getString("user", null)
        return if (userJson != null) gson.fromJson(userJson, User::class.java) else null
    }

    fun logout() {
        prefs.edit().remove("user").apply()
    }

    fun isLoggedIn(): Boolean = getUser() != null
}
