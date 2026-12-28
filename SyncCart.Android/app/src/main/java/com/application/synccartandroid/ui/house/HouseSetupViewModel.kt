package com.application.synccartandroid.ui.house

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.application.synccartandroid.data.remote.ApiClient
import com.application.synccartandroid.data.remote.CreateHouseRequest
import com.application.synccartandroid.data.remote.HouseApiService
import com.application.synccartandroid.data.remote.UpdateUserRequest
import com.application.synccartandroid.data.remote.UserApiService
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class HouseSetupUiState(
    val isLoading: Boolean = false,
    val errorMessage: String? = null
)

class HouseSetupViewModel(
    private val houseApi: HouseApiService = ApiClient.houseApi,
    private val userApi: UserApiService = ApiClient.userApi
) : ViewModel() {

    private val _uiState = MutableStateFlow(HouseSetupUiState())
    val uiState: StateFlow<HouseSetupUiState> = _uiState.asStateFlow()

    fun joinHouse(
        userId: Int,
        code: String,
        onSuccess: (houseId: Int) -> Unit
    ) {
        if (_uiState.value.isLoading) return

        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }

            try {
                val houseResponse = houseApi.getHouseByCode(code)

                if (houseResponse.code() == 404) {
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            errorMessage = "No existe ninguna casa con ese código"
                        )
                    }
                    return@launch
                }

                val house = houseResponse.body()
                if (!houseResponse.isSuccessful || house == null) {
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            errorMessage = "Error al buscar la casa (código ${houseResponse.code()})"
                        )
                    }
                    return@launch
                }

                assignHouseToUser(
                    userId = userId,
                    houseId = house.id,
                    onSuccess = onSuccess
                )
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

    fun createHouse(
        userId: Int,
        houseName: String,
        onSuccess: (houseId: Int) -> Unit
    ) {
        if (_uiState.value.isLoading) return

        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }

            try {
                val createResponse = houseApi.createHouse(CreateHouseRequest(name = houseName))
                val house = createResponse.body()

                if (!createResponse.isSuccessful || house == null) {
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            errorMessage = "No se pudo crear la casa (código ${createResponse.code()})"
                        )
                    }
                    return@launch
                }

                assignHouseToUser(
                    userId = userId,
                    houseId = house.id,
                    onSuccess = onSuccess
                )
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

    private suspend fun assignHouseToUser(
        userId: Int,
        houseId: Int,
        onSuccess: (houseId: Int) -> Unit
    ) {
        val updateResponse = userApi.updateUser(
            userId = userId,
            request = UpdateUserRequest(idHouse = houseId)
        )

        if (updateResponse.isSuccessful) {
            _uiState.update { it.copy(isLoading = false) }
            onSuccess(houseId)
        } else {
            _uiState.update {
                it.copy(
                    isLoading = false,
                    errorMessage = "No se pudo asignar la casa a tu usuario (código ${updateResponse.code()})"
                )
            }
        }
    }

    fun clearError() {
        _uiState.update { it.copy(errorMessage = null) }
    }
}