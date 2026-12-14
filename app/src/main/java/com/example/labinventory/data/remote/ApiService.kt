package com.example.labinventory.data.remote

import okhttp3.MultipartBody
import okhttp3.RequestBody
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.Multipart
import retrofit2.http.PATCH
import retrofit2.http.POST
import retrofit2.http.PUT
import retrofit2.http.Part
import retrofit2.http.Path
import retrofit2.http.Query

interface ApiService {

    // --- Auth ---
    @POST("auth/register")
    suspend fun register(@Body body: RegisterRequest): ApiResponse<UserDto>

    @POST("auth/login")
    suspend fun login(@Body body: LoginRequest): ApiResponse<LoginData>

    @POST("auth/refresh")
    suspend fun refreshToken(@Body body: RefreshTokenRequest): ApiResponse<TokenPairData>

    @POST("auth/logout")
    suspend fun logout(): ApiResponse<Any?>

    @GET("auth/profile")
    suspend fun getProfile(): ApiResponse<UserDto>

    @PUT("auth/profile")
    suspend fun updateProfile(@Body body: UpdateProfileRequest): ApiResponse<UserDto>

    @GET("auth/users")
    suspend fun listUsers(@Query("search") search: String? = null): ApiResponse<List<UserDto>>

    // --- Categories ---
    @GET("categories")
    suspend fun getCategories(@Query("search") search: String? = null): ApiResponse<List<CategoryDto>>

    @POST("categories")
    suspend fun createCategory(@Body body: CategoryRequest): ApiResponse<CategoryDto>

    @PUT("categories/{id}")
    suspend fun updateCategory(
        @Path("id") id: Int,
        @Body body: CategoryRequest
    ): ApiResponse<CategoryDto>

    @DELETE("categories/{id}")
    suspend fun deleteCategory(@Path("id") id: Int): ApiResponse<Any?>

    // --- Equipments ---
    @GET("equipments")
    suspend fun getEquipments(
        @Query("search") search: String? = null,
        @Query("category_id") categoryId: Int? = null
    ): ApiResponse<List<EquipmentDto>>

    @GET("equipments/{id}")
    suspend fun getEquipmentDetail(@Path("id") id: Int): ApiResponse<EquipmentDto>

    @Multipart
    @POST("equipments")
    suspend fun createEquipment(
        @Part("category_id") categoryId: RequestBody,
        @Part("name") name: RequestBody,
        @Part("serial_number") serialNumber: RequestBody?,
        @Part("description") description: RequestBody?,
        @Part("total_stock") totalStock: RequestBody,
        @Part("available_stock") availableStock: RequestBody?,
        @Part("condition") condition: RequestBody,
        @Part photo: MultipartBody.Part? = null
    ): ApiResponse<EquipmentDto>

    @Multipart
    @PUT("equipments/{id}")
    suspend fun updateEquipment(
        @Path("id") id: Int,
        @Part("category_id") categoryId: RequestBody?,
        @Part("name") name: RequestBody?,
        @Part("serial_number") serialNumber: RequestBody?,
        @Part("description") description: RequestBody?,
        @Part("total_stock") totalStock: RequestBody?,
        @Part("available_stock") availableStock: RequestBody?,
        @Part("condition") condition: RequestBody?,
        @Part photo: MultipartBody.Part? = null
    ): ApiResponse<EquipmentDto>

    @DELETE("equipments/{id}")
    suspend fun deleteEquipment(@Path("id") id: Int): ApiResponse<Any?>
