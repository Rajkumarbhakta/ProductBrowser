package com.rkexus.ui.screens.product_details

import com.rkexus.network.ApiService
import io.ktor.client.HttpClient
import io.ktor.client.engine.mock.MockEngine
import io.ktor.client.engine.mock.respond
import io.ktor.client.plugins.contentnegotiation.ContentNegotiation
import io.ktor.http.HttpHeaders
import io.ktor.http.HttpStatusCode
import io.ktor.http.headersOf
import io.ktor.serialization.kotlinx.json.json
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.runTest
import kotlinx.serialization.json.Json
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue
import kotlin.test.assertNotNull

@OptIn(ExperimentalCoroutinesApi::class)
class ProductDetailsRepositoryTest {

    private fun createApiService(engine: MockEngine): ApiService {
        val client = HttpClient(engine) {
            install(ContentNegotiation) {
                json(Json {
                    ignoreUnknownKeys = true
                    prettyPrint = true
                    isLenient = true
                })
            }
        }
        return ApiService(client)
    }

    @Test
    fun `loadProductDetails success updates state with product data`() = runTest {
        val mockJson = """
            {
              "id": 1,
              "title": "Essence Mascara Lash Princess",
              "description": "The Essence Mascara Lash Princess is a popular mascara known for its volumizing and lengthening effects.",
              "price": 9.99,
              "brand": "Essence"
            }
        """.trimIndent()

        val engine = MockEngine { request ->
            // Verify correct endpoint was called
            assertEquals("/products/1", request.url.encodedPath)
            
            respond(
                content = mockJson,
                status = HttpStatusCode.OK,
                headers = headersOf(HttpHeaders.ContentType, "application/json")
            )
        }
        
        val apiService = createApiService(engine)
        val repository = ProductDetailsRepository(apiService)

        // Initial state should be empty/loading=false
        assertTrue(repository.productDetails.value.data == null)
        assertFalse(repository.productDetails.value.isLoading)

        // Execute
        repository.loadProductDetails(1)

        // Verify updated state
        val state = repository.productDetails.value
        assertFalse(state.isLoading)
        val product = state.data
        assertNotNull(product)
        assertEquals(1, product.id)
        assertEquals("Essence Mascara Lash Princess", product.title)
        assertEquals(9.99, product.price)
        assertEquals("Essence", product.brand)
    }

    @Test
    fun `loadProductDetails HTTP error updates state with error message`() = runTest {
        val engine = MockEngine { request ->
            respond(
                content = "Product not found",
                status = HttpStatusCode.NotFound
            )
        }
        
        val apiService = createApiService(engine)
        val repository = ProductDetailsRepository(apiService)

        // Execute
        repository.loadProductDetails(999)

        // Verify error state
        val state = repository.productDetails.value
        assertFalse(state.isLoading)
        assertTrue(state.data == null)
        
        val errorMessage = state.error
        assertNotNull(errorMessage)
        assertTrue(errorMessage.contains("404") || errorMessage.contains("Not Found") || errorMessage.contains("error", ignoreCase = true))
    }
}
