package com.example.labinventory.data.repository

import com.example.labinventory.data.local.TokenDataStore
import com.example.labinventory.data.local.UserSession
import com.example.labinventory.data.remote.ApiResponse
import com.example.labinventory.data.remote.ApiService
import com.example.labinventory.data.remote.BorrowingDto
import com.example.labinventory.data.remote.CategoryDto
import com.example.labinventory.data.remote.CategoryRequest
import com.example.labinventory.data.remote.CreateBorrowingRequest
import com.example.labinventory.data.remote.EquipmentDto
import com.example.labinventory.data.remote.LoginData
import com.example.labinventory.data.remote.LoginRequest
import com.example.labinventory.data.remote.MarkReadRequest
import com.example.labinventory.data.remote.NotificationItemDto
import com.example.labinventory.data.remote.NotificationListData
import com.example.labinventory.data.remote.RegisterRequest
import com.example.labinventory.data.remote.UpdateBorrowingRequest
import com.example.labinventory.data.remote.UpdateProfileRequest
import com.example.labinventory.data.remote.UserDto
import com.example.labinventory.data.remote.VerifyBorrowingRequest
import kotlinx.coroutines.flow.Flow
import okhttp3.MediaType.Companion.toMediaTypeOrNull
import okhttp3.MultipartBody
import okhttp3.RequestBody
import okhttp3.RequestBody.Companion.asRequestBody
import okhttp3.RequestBody.Companion.toRequestBody
import org.json.JSONObject
import retrofit2.HttpException
import java.io.File

