package com.application.synccartandroid.data.remote

import kotlinx.serialization.ExperimentalSerializationApi
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonNames
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.ResponseBody
import retrofit2.Response
import retrofit2.Retrofit
import retrofit2.converter.kotlinx.serialization.asConverterFactory
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.PUT
import retrofit2.http.Path
import retrofit2.http.Query

@Serializable
data class CreateUserRequest(
    @SerialName("Email") val email: String,
    @SerialName("Password") val password: String
)

@Serializable
data class LoginRequest(
    @SerialName("Email") val email: String,
    @SerialName("Password") val password: String
)

@Serializable
data class UpdateUserRequest(
    @SerialName("Email") val email: String? = null,
    @SerialName("Password") val password: String? = null,
    @SerialName("Id_House") val idHouse: Int? = null
)

@OptIn(ExperimentalSerializationApi::class)
@Serializable
data class UserDto(
    @SerialName("id")
    @JsonNames("Id", "id_User", "Id_User", "id_user")
    val id: Int,
    @SerialName("email")
    @JsonNames("Email")
    val email: String? = null,
    @SerialName("id_House")
    @JsonNames("Id_House", "idHouse", "id_house")
    val idHouse: Int? = null
)

@OptIn(ExperimentalSerializationApi::class)
@Serializable
data class HouseDto(
    @SerialName("id")
    @JsonNames("Id", "id_House", "Id_House", "id_house")
    val id: Int,
    @SerialName("name")
    @JsonNames("Name")
    val name: String? = null,
    @SerialName("code")
    @JsonNames("Code")
    val code: String? = null
)

@Serializable
data class CreateHouseRequest(
    @SerialName("Name") val name: String
)

interface UserApiService {
    @GET("api/user")
    suspend fun checkUserByEmail(
        @Query("email") email: String
    ): Response<ResponseBody>

    @POST("api/user")
    suspend fun createUser(
        @Body request: CreateUserRequest
    ): Response<ResponseBody>

    @POST("api/user/login")
    suspend fun login(
        @Body request: LoginRequest
    ): Response<ResponseBody>

    @PUT("api/user/update/{id}")
    suspend fun updateUser(
        @Path("id") userId: Int,
        @Body request: UpdateUserRequest
    ): Response<ResponseBody>
}

interface HouseApiService {
    @GET("api/house/{id}")
    suspend fun getHouseById(
        @Path("id") houseId: Int
    ): Response<HouseDto>

    // Corresponde a [HttpGet("code")] en api/house -> api/house/code?code=...
    @GET("api/house/code")
    suspend fun getHouseByCode(
        @Query("code") code: String
    ): Response<HouseDto>

    // Listo para cuando conectes el endpoint de crear casa nueva
    @POST("api/house")
    suspend fun createHouse(
        @Body request: CreateHouseRequest
    ): Response<HouseDto>
}

@OptIn(ExperimentalSerializationApi::class)
object ApiClient {
    // Cambia el puerto por el de tu servidor (debe terminar siempre en "/")
    private const val BASE_URL = "http://192.168.1.19/SyncCart/"

    val json = Json {
        ignoreUnknownKeys = true
        explicitNulls = false
    }

    private val retrofit: Retrofit by lazy {
        Retrofit.Builder()
            .baseUrl(BASE_URL)
            .addConverterFactory(json.asConverterFactory("application/json".toMediaType()))
            .build()
    }

    val userApi: UserApiService by lazy {
        retrofit.create(UserApiService::class.java)
    }

    val houseApi: HouseApiService by lazy {
        retrofit.create(HouseApiService::class.java)
    }

    val necessityApi: NecessityApiService by lazy {
        retrofit.create(NecessityApiService::class.java)
    }
}