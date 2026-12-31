package com.application.synccartandroid.ui.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.application.synccartandroid.data.remote.ApiClient
import com.application.synccartandroid.data.remote.CreateNecessityRequest
import com.application.synccartandroid.data.remote.HouseApiService
import com.application.synccartandroid.data.remote.NecessityApiService
import com.application.synccartandroid.data.remote.NecessityResponseDto
import com.application.synccartandroid.data.remote.NecessityStates
import com.application.synccartandroid.ui.common.UiText
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import com.application.synccartandroid.R

data class HomeUiState(
    val items: List<NecessityResponseDto> = emptyList(),
    val isLoading: Boolean = false,
    val isRefreshing: Boolean = false,
    val isCreating: Boolean = false,
    val updatingIds: Set<Int> = emptySet(),
    val errorMessage: UiText? = null,
    val fetchedHouseName: String? = null,
    val houseCode: String? = null,
    val isLoadingHouseCode: Boolean = false,
    val houseCodeError: UiText? = null
) {
    val houseName: String?
        get() = fetchedHouseName?.takeIf { it.isNotBlank() }
            ?: items.firstOrNull { !it.houseName.isNullOrBlank() }?.houseName
}

class HomeViewModel(
    private val necessityApi: NecessityApiService = ApiClient.necessityApi,
    private val houseApi: HouseApiService = ApiClient.houseApi
) : ViewModel() {

    private val _uiState = MutableStateFlow(HomeUiState())
    val uiState: StateFlow<HomeUiState> = _uiState.asStateFlow()

    fun loadNecessities(houseId: Int, isRefresh: Boolean = false) {
        if (_uiState.value.isLoading || _uiState.value.isRefreshing) return

        viewModelScope.launch {
            _uiState.update {
                it.copy(
                    isLoading = !isRefresh,
                    isRefreshing = isRefresh,
                    errorMessage = null
                )
            }

            try {
                val response = necessityApi.getNecessities(idHouse = houseId)

                if (response.isSuccessful) {
                    _uiState.update {
                        it.copy(
                            items = response.body().orEmpty(),
                            isLoading = false,
                            isRefreshing = false
                        )
                    }
                } else {
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            isRefreshing = false,
                            errorMessage = UiText.StringResource(R.string.error_necessity_load_failed, response.code().toString()),
                        )
                    }
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                _uiState.update {
                    it.copy(
                        isLoading = false,
                        isRefreshing = false,
                        errorMessage = UiText.StringResource(
                            R.string.error_connection_generic,
                            e.localizedMessage?.takeIf { msg -> msg.isNotBlank() }
                                ?: UiText.StringResource(R.string.error_network_server)
                        )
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
                            errorMessage = UiText.StringResource(R.string.error_necessity_create_failed, response.code().toString())
                        )
                    }
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                _uiState.update {
                    it.copy(
                        isCreating = false,
                        errorMessage = UiText.StringResource(
                            R.string.error_necessity_save_connection,
                            e.localizedMessage?.takeIf { msg -> msg.isNotBlank() }
                                ?: UiText.StringResource(R.string.error_network_server)
                        )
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
                            errorMessage = UiText.StringResource(R.string.error_necessity_purchase_failed, response.code())
                        )
                    }
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                _uiState.update { state ->
                    state.copy(
                        updatingIds = state.updatingIds - necessityId,
                        errorMessage = UiText.StringResource(
                            R.string.error_necessity_save_connection,
                            e.localizedMessage?.takeIf { msg -> msg.isNotBlank() }
                                ?: UiText.StringResource(R.string.error_network_server)
                        )
                    )
                }
            }
        }
    }

    fun loadHouseDetails(houseId: Int, forceRefresh: Boolean = false) {
        val currentState = _uiState.value
        if (currentState.isLoadingHouseCode) return
        if (!forceRefresh && !currentState.houseCode.isNullOrBlank()) return

        viewModelScope.launch {
            _uiState.update {
                it.copy(
                    isLoadingHouseCode = true,
                    houseCodeError = null
                )
            }

            try {
                val response = houseApi.getHouseById(houseId)
                val house = response.body()

                if (response.isSuccessful && house != null) {
                    val code = house.code?.trim()?.takeIf { it.isNotEmpty() }
                    _uiState.update {
                        it.copy(
                            fetchedHouseName = house.name?.trim()?.takeIf { name -> name.isNotEmpty() }
                                ?: it.fetchedHouseName,
                            houseCode = code,
                            isLoadingHouseCode = false,
                            houseCodeError = if (code == null) {
                                UiText.StringResource(R.string.error_house_code_unavailable)
                            } else {
                                null
                            }
                        )
                    }
                } else {
                    _uiState.update {
                        it.copy(
                            isLoadingHouseCode = false,
                            houseCodeError = UiText.StringResource(
                                R.string.error_house_code_load_failed,
                                response.code()
                            )
                        )
                    }
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                _uiState.update {
                    it.copy(
                        isLoadingHouseCode = false,
                        houseCodeError = UiText.StringResource(
                            R.string.error_connection_generic,
                            e.localizedMessage?.takeIf { msg -> msg.isNotBlank() }
                                ?: UiText.StringResource(R.string.error_network_server)
                        )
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
                            errorMessage = UiText.StringResource(R.string.error_necessity_delete_failed, response.code())
                        )
                    }
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                _uiState.update { state ->
                    state.copy(
                        updatingIds = state.updatingIds - necessityId,
                        errorMessage = UiText.StringResource(
                            R.string.error_necessity_save_connection,
                            e.localizedMessage?.takeIf { msg -> msg.isNotBlank() }
                                ?: UiText.StringResource(R.string.error_network_server)
                        )
                    )
                }
            }
        }
    }

}