class LabInventoryRepository(
    private val apiService: ApiService,
    private val tokenDataStore: TokenDataStore
) {
    val sessionFlow: Flow<UserSession> = tokenDataStore.sessionFlow

    private fun textPart(value: String?): RequestBody? {
        if (value == null) return null
        return value.toRequestBody("text/plain".toMediaTypeOrNull())
    }

    private suspend fun <T> safeCall(
        block: suspend () -> ApiResponse<T>
    ): Result<T> {
        return try {
            val response = block()
            if (response.success && response.data != null) {
                Result.success(response.data)
            } else if (response.success) {
                @Suppress("UNCHECKED_CAST")
                Result.success(Unit as T)
            } else {
                Result.failure(Exception(response.message.ifBlank { "Permintaan gagal" }))
            }
        } catch (e: HttpException) {
            val errorBody = e.response()?.errorBody()?.string()
            val parsedMessage = try {
                if (!errorBody.isNullOrBlank()) {
                    JSONObject(errorBody).optString("message").takeIf { it.isNotBlank() }
                } else null
            } catch (_: Exception) {
                null
            }
            Result.failure(Exception(parsedMessage ?: "Terjadi kesalahan (${e.code()})"))
        } catch (e: Exception) {
            Result.failure(Exception(e.message ?: "Gagal terhubung ke server"))
        }
    }

    // --- Auth ---
    suspend fun login(email: String, password: String): Result<LoginData> {
        val result = safeCall { apiService.login(LoginRequest(email.trim(), password)) }
        result.getOrNull()?.let { data ->
            tokenDataStore.saveAuthSession(
                accessToken = data.accessToken,
                refreshToken = data.refreshToken,
                userId = data.user.id,
                name = data.user.name,
                nim = data.user.nim,
                email = data.user.email,
                role = data.user.role
            )
        }
        return result
    }

    suspend fun register(name: String, nim: String?, email: String, password: String): Result<UserDto> {
        return safeCall {
            apiService.register(
                RegisterRequest(
                    name = name.trim(),
                    nim = nim?.trim()?.takeIf { it.isNotBlank() },
                    email = email.trim(),
                    password = password
                )
            )
        }
    }

    suspend fun logout(): Result<Unit> {
        val callResult = safeCall { apiService.logout() }.map { Unit }
        tokenDataStore.clearSession()
        return callResult
    }

    suspend fun getProfile(): Result<UserDto> {
        val res = safeCall { apiService.getProfile() }
        res.getOrNull()?.let { tokenDataStore.updateUserProfile(it.name, it.nim) }
        return res
    }

    suspend fun updateProfile(name: String, nim: String?): Result<UserDto> {
        val res = safeCall {
            apiService.updateProfile(
                UpdateProfileRequest(
                    name = name.trim(),
                    nim = nim?.trim()?.takeIf { it.isNotBlank() }
                )
            )
        }
        res.getOrNull()?.let { tokenDataStore.updateUserProfile(it.name, it.nim) }
        return res
    }

    // --- Categories ---
    suspend fun getCategories(search: String? = null): Result<List<CategoryDto>> {
        return safeCall { apiService.getCategories(search?.takeIf { it.isNotBlank() }) }
    }

    suspend fun createCategory(name: String, description: String?): Result<CategoryDto> {
        return safeCall {
            apiService.createCategory(
                CategoryRequest(name = name.trim(), description = description?.trim())
            )
        }
    }

    suspend fun updateCategory(id: Int, name: String, description: String?): Result<CategoryDto> {
        return safeCall {
            apiService.updateCategory(
                id = id,
                body = CategoryRequest(name = name.trim(), description = description?.trim())
            )
        }
    }

    suspend fun deleteCategory(id: Int): Result<Unit> {
        return safeCall { apiService.deleteCategory(id) }.map { Unit }
    }

    // --- Equipments ---
    suspend fun getEquipments(search: String? = null, categoryId: Int? = null): Result<List<EquipmentDto>> {
        return safeCall {
            apiService.getEquipments(
                search = search?.takeIf { it.isNotBlank() },
                categoryId = categoryId?.takeIf { it > 0 }
            )
        }
    }

    suspend fun getEquipmentDetail(id: Int): Result<EquipmentDto> {
        return safeCall { apiService.getEquipmentDetail(id) }
    }

    suspend fun createEquipment(
        categoryId: Int,
        name: String,
        serialNumber: String?,
        description: String?,
        totalStock: Int,
        availableStock: Int?,
        condition: String,
        photoFile: File? = null
    ): Result<EquipmentDto> {
        val photoPart: MultipartBody.Part? = photoFile?.let { file ->
            val req = file.asRequestBody("image/jpeg".toMediaTypeOrNull())
            MultipartBody.Part.createFormData("photo", file.name, req)
        }
        return safeCall {
            apiService.createEquipment(
                categoryId = textPart(categoryId.toString())!!,
                name = textPart(name.trim())!!,
                serialNumber = textPart(serialNumber?.trim()),
                description = textPart(description?.trim()),
                totalStock = textPart(totalStock.toString())!!,
                availableStock = textPart(availableStock?.toString()),
                condition = textPart(condition.trim())!!,
                photo = photoPart
            )
        }
    }

    suspend fun updateEquipment(
        id: Int,
        categoryId: Int?,
        name: String?,
        serialNumber: String?,
        description: String?,
        totalStock: Int?,
        availableStock: Int?,
        condition: String?,
        photoFile: File? = null
    ): Result<EquipmentDto> {
        val photoPart: MultipartBody.Part? = photoFile?.let { file ->
            MultipartBody.Part.createFormData(
                "photo",
                file.name,
                file.asRequestBody("image/jpeg".toMediaTypeOrNull())
            )
        }
        return safeCall {
            apiService.updateEquipment(
                id = id,
                categoryId = textPart(categoryId?.toString()),
                name = textPart(name?.trim()),
                serialNumber = textPart(serialNumber?.trim()),
                description = textPart(description?.trim()),
                totalStock = textPart(totalStock?.toString()),
                availableStock = textPart(availableStock?.toString()),
                condition = textPart(condition?.trim()),
                photo = photoPart
            )
        }
    }

    suspend fun deleteEquipment(id: Int): Result<Unit> {
        return safeCall { apiService.deleteEquipment(id) }.map { Unit }
    }

    // --- Borrowings ---
    suspend fun getBorrowings(search: String? = null, status: String? = null): Result<List<BorrowingDto>> {
        return safeCall {
            apiService.getBorrowings(
                search = search?.takeIf { it.isNotBlank() },
                status = status?.takeIf { it.isNotBlank() && it != "ALL" }
            )
        }
    }

    suspend fun getBorrowingDetail(id: Int): Result<BorrowingDto> {
        return safeCall { apiService.getBorrowingDetail(id) }
    }

    suspend fun createBorrowing(
        equipmentId: Int,
        quantity: Int,
        borrowDate: String,
        returnDate: String,
        purpose: String?
    ): Result<BorrowingDto> {
        return safeCall {
            apiService.createBorrowing(
                CreateBorrowingRequest(
                    equipmentId = equipmentId,
                    quantity = quantity,
                    borrowDate = borrowDate.trim(),
                    returnDate = returnDate.trim(),
                    purpose = purpose?.trim()
                )
            )
        }
    }

    suspend fun updateBorrowing(
        id: Int,
        quantity: Int? = null,
        returnDate: String? = null,
        purpose: String? = null,
        status: String? = null
    ): Result<BorrowingDto> {
        return safeCall {
            apiService.updateBorrowing(
                id = id,
                body = UpdateBorrowingRequest(
                    quantity = quantity,
                    returnDate = returnDate?.trim(),
                    purpose = purpose?.trim(),
                    status = status
                )
            )
        }
    }

    suspend fun verifyBorrowing(
        id: Int,
        action: String,
        rejectionReason: String? = null
    ): Result<BorrowingDto> {
        return safeCall {
            apiService.verifyBorrowing(
                id = id,
                body = VerifyBorrowingRequest(
                    action = action.uppercase(),
                    rejectionReason = rejectionReason?.trim()
                )
            )
        }
    }

    suspend fun uploadBorrowPhoto(id: Int, photoFile: File): Result<BorrowingDto> {
        val part = MultipartBody.Part.createFormData(
            "photo",
            photoFile.name,
            photoFile.asRequestBody("image/jpeg".toMediaTypeOrNull())
        )
        return safeCall { apiService.uploadBorrowPhoto(id, part) }
    }

    suspend fun uploadReturnPhoto(id: Int, photoFile: File): Result<BorrowingDto> {
        val part = MultipartBody.Part.createFormData(
            "photo",
            photoFile.name,
            photoFile.asRequestBody("image/jpeg".toMediaTypeOrNull())
        )
        return safeCall { apiService.uploadReturnPhoto(id, part) }
    }

    suspend fun deleteBorrowingHistory(id: Int): Result<Unit> {
        return safeCall { apiService.deleteBorrowingHistory(id) }.map { Unit }
    }

    // --- Notifications ---
    suspend fun getNotifications(search: String? = null): Result<NotificationListData> {
        return safeCall { apiService.getNotifications(search?.takeIf { it.isNotBlank() }) }
    }

    suspend fun markNotificationRead(id: Int, isRead: Boolean = true): Result<NotificationItemDto> {
        return safeCall { apiService.markNotificationRead(id, MarkReadRequest(isRead)) }
    }

    suspend fun deleteNotification(id: Int): Result<Unit> {
        return safeCall { apiService.deleteNotification(id) }.map { Unit }
    }
}