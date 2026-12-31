package com.application.synccartandroid.ui.register

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.application.synccartandroid.data.remote.ApiClient
import com.application.synccartandroid.data.remote.CreateUserRequest
import com.application.synccartandroid.data.remote.UserApiService
import com.application.synccartandroid.data.remote.UserDto
import com.application.synccartandroid.ui.common.UiText
import com.application.synccartandroid.R
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class RegisterUiState(
    val isLoading: Boolean = false,
    val errorMessage: UiText? = null,
    val isEmailTaken: Boolean = false
)

class RegisterViewModel(
    private val userApi: UserApiService = ApiClient.userApi
) : ViewModel() {

    private val _uiState = MutableStateFlow(RegisterUiState())
    val uiState: StateFlow<RegisterUiState> = _uiState.asStateFlow()

    fun register(
        email: String,
        password: String,
        onSuccess: (userId: Int, email: String) -> Unit
    ) {
        if (_uiState.value.isLoading) return

        viewModelScope.launch {
            _uiState.update {
                it.copy(isLoading = true, errorMessage = null, isEmailTaken = false)
            }

            try {
                // 1. Comprobar si el correo ya existe: GET api/user?email=...
                val checkResponse = userApi.checkUserByEmail(email)
                val emailExists = when {
                    checkResponse.code() == 404 || checkResponse.code() == 204 -> false
                    checkResponse.isSuccessful -> {
                        val body = checkResponse.body()?.string()?.trim().orEmpty()
                        body.isNotEmpty() &&
                                !body.equals("false", ignoreCase = true) &&
                                !body.equals("null", ignoreCase = true) &&
                                body != "[]"
                    }
                    else -> {
                        _uiState.update {
                            it.copy(
                                isLoading = false,
                                errorMessage = UiText.StringResource(R.string.error_register_check_email, checkResponse.code())
                            )
                        }
                        return@launch
                    }
                }

                if (emailExists) {
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            isEmailTaken = true,
                            errorMessage = UiText.StringResource(R.string.error_register_email_taken)
                        )
                    }
                    return@launch
                }

                // 2. Crear usuario: POST api/user
                val createResponse = userApi.createUser(
                    CreateUserRequest(email = email, password = password)
                )

                if (!createResponse.isSuccessful) {
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            errorMessage = UiText.StringResource(R.string.error_register_create_failed, createResponse.code())
                        )
                    }
                    return@launch
                }

                // 3. Obtener el ID del usuario recién creado
                val createdBody = createResponse.body()?.string()?.trim().orEmpty()
                var userId = extractUserId(createdBody)

                // Si el POST devolvió 200/201 sin cuerpo, consultamos el usuario recién creado
                if (userId == null) {
                    val fetchResponse = userApi.checkUserByEmail(email)
                    val fetchBody = fetchResponse.body()?.string()?.trim().orEmpty()
                    userId = extractUserId(fetchBody)
                }

                if (userId != null) {
                    _uiState.update { it.copy(isLoading = false) }
                    onSuccess(userId, email)
                } else {
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            errorMessage = UiText.StringResource(R.string.error_register_user_id)
                        )
                    }
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                _uiState.update {
                    it.copy(
                        isLoading = false,
                        errorMessage = e.localizedMessage?.let { msg ->
                            UiText.StringResource(R.string.error_connection_generic, msg)
                        } ?: UiText.StringResource(R.string.error_network_generic)
                    )
                }
            }
        }
    }

    private fun extractUserId(body: String): Int? {
        if (body.isEmpty()) return null
        // Por si tu API devuelve directamente el número (ej: 15)
        body.toIntOrNull()?.let { return it }
        // Si devuelve el objeto UserDto en JSON
        return runCatching {
            ApiClient.json.decodeFromString<UserDto>(body).id
        }.getOrNull()
    }

    fun clearError() {
        _uiState.update { it.copy(errorMessage = null, isEmailTaken = false) }
    }
}