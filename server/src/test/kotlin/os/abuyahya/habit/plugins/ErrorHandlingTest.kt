package os.abuyahya.habit.plugins

import io.ktor.client.call.*
import io.ktor.client.request.*
import io.ktor.http.*
import os.abuyahya.habit.api.ApiError
import os.abuyahya.habit.api.ErrorCodes
import os.abuyahya.habit.testApp
import kotlin.test.Test
import kotlin.test.assertEquals

class ErrorHandlingTest {
    @Test
    fun unknownRouteReturnsApiError() = testApp { client ->
        val response = client.get("/api/v1/does-not-exist")
        assertEquals(HttpStatusCode.NotFound, response.status)
        assertEquals(ErrorCodes.NOT_FOUND, response.body<ApiError>().code)
    }

    @Test
    fun rootPathIsNotAPage() = testApp { client ->
        // The wizard's "Hello, Ktor!" demo route is gone.
        assertEquals(HttpStatusCode.NotFound, client.get("/").status)
    }
}
