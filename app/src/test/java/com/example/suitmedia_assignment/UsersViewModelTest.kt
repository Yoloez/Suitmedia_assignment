package com.example.suitmedia_assignment

import com.example.suitmedia_assignment.data.model.User
import com.example.suitmedia_assignment.data.model.UsersResponse
import com.example.suitmedia_assignment.data.repository.UserRepository
import com.example.suitmedia_assignment.ui.viewmodel.UsersViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class UsersViewModelTest {

    private val testDispatcher = StandardTestDispatcher()

    @Before
    fun setUp() {
        Dispatchers.setMain(testDispatcher)
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun `loads initial page, paginates next page, and resets on refresh`() = runTest {
        val fakeRepo = object : UserRepository {
            override suspend fun getUsers(page: Int, perPage: Int): UsersResponse {
                return when (page) {
                    1 -> UsersResponse(
                        page = 1,
                        perPage = perPage,
                        total = 3,
                        totalPages = 2,
                        data = listOf(
                            User(1, "george@reqres.in", "George", "Bluth", ""),
                            User(2, "janet@reqres.in", "Janet", "Weaver", "")
                        )
                    )
                    2 -> UsersResponse(
                        page = 2,
                        perPage = perPage,
                        total = 3,
                        totalPages = 2,
                        data = listOf(
                            User(3, "emma@reqres.in", "Emma", "Wong", "")
                        )
                    )
                    else -> UsersResponse(page, perPage, 3, 2, emptyList())
                }
            }
        }

        val viewModel = UsersViewModel(fakeRepo)
        advanceUntilIdle()

        assertEquals(2, viewModel.uiState.value.users.size)
        assertEquals(1, viewModel.uiState.value.currentPage)
        assertTrue(viewModel.uiState.value.hasMorePages)
        assertFalse(viewModel.uiState.value.isEmpty)

        viewModel.loadNextPage()
        advanceUntilIdle()

        assertEquals(3, viewModel.uiState.value.users.size)
        assertEquals(2, viewModel.uiState.value.currentPage)
        assertFalse(viewModel.uiState.value.hasMorePages)

        viewModel.refresh()
        advanceUntilIdle()

        assertEquals(2, viewModel.uiState.value.users.size)
        assertEquals(1, viewModel.uiState.value.currentPage)
        assertTrue(viewModel.uiState.value.hasMorePages)
    }

    @Test
    fun `empty response sets isEmpty state`() = runTest {
        val emptyRepo = object : UserRepository {
            override suspend fun getUsers(page: Int, perPage: Int): UsersResponse {
                return UsersResponse(page = 1, perPage = perPage, total = 0, totalPages = 0, data = emptyList())
            }
        }

        val viewModel = UsersViewModel(emptyRepo)
        advanceUntilIdle()

        assertTrue(viewModel.uiState.value.isEmpty)
        assertNull(viewModel.uiState.value.errorMessage)
    }

    @Test
    fun `network failure exposes error message and recovers on retry`() = runTest {
        var shouldFail = true
        val flakyRepo = object : UserRepository {
            override suspend fun getUsers(page: Int, perPage: Int): UsersResponse {
                if (shouldFail) throw IllegalStateException("No internet")
                return UsersResponse(
                    page = 1,
                    perPage = perPage,
                    total = 1,
                    totalPages = 1,
                    data = listOf(User(1, "george@reqres.in", "George", "Bluth", ""))
                )
            }
        }

        val viewModel = UsersViewModel(flakyRepo)
        advanceUntilIdle()

        assertNotNull(viewModel.uiState.value.errorMessage)
        assertFalse(viewModel.uiState.value.isEmpty)

        shouldFail = false
        viewModel.retry()
        advanceUntilIdle()

        assertNull(viewModel.uiState.value.errorMessage)
        assertEquals(1, viewModel.uiState.value.users.size)
    }
}
