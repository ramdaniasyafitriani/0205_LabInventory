package com.example.labinventory.data.remote

import com.google.gson.annotations.SerializedName

data class ApiResponse<T>(
    @SerializedName("success") val success: Boolean = false,
    @SerializedName("message") val message: String = "",
    @SerializedName("data") val data: T? = null
)

// --- Auth ---
data class LoginRequest(
    @SerializedName("email") val email: String,
    @SerializedName("password") val password: String
)

data class RegisterRequest(
    @SerializedName("name") val name: String,
    @SerializedName("nim") val nim: String?,
    @SerializedName("email") val email: String,
    @SerializedName("password") val password: String
)

data class RefreshTokenRequest(
    @SerializedName("refreshToken") val refreshToken: String
)

data class UpdateProfileRequest(
    @SerializedName("name") val name: String,
    @SerializedName("nim") val nim: String?
)

data class UserDto(
    @SerializedName("id") val id: Int,
    @SerializedName("name") val name: String,
    @SerializedName("nim") val nim: String? = null,
    @SerializedName("email") val email: String,
    @SerializedName("role") val role: String,
    @SerializedName("created_at") val createdAt: String? = null
)

data class LoginData(
    @SerializedName("accessToken") val accessToken: String,
    @SerializedName("refreshToken") val refreshToken: String,
    @SerializedName("user") val user: UserDto
)

data class TokenPairData(
    @SerializedName("accessToken") val accessToken: String,
    @SerializedName("refreshToken") val refreshToken: String
)

// --- Category ---
data class CategoryRequest(
    @SerializedName("name") val name: String,
    @SerializedName("description") val description: String? = null
)

data class CategoryDto(
    @SerializedName("id") val id: Int,
    @SerializedName("name") val name: String,
    @SerializedName("description") val description: String? = null,
    @SerializedName("total_equipments") val totalEquipments: Int = 0,
    @SerializedName("created_at") val createdAt: String? = null
)

// --- Equipment ---
data class EquipmentDto(
    @SerializedName("id") val id: Int,
    @SerializedName("category_id") val categoryId: Int,
    @SerializedName("category_name") val categoryName: String? = null,
    @SerializedName("name") val name: String,
    @SerializedName("serial_number") val serialNumber: String? = null,
    @SerializedName("description") val description: String? = null,
    @SerializedName("total_stock") val totalStock: Int = 0,
    @SerializedName("available_stock") val availableStock: Int = 0,
    @SerializedName("condition") val condition: String = "Baik",
    @SerializedName("photo_path") val photoPath: String? = null,
    @SerializedName("created_at") val createdAt: String? = null
)
