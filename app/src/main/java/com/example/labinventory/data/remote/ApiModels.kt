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

// --- Borrowing ---
data class CreateBorrowingRequest(
    @SerializedName("equipment_id") val equipmentId: Int,
    @SerializedName("quantity") val quantity: Int,
    @SerializedName("borrow_date") val borrowDate: String,
    @SerializedName("return_date") val returnDate: String,
    @SerializedName("purpose") val purpose: String? = null
)

data class UpdateBorrowingRequest(
    @SerializedName("quantity") val quantity: Int? = null,
    @SerializedName("return_date") val returnDate: String? = null,
    @SerializedName("purpose") val purpose: String? = null,
    @SerializedName("status") val status: String? = null
)

data class VerifyBorrowingRequest(
    @SerializedName("action") val action: String, // "APPROVE" atau "REJECT"
    @SerializedName("rejection_reason") val rejectionReason: String? = null
)

data class BorrowingDto(
    @SerializedName("id") val id: Int,
    @SerializedName("user_id") val userId: Int,
    @SerializedName("borrower_name") val borrowerName: String? = null,
    @SerializedName("borrower_nim") val borrowerNim: String? = null,
    @SerializedName("equipment_id") val equipmentId: Int,
    @SerializedName("equipment_name") val equipmentName: String? = null,
    @SerializedName("equipment_photo") val equipmentPhoto: String? = null,
    @SerializedName("admin_id") val adminId: Int? = null,
    @SerializedName("admin_name") val adminName: String? = null,
    @SerializedName("quantity") val quantity: Int = 1,
    @SerializedName("borrow_date") val borrowDate: String,
    @SerializedName("return_date") val returnDate: String,
    @SerializedName("actual_return_date") val actualReturnDate: String? = null,
    @SerializedName("purpose") val purpose: String? = null,
    @SerializedName("status") val status: String = "PENDING",
    @SerializedName("rejection_reason") val rejectionReason: String? = null,
    @SerializedName("photo_borrow_path") val photoBorrowPath: String? = null,
    @SerializedName("photo_return_path") val photoReturnPath: String? = null,
    @SerializedName("created_at") val createdAt: String? = null
)

// --- Notification ---
data class NotificationItemDto(
    @SerializedName("id") val id: Int,
    @SerializedName("user_id") val userId: Int,
    @SerializedName("borrowing_id") val borrowingId: Int? = null,
    @SerializedName("title") val title: String,
    @SerializedName("message") val message: String,
    @SerializedName("type") val type: String,
    @SerializedName("is_read") val isRead: Boolean = false,
    @SerializedName("created_at") val createdAt: String? = null
)

data class NotificationListData(
    @SerializedName("unread_count") val unreadCount: Int = 0,
    @SerializedName("items") val items: List<NotificationItemDto> = emptyList()
)

data class MarkReadRequest(
    @SerializedName("is_read") val isRead: Boolean = true
)