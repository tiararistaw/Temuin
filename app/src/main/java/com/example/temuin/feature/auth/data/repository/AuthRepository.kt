package com.example.temuin.feature.auth.data.repository

import android.content.Context
import com.example.temuin.SupabaseClient
import com.example.temuin.feature.auth.data.model.User
import io.github.jan.supabase.auth.auth
import io.github.jan.supabase.auth.providers.builtin.Email
import io.github.jan.supabase.postgrest.from
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.put

class AuthRepository(private val context: Context? = null) {

    private val supabase = SupabaseClient.client
    private val json = Json { ignoreUnknownKeys = true }

    private val prefs by lazy {
        context?.getSharedPreferences("temuin_auth_prefs", Context.MODE_PRIVATE)
    }

    private val _currentUser = MutableStateFlow<User?>(null)
    val currentUser: StateFlow<User?> = _currentUser.asStateFlow()

    init {
        restoreLocalUser()
    }

    private fun restoreLocalUser() {
        val savedJson = prefs?.getString("saved_user", null)
        if (!savedJson.isNullOrBlank()) {
            runCatching {
                json.decodeFromString<User>(savedJson)
            }.onSuccess { user ->
                _currentUser.value = user
            }
        }
    }

    private fun saveUserToPrefs(user: User?) {
        if (user == null) {
            prefs?.edit()?.remove("saved_user")?.apply()
        } else {
            runCatching {
                val userJson = json.encodeToString(user)
                prefs?.edit()?.putString("saved_user", userJson)?.apply()
            }
        }
    }

    suspend fun register(
        name: String,
        email: String,
        password: String,
        nim: String,
        phone: String
    ): Result<Unit> {
        return runCatching {
            val trimmedEmail = email.trim()

            require(trimmedEmail.endsWith("@student.ub.ac.id", ignoreCase = true)) {
                "Gunakan email mahasiswa UB."
            }

            require(name.isNotBlank()) {
                "Nama lengkap wajib diisi."
            }
            require(nim.isNotBlank()) {
                "NIM wajib diisi."
            }
            require(phone.isNotBlank()) {
                "Nomor HP wajib diisi."
            }

            supabase.auth.signUpWith(
                Email,
                redirectUrl = "temuin://auth"
            ) {
                this.email = trimmedEmail
                this.password = password

                data = buildJsonObject {
                    put("full_name", name.trim())
                    put("nim", nim.trim())
                    put("phone", phone.trim())
                }
            }

            Unit
        }
    }

    suspend fun login(
        email: String,
        password: String
    ): Result<User> {
        return runCatching {
            val trimmedEmail = email.trim()

            supabase.auth.signInWith(Email) {
                this.email = trimmedEmail
                this.password = password
            }

            val authUser = supabase.auth.currentUserOrNull()
                ?: error("Sesi login tidak ditemukan.")

            val profile = supabase
                .from("profiles")
                .select {
                    filter {
                        eq("id", authUser.id)
                    }
                }
                .decodeSingle<User>()

            val user = profile.copy(
                email = authUser.email ?: trimmedEmail
            )

            _currentUser.value = user
            saveUserToPrefs(user)
            user
        }
    }

    suspend fun checkAndRefreshSession(): User? {
        val authUser = supabase.auth.currentUserOrNull() ?: return _currentUser.value
        return runCatching {
            val profile = supabase
                .from("profiles")
                .select {
                    filter {
                        eq("id", authUser.id)
                    }
                }
                .decodeSingle<User>()

            val user = profile.copy(email = authUser.email ?: profile.email)
            _currentUser.value = user
            saveUserToPrefs(user)
            user
        }.getOrDefault(_currentUser.value)
    }

    suspend fun logout() {
        runCatching { supabase.auth.signOut() }
        _currentUser.value = null
        saveUserToPrefs(null)
    }

    fun getUserById(userId: String): User? {
        return _currentUser.value?.takeIf { it.id == userId }
    }
}
