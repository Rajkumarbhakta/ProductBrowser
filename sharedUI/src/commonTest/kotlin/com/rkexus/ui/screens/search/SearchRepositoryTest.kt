package com.rkexus.ui.screens.search

import com.rkexus.db.PerfManager
import com.rkexus.models.ProductList
import com.rkexus.network.ApiService
import com.rkexus.network.NetworkResponse
import com.russhwolf.settings.MapSettings
import com.russhwolf.settings.Settings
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


@OptIn(ExperimentalCoroutinesApi::class)
class SearchRepositoryTest {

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

    private fun createPerfManager(): PerfManager {
        // MapSettings is an in-memory implementation of Settings provided by russhwolf for testing
        return PerfManager(MapSettings())
    }

    @Test
    fun `saveSearchQuery updates history and setting correctly`() = runTest {
        val engine = MockEngine { respond("") }
        val apiService = createApiService(engine)
        val perfManager = createPerfManager()
        val repository = SearchRepository(apiService, perfManager)

        // Should be empty initially
        assertTrue(repository.searchHistory.value.isEmpty())

        // Save a query
        repository.saveSearchQuery("apple")
        assertEquals(listOf("apple"), repository.searchHistory.value)
        assertEquals(listOf("apple"), perfManager.getSearchHistory())

        // Save another query
        repository.saveSearchQuery("banana")
        assertEquals(listOf("banana", "apple"), repository.searchHistory.value)

        // Save existing query (should move to top)
        repository.saveSearchQuery("apple")
        assertEquals(listOf("apple", "banana"), repository.searchHistory.value)

        // Test limit (should keep only 10)
        for (i in 1..15) {
            repository.saveSearchQuery("item$i")
        }
        assertEquals(10, repository.searchHistory.value.size)
        assertEquals("item15", repository.searchHistory.value.first())
    }

    @Test
    fun `removeSearchQuery removes specific query from history`() = runTest {
        val engine = MockEngine { respond("") }
        val apiService = createApiService(engine)
        val perfManager = createPerfManager()
        val repository = SearchRepository(apiService, perfManager)

        repository.saveSearchQuery("apple")
        repository.saveSearchQuery("banana")
        repository.saveSearchQuery("orange")

        repository.removeSearchQuery("banana")
        
        assertEquals(listOf("orange", "apple"), repository.searchHistory.value)
        assertEquals(listOf("orange", "apple"), perfManager.getSearchHistory())
    }

    @Test
    fun `clearSearchHistory clears all history`() = runTest {
        val engine = MockEngine { respond("") }
        val apiService = createApiService(engine)
        val perfManager = createPerfManager()
        val repository = SearchRepository(apiService, perfManager)

        repository.saveSearchQuery("apple")
        repository.saveSearchQuery("banana")

        repository.clearSearchHistory()
        
        assertTrue(repository.searchHistory.value.isEmpty())
        assertTrue(perfManager.getSearchHistory().isEmpty())
    }

    @Test
    fun `loadSearchResult success updates state and history`() = runTest {
        val mockJson = """
            {
              "products": [
                {
                  "id": 1,
                  "title": "Test Product"
                }
              ],
              "total": 1,
              "skip": 0,
              "limit": 1
            }
        """.trimIndent()

        val engine = MockEngine { request ->
            respond(
                content = mockJson,
                status = HttpStatusCode.OK,
                headers = headersOf(HttpHeaders.ContentType, "application/json")
            )
        }
        val apiService = createApiService(engine)
        val perfManager = createPerfManager()
        val repository = SearchRepository(apiService, perfManager)

        repository.loadSearchResult("test query")

        // Check history
        assertEquals(listOf("test query"), repository.searchHistory.value)

        // Check state
        val state = repository.searchResult.value
        assertFalse(state.isLoading)
        assertTrue(state.data != null)
        assertEquals(1, state.data?.products?.size)
        assertEquals("Test Product", state.data?.products?.first()?.title)
    }

    @Test
    fun `loadSearchResult HTTP error updates error state`() = runTest {
        val engine = MockEngine { request ->
            respond(
                content = "Not Found",
                status = HttpStatusCode.NotFound
            )
        }
        val apiService = createApiService(engine)
        val perfManager = createPerfManager()
        val repository = SearchRepository(apiService, perfManager)

        repository.loadSearchResult("test query")

        val state = repository.searchResult.value
        assertFalse(state.isLoading)
        assertTrue(state.error != null)
        assertTrue(state.error!!.contains("Not Found") || state.error!!.contains("404"))
    }
    
    @Test
    fun `loadCategoryList success updates state`() = runTest {
        val mockJson = """
            [
              "beauty",
              "fragrances",
              "furniture"
            ]
        """.trimIndent()

        val engine = MockEngine { request ->
            respond(
                content = mockJson,
                status = HttpStatusCode.OK,
                headers = headersOf(HttpHeaders.ContentType, "application/json")
            )
        }
        val apiService = createApiService(engine)
        val perfManager = createPerfManager()
        val repository = SearchRepository(apiService, perfManager)

        repository.loadCategoryList()

        val state = repository.categoryList.value
        assertFalse(state.isLoading)
        assertTrue(state.data != null)
        assertEquals(3, state.data?.size)
        assertEquals("beauty", state.data?.get(0))
    }
}
