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

    fun clearError() {
        _uiState.update { it.copy(errorMessage = null) }
    }
}