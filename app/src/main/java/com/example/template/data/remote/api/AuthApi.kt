package com.example.template.data.remote.api

import com.example.template.core.common.AppError
import com.example.template.core.common.Result
import com.example.template.data.remote.dto.ErrorResponse
import com.example.template.data.remote.dto.LoginRequest
import com.example.template.data.remote.dto.LoginResponse
import com.example.template.data.remote.dto.RegisterRequest
import com.example.template.data.remote.dto.RegisterResponse
import io.ktor.client.HttpClient
import io.ktor.client.call.body
import io.ktor.client.plugins.ClientRequestException
import io.ktor.client.plugins.HttpRequestTimeoutException
import io.ktor.client.plugins.ServerResponseException
import io.ktor.client.request.post
import io.ktor.client.request.setBody
import io.ktor.client.statement.HttpResponse
import io.ktor.http.HttpStatusCode
import java.io.IOException
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class AuthApi @Inject constructor(
    private val client: HttpClient,
) {
    suspend fun login(email: String, password: String): Result<LoginResponse> =
        safeApiCall {
            client.post("login") {
                setBody(LoginRequest(email = email, password = password))
            }
        }

    suspend fun register(email: String, password: String): Result<RegisterResponse> =
        safeApiCall {
            client.post("register") {
                setBody(RegisterRequest(email = email, password = password))
            }
        }

    private suspend inline fun <reified T> safeApiCall(
        crossinline block: suspend () -> HttpResponse,
    ): Result<T> = try {
        val response = block()
        Result.Success(
            data = response.body(),
            statusCode = response.status.value,
        )
    } catch (e: ClientRequestException) {
        val statusCode = e.response.status.value
        val message = runCatching { e.response.body<ErrorResponse>().error }.getOrNull()
        val friendlyMessage = when {
            message?.contains("Only defined users", ignoreCase = true) == true ->
                "ReqRes only allows registration for eve.holt@reqres.in. Use that email and try again."
            message?.contains("user not found", ignoreCase = true) == true ->
                "User not found. Use demo email eve.holt@reqres.in."
            else -> message
        }
        val error = when (e.response.status) {
            HttpStatusCode.BadRequest, HttpStatusCode.Unauthorized ->
                AppError.Unauthorized(
                    message = friendlyMessage ?: "Invalid credentials.",
                    statusCode = statusCode,
                )
            else -> AppError.Unknown(
                message = friendlyMessage ?: e.message ?: "Request failed.",
                statusCode = statusCode,
            )
        }
        Result.Error(error = error, statusCode = statusCode)
    } catch (e: ServerResponseException) {
        val statusCode = e.response.status.value
        Result.Error(
            error = AppError.Unknown(
                message = e.message ?: "Server error.",
                statusCode = statusCode,
            ),
            statusCode = statusCode,
        )
    } catch (e: HttpRequestTimeoutException) {
        Result.Error(
            error = AppError.Network(
                message = e.message ?: "Request timed out.",
                statusCode = null,
            ),
        )
    } catch (e: IOException) {
        Result.Error(
            error = AppError.Network(e.message ?: "Network error. Check your connection."),
        )
    } catch (e: Exception) {
        Result.Error(
            error = AppError.Unknown(e.message ?: "Something went wrong."),
        )
    }
}
