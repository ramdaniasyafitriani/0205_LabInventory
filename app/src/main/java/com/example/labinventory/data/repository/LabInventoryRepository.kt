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
}