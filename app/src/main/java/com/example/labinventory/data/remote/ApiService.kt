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

    // --- Borrowings ---
    @GET("borrowings")
    suspend fun getBorrowings(
        @Query("search") search: String? = null,
        @Query("status") status: String? = null
    ): ApiResponse<List<BorrowingDto>>

    @GET("borrowings/{id}")
    suspend fun getBorrowingDetail(@Path("id") id: Int): ApiResponse<BorrowingDto>

    @POST("borrowings")
    suspend fun createBorrowing(@Body body: CreateBorrowingRequest): ApiResponse<BorrowingDto>

    @PUT("borrowings/{id}")
    suspend fun updateBorrowing(
        @Path("id") id: Int,
        @Body body: UpdateBorrowingRequest
    ): ApiResponse<BorrowingDto>

    @PUT("borrowings/{id}/verify")
    suspend fun verifyBorrowing(
        @Path("id") id: Int,
        @Body body: VerifyBorrowingRequest
    ): ApiResponse<BorrowingDto>

    @Multipart
    @POST("borrowings/{id}/photo")
    suspend fun uploadBorrowPhoto(
        @Path("id") id: Int,
        @Part photo: MultipartBody.Part
    ): ApiResponse<BorrowingDto>

    @Multipart
    @PUT("borrowings/{id}/return")
    suspend fun uploadReturnPhoto(
        @Path("id") id: Int,
        @Part photo: MultipartBody.Part
    ): ApiResponse<BorrowingDto>

    @DELETE("borrowings/{id}")
    suspend fun deleteBorrowingHistory(@Path("id") id: Int): ApiResponse<Any?>

    // --- Notifications ---
    @GET("notifications")
    suspend fun getNotifications(@Query("search") search: String? = null): ApiResponse<NotificationListData>

    @PATCH("notifications/{id}")
    suspend fun markNotificationRead(
        @Path("id") id: Int,
        @Body body: MarkReadRequest
    ): ApiResponse<NotificationItemDto>

    @DELETE("notifications/{id}")
    suspend fun deleteNotification(@Path("id") id: Int): ApiResponse<Any?>
}