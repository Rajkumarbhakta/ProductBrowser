package com.rkexus.ui.screens.productlist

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
class ProductListRepositoryTest {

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
    fun `loadCategoryList success updates state with categories`() = runTest {
        val mockJson = """
            [
              "beauty",
              "fragrances",
              "furniture",
              "groceries"
            ]
        """.trimIndent()

        val engine = MockEngine { request ->
            assertEquals("/products/category-list", request.url.encodedPath)
            
            respond(
                content = mockJson,
                status = HttpStatusCode.OK,
                headers = headersOf(HttpHeaders.ContentType, "application/json")
            )
        }
        
        val apiService = createApiService(engine)
        val repository = ProductListRepository(apiService)

        // Initial state
        assertTrue(repository.categoryList.value.data == null)

        // Execute load
        repository.loadCategoryList()

        // Verify updated state
        val state = repository.categoryList.value
        assertFalse(state.isLoading)
        
        val categories = state.data
        assertNotNull(categories)
        assertEquals(4, categories.size)
        assertEquals("beauty", categories[0])
        assertEquals("groceries", categories[3])
    }

    @Test
    fun `loadCategoryList HTTP error updates state with error`() = runTest {
        val engine = MockEngine { request ->
            respond(
                content = "Server Error",
                status = HttpStatusCode.InternalServerError
            )
        }
        
        val apiService = createApiService(engine)
        val repository = ProductListRepository(apiService)

        repository.loadCategoryList()

        val state = repository.categoryList.value
        assertFalse(state.isLoading)
        assertTrue(state.data == null)
        assertTrue(state.error != null)
    }
    
    @Test
    fun `changeCategory updates selectedCategory state`() = runTest {
        val engine = MockEngine { respond("") }
        val apiService = createApiService(engine)
        val repository = ProductListRepository(apiService)
        
        // Initial default category should be "All"
        assertEquals("All", repository.selectedCategory.value)
        
        repository.changeCategory("smartphones")
        
        assertEquals("smartphones", repository.selectedCategory.value)
        
        repository.changeCategory("laptops")
        
        assertEquals("laptops", repository.selectedCategory.value)
    }
}
