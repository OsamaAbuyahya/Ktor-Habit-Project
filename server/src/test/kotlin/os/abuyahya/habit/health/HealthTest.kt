package os.abuyahya.habit.health

import io.ktor.client.call.*
import io.ktor.client.request.*
import io.ktor.http.*
import os.abuyahya.habit.api.ApiRoutes
import os.abuyahya.habit.api.HealthResponse
import os.abuyahya.habit.testApp
import kotlin.test.Test
import kotlin.test.assertEquals

class HealthTest {
    @Test
    fun healthIsUpWhenDatabaseAnswers() = testApp { client ->
        val response = client.get(ApiRoutes.HEALTH)
        assertEquals(HttpStatusCode.OK, response.status)
        assertEquals(HealthResponse("UP"), response.body())
    }
}
