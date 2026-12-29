package com.application.synccartandroid.ui.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.application.synccartandroid.data.remote.ApiClient
import com.application.synccartandroid.data.remote.CreateNecessityRequest
import com.application.synccartandroid.data.remote.NecessityApiService
import com.application.synccartandroid.data.remote.NecessityResponseDto
import com.application.synccartandroid.data.remote.NecessityStates
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class HomeUiState(
    val items: List<NecessityResponseDto> = emptyList(),
    val isLoading: Boolean = false,
    val isCreating: Boolean = false,
    val updatingIds: Set<Int> = emptySet(),
    val errorMessage: String? = null
) {
    val houseName: String?
        get() = items.firstOrNull { !it.houseName.isNullOrBlank() }?.houseName
}

class HomeViewModel(
    private val necessityApi: NecessityApiService = ApiClient.necessityApi
) : ViewModel() {

    private val _uiState = MutableStateFlow(HomeUiState())
    val uiState: StateFlow<HomeUiState> = _uiState.asStateFlow()

    fun loadNecessities(houseId: Int) {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }

            try {
                val response = necessityApi.getNecessities(idHouse = houseId)

                if (response.isSuccessful) {
                    _uiState.update {
                        it.copy(
                            items = response.body().orEmpty(),
                            isLoading = false
                        )
                    }
                } else {
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            errorMessage = "No se pudieron cargar las compras (código ${response.code()})"
                        )
                    }
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                _uiState.update {
                    it.copy(
                        isLoading = false,
                        errorMessage = "Error de conexión: ${e.localizedMessage ?: "revisa el servidor"}"
                    )
                }
            }
        }
    }

    fun createNecessity(
        name: String,
        userId: Int,
        houseId: Int,
        onCreated: () -> Unit
    ) {
        if (_uiState.value.isCreating) return

        viewModelScope.launch {
            _uiState.update { it.copy(isCreating = true, errorMessage = null) }

            try {
                val response = necessityApi.createNecessity(
                    CreateNecessityRequest(
                        name = name,
                        idState = NecessityStates.PENDING,
                        idCreationUser = userId,
                        idHouse = houseId
                    )
                )

                if (response.isSuccessful) {
                    val createdItem = response.body()
                    if (createdItem != null) {
                        _uiState.update { state ->
                            state.copy(
                                items = listOf(createdItem) + state.items,
                                isCreating = false
                            )
                        }
                    } else {
                        _uiState.update { it.copy(isCreating = false) }
                        loadNecessities(houseId)
                    }
                    onCreated()
                } else {
                    _uiState.update {
                        it.copy(
                            isCreating = false,
                            errorMessage = "No se pudo guardar el producto (código ${response.code()})"
                        )
                    }
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                _uiState.update {
                    it.copy(
                        isCreating = false,
                        errorMessage = "Error al guardar: ${e.localizedMessage ?: "revisa tu conexión"}"
                    )
                }
            }
        }
    }

    fun markAsPurchased(
        necessityId: Int,
        userId: Int,
        houseId: Int
    ) {
        if (necessityId in _uiState.value.updatingIds) return

        viewModelScope.launch {
            _uiState.update {
                it.copy(
                    updatingIds = it.updatingIds + necessityId,
                    errorMessage = null
                )
            }

            try {
                val response = necessityApi.assignUser(
                    id = necessityId,
                    idUserGet = userId
                )

                if (response.isSuccessful) {
                    // Como devuelve 204 NoContent, recargamos la lista para traer estado y comprador actualizados
                    val listResponse = necessityApi.getNecessities(idHouse = houseId)
                    if (listResponse.isSuccessful) {
                        _uiState.update { state ->
                            state.copy(
                                items = listResponse.body().orEmpty(),
                                updatingIds = state.updatingIds - necessityId
                            )
                        }
                    } else {
                        // Respaldo local si el PATCH funcionó pero falló la recarga
                        _uiState.update { state ->
                            state.copy(
                                items = state.items.map { item ->
                                    if (item.idNecessity == necessityId) {
                                        item.copy(
                                            idState = NecessityStates.PURCHASED,
                                            idUserGet = userId
                                        )
                                    } else {
                                        item
                                    }
                                },
                                updatingIds = state.updatingIds - necessityId
                            )
                        }
                    }
                } else {
                    _uiState.update { state ->
                        state.copy(
                            updatingIds = state.updatingIds - necessityId,
                            errorMessage = "No se pudo marcar como pagado (código ${response.code()})"
                        )
                    }
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                _uiState.update { state ->
                    state.copy(
                        updatingIds = state.updatingIds - necessityId,
                        errorMessage = "Error de conexión: ${e.localizedMessage ?: "revisa el servidor"}"
                    )
                }
            }
        }
    }

    fun clearError() {
        _uiState.update { it.copy(errorMessage = null) }
    }

    fun deleteNecessity(necessityId: Int) {
        if (necessityId in _uiState.value.updatingIds) return

        viewModelScope.launch {
            _uiState.update {
                it.copy(
                    updatingIds = it.updatingIds + necessityId,
                    errorMessage = null
                )
            }

            try {
                val response = necessityApi.deleteNecessity(id = necessityId)

                if (response.isSuccessful) {
                    _uiState.update { state ->
                        state.copy(
                            items = state.items.filterNot { it.idNecessity == necessityId },
                            updatingIds = state.updatingIds - necessityId
                        )
                    }
                } else {
                    _uiState.update { state ->
                        state.copy(
                            updatingIds = state.updatingIds - necessityId,
                            errorMessage = "No se pudo eliminar el producto (código ${response.code()})"
                        )
                    }
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                _uiState.update { state ->
                    state.copy(
                        updatingIds = state.updatingIds - necessityId,
                        errorMessage = "Error de conexión: ${e.localizedMessage ?: "revisa el servidor"}"
                    )
                }
            }
        }
    }

}