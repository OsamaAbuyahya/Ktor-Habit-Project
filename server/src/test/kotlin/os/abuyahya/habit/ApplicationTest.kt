package os.abuyahya.habit

import io.ktor.client.call.*
import io.ktor.client.request.*
import io.ktor.client.statement.*
import io.ktor.http.*
import os.abuyahya.habit.api.ApiError
import os.abuyahya.habit.api.ErrorCodes
import os.abuyahya.habit.api.HealthResponse
import kotlin.test.*

class ApplicationTest {

    @Test
    fun testRoot() = testApp { client ->
        val response = client.get("/")
        assertEquals(HttpStatusCode.OK, response.status)
        assertEquals("Hello, Ktor!", response.bodyAsText())
    }

    @Test
    fun testHealth() = testApp { client ->
        val response = client.get("/health")
        assertEquals(HttpStatusCode.OK, response.status)
        assertEquals(HealthResponse("UP"), response.body())
    }

    @Test
    fun unknownRouteReturnsApiError() = testApp { client ->
        val response = client.get("/api/v1/does-not-exist")
        assertEquals(HttpStatusCode.NotFound, response.status)
        assertEquals(ErrorCodes.NOT_FOUND, response.body<ApiError>().code)
    }
}
