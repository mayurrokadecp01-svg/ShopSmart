package com.rgi.shopsmart.core.data.repository

import com.google.gson.Gson
import com.rgi.shopsmart.core.network.api.DummyJsonApiService
import kotlinx.coroutines.runBlocking
import okhttp3.OkHttpClient
import okhttp3.mockwebserver.MockResponse
import okhttp3.mockwebserver.MockWebServer
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Before
import org.junit.Test
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory

class AuthRepositoryImplTest {
    private lateinit var server: MockWebServer
    private lateinit var repository: AuthRepositoryImpl

    @Before fun setUp() {
        server = MockWebServer().also { it.start() }
        val api = Retrofit.Builder().baseUrl(server.url("/")).client(OkHttpClient())
            .addConverterFactory(GsonConverterFactory.create()).build()
            .create(DummyJsonApiService::class.java)
        repository = AuthRepositoryImpl(api)
    }

    @After fun tearDown() = server.shutdown()

    @Test fun `login posts credentials and maps user response`() = runBlocking {
        server.enqueue(MockResponse().setResponseCode(200).setBody(
            """{"id":1,"username":"emilys","email":"emily@dummy.test","firstName":"Emily","lastName":"Johnson","accessToken":"test-token","refreshToken":"refresh"}"""
        ))
        val user = repository.login("emilys", "emilyspass")
        assertEquals("Emily Johnson", "${user.firstName} ${user.lastName}")
        assertNotNull(user.accessToken)
        val request = server.takeRequest()
        assertEquals("POST", request.method)
        assertEquals("/auth/login", request.path)
        val body = Gson().fromJson(request.body.readUtf8(), Map::class.java)
        assertEquals("emilys", body["username"])
        assertEquals("emilyspass", body["password"])
    }

    @Test fun `login reports invalid credentials response`() {
        server.enqueue(MockResponse().setResponseCode(400).setBody("""{"message":"Invalid credentials"}"""))
        val error = runCatching { runBlocking { repository.login("wrong", "wrongpass") } }.exceptionOrNull()
        assertEquals("Username or password is incorrect. Use a DummyJSON demo account.", error?.message)
    }
}
