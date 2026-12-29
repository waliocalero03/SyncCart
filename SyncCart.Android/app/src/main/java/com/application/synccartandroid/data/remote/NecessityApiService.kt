package com.application.synccartandroid.data.remote

import kotlinx.serialization.ExperimentalSerializationApi
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.JsonNames
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.Query
import retrofit2.http.PATCH
import retrofit2.http.Path

object NecessityStates {
    // Ajusta estos números a los IDs reales de tu tabla de estados en la BD
    const val PENDING = 1
    const val PURCHASED = 2
}

@OptIn(ExperimentalSerializationApi::class)
@Serializable
data class NecessityResponseDto(
    @SerialName("id_Necessity")
    @JsonNames("Id_Necessity", "id_necessity", "idNecessity")
    val idNecessity: Int,

    @SerialName("name")
    @JsonNames("Name")
    val name: String = "",

    @SerialName("date_Created")
    @JsonNames("Date_Created", "date_created", "dateCreated")
    val dateCreated: String = "",

    @SerialName("id_State")
    @JsonNames("Id_State", "id_state", "idState")
    val idState: Int = NecessityStates.PENDING,

    @SerialName("stateName")
    @JsonNames("StateName", "state_name")
    val stateName: String? = null,

    @SerialName("id_CreationUser")
    @JsonNames("Id_CreationUser", "id_creation_user", "idCreationUser")
    val idCreationUser: Int = 0,

    @SerialName("creationUserEmail")
    @JsonNames("CreationUserEmail", "creation_user_email")
    val creationUserEmail: String? = null,

    @SerialName("id_User_Get")
    @JsonNames("Id_User_Get", "id_user_get", "idUserGet")
    val idUserGet: Int? = null,

    @SerialName("userGetEmail")
    @JsonNames("UserGetEmail", "user_get_email")
    val userGetEmail: String? = null,

    @SerialName("id_House")
    @JsonNames("Id_House", "id_house", "idHouse")
    val idHouse: Int = 0,

    @SerialName("houseName")
    @JsonNames("HouseName", "house_name")
    val houseName: String? = null
) {
    val isPurchased: Boolean
        get() = idState == NecessityStates.PURCHASED
}

@Serializable
data class CreateNecessityRequest(
    @SerialName("Name") val name: String,
    @SerialName("Id_State") val idState: Int,
    @SerialName("Id_CreationUser") val idCreationUser: Int,
    @SerialName("Id_House") val idHouse: Int
)

interface NecessityApiService {
    // Cambia "api/necessity" si tu controlador en .NET tiene otra ruta
    @GET("api/necessities")
    suspend fun getNecessities(
        @Query("idHouse") idHouse: Int?
    ): Response<List<NecessityResponseDto>>

    @POST("api/necessities")
    suspend fun createNecessity(
        @Body request: CreateNecessityRequest
    ): Response<NecessityResponseDto>

    @PATCH("api/Necessities/{id}/assign")
    suspend fun assignUser(
        @Path("id") id: Int,
        @Body idUserGet: Int
    ): Response<Unit>

    @DELETE("api/Necessities/{id}")
    suspend fun deleteNecessity(
        @Path("id") id: Int
    ): Response<Unit>

}