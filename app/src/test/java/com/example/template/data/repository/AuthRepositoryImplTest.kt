package com.example.template.data.repository

import com.example.template.core.common.Result
import com.example.template.data.remote.api.AuthApi
import com.example.template.data.remote.client.HttpClientFactory
import com.example.template.domain.model.Session
import com.example.template.domain.repository.SessionRepository
import com.google.common.truth.Truth.assertThat
import io.ktor.client.engine.mock.MockEngine
import io.ktor.client.engine.mock.respond
import io.ktor.http.HttpHeaders
import io.ktor.http.HttpStatusCode
import io.ktor.http.headersOf
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.test.runTest
import org.junit.Test

class AuthRepositoryImplTest {

    @Test
    fun login_success_persistsSession() = runTest {
        val engine = MockEngine { request ->
            assertThat(request.url.encodedPath).contains("login")
            respond(
                content = """{"token":"QpwL5tke4Pnpja7X4"}""",
                status = HttpStatusCode.OK,
                headers = headersOf(HttpHeaders.ContentType, "application/json"),
            )
        }
        val client = HttpClientFactory.create(engine)
        val authApi = AuthApi(client)
        val sessionRepo = FakeSessionRepository()
        val repo = AuthRepositoryImpl(authApi, sessionRepo)

        val result = repo.login("eve.holt@reqres.in", "cityslicka")

        assertThat(result.isSuccess).isTrue()
        val user = (result as Result.Success).data
        assertThat(user.token).isEqualTo("QpwL5tke4Pnpja7X4")
        assertThat(result.statusCode).isEqualTo(200)
        assertThat(sessionRepo.current.token).isEqualTo("QpwL5tke4Pnpja7X4")
        assertThat(sessionRepo.current.email).isEqualTo("eve.holt@reqres.in")
        assertThat(sessionRepo.current.isLoggedIn).isTrue()
        client.close()
    }

    @Test
    fun login_badRequest_returnsUnauthorized() = runTest {
        val engine = MockEngine {
            respond(
                content = """{"error":"user not found"}""",
                status = HttpStatusCode.BadRequest,
                headers = headersOf(HttpHeaders.ContentType, "application/json"),
            )
        }
        val client = HttpClientFactory.create(engine)
        val repo = AuthRepositoryImpl(AuthApi(client), FakeSessionRepository())

        val result = repo.login("bad@reqres.in", "x")

        assertThat(result.isError).isTrue()
        assertThat((result as Result.Error).statusCode).isEqualTo(400)
        client.close()
    }

    @Test
    fun register_success_savesProvidedName() = runTest {
        val engine = MockEngine {
            respond(
                content = """{"id":4,"token":"QpwL5tke4Pnpja7X4"}""",
                status = HttpStatusCode.OK,
                headers = headersOf(HttpHeaders.ContentType, "application/json"),
            )
        }
        val client = HttpClientFactory.create(engine)
        val sessionRepo = FakeSessionRepository()
        val repo = AuthRepositoryImpl(AuthApi(client), sessionRepo)

        val result = repo.register("Eve Holt", "eve.holt@reqres.in", "pistol")

        assertThat(result.isSuccess).isTrue()
        assertThat(sessionRepo.current.name).isEqualTo("Eve Holt")
        client.close()
    }

    private class FakeSessionRepository : SessionRepository {
        private val flow = MutableStateFlow(Session.Empty)
        var current: Session
            get() = flow.value
            set(value) { flow.value = value }

        override fun observeSession(): Flow<Session> = flow
        override suspend fun getSession(): Session = flow.value
        override suspend fun saveSession(token: String, email: String, name: String) {
            flow.value = Session(token, email, name, true)
        }
        override suspend fun clearSession() {
            flow.value = Session.Empty
        }
    }
}
