package com.application.synccartandroid.ui.login

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.application.synccartandroid.data.remote.ApiClient
import com.application.synccartandroid.data.remote.LoginRequest
import com.application.synccartandroid.data.remote.UserApiService
import com.application.synccartandroid.data.remote.UserDto
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class LoginUiState(
    val isLoading: Boolean = false,
    val errorMessage: String? = null
)

class LoginViewModel(
    private val userApi: UserApiService = ApiClient.userApi
) : ViewModel() {

    private val _uiState = MutableStateFlow(LoginUiState())
    val uiState: StateFlow<LoginUiState> = _uiState.asStateFlow()

    fun login(
        email: String,
        password: String,
        onSuccess: (userId: Int, email: String, houseId: Int?) -> Unit
    ) {
        if (_uiState.value.isLoading) return

        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }

            try {
                val response = userApi.login(
                    LoginRequest(email = email, password = password)
                )

                when {
                    response.isSuccessful -> {
                        val body = response.body()?.string()?.trim().orEmpty()
                        var user = parseUser(body)

                        // Si el login devuelve 200 sin cuerpo, consultamos el usuario por correo
                        if (user == null) {
                            val fetchResponse = userApi.checkUserByEmail(email)
                            val fetchBody = fetchResponse.body()?.string()?.trim().orEmpty()
                            user = parseUser(fetchBody)
                        }

                        if (user != null) {
                            _uiState.update { it.copy(isLoading = false) }
                            onSuccess(
                                user.id,
                                user.email?.ifBlank { email } ?: email,
                                user.idHouse
                            )
                        } else {
                            _uiState.update {
                                it.copy(
                                    isLoading = false,
                                    errorMessage = "Sesión iniciada, pero no se pudieron leer los datos del usuario"
                                )
                            }
                        }
                    }
                    response.code() == 401 || response.code() == 404 -> {
                        _uiState.update {
                            it.copy(
                                isLoading = false,
                                errorMessage = "Correo o contraseña incorrectos"
                            )
                        }
                    }
                    else -> {
                        _uiState.update {
                            it.copy(
                                isLoading = false,
                                errorMessage = "No se pudo iniciar sesión (código ${response.code()})"
                            )
                        }
                    }
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                _uiState.update {
                    it.copy(
                        isLoading = false,
                        errorMessage = "No se pudo conectar con el servidor: ${e.localizedMessage ?: "revisa tu conexión"}"
                    )
                }
            }
        }
    }

    private fun parseUser(body: String): UserDto? {
        if (body.isEmpty()) return null
        return runCatching {
            ApiClient.json.decodeFromString<UserDto>(body)
        }.getOrNull()
    }

    fun clearError() {
        _uiState.update { it.copy(errorMessage = null) }
    }
}