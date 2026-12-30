package com.example.suitmedia_assignment.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.suitmedia_assignment.data.model.User
import com.example.suitmedia_assignment.data.repository.DefaultUserRepository
import com.example.suitmedia_assignment.data.repository.UserRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class UsersUiState(
    val users: List<User> = emptyList(),
    val currentPage: Int = 0,
    val totalPages: Int = 1,
    val isInitialLoading: Boolean = false,
    val isRefreshing: Boolean = false,
    val isLoadingMore: Boolean = false,
    val errorMessage: String? = null,
    val paginationErrorMessage: String? = null
) {
    val hasMorePages: Boolean
        get() = currentPage < totalPages

    val isEmpty: Boolean
        get() = !isInitialLoading && !isRefreshing && errorMessage == null && users.isEmpty()
}

class UsersViewModel(
    private val repository: UserRepository = DefaultUserRepository()
) : ViewModel() {

    companion object {
        const val DEFAULT_PER_PAGE = 10

        fun factory(repository: UserRepository = DefaultUserRepository()): ViewModelProvider.Factory {
            return object : ViewModelProvider.Factory {
                @Suppress("UNCHECKED_CAST")
                override fun <T : ViewModel> create(modelClass: Class<T>): T {
                    return UsersViewModel(repository) as T
                }
            }
        }
    }

    private val _uiState = MutableStateFlow(UsersUiState())
    val uiState: StateFlow<UsersUiState> = _uiState.asStateFlow()

    init {
        loadFirstPage(isRefresh = false)
    }

    fun refresh() {
        loadFirstPage(isRefresh = true)
    }

    fun retry() {
        loadFirstPage(isRefresh = false)
    }

    private fun loadFirstPage(isRefresh: Boolean) {
        val current = _uiState.value
        if (current.isInitialLoading || current.isRefreshing) return

        viewModelScope.launch {
            _uiState.update {
                it.copy(
                    isInitialLoading = !isRefresh && it.users.isEmpty(),
                    isRefreshing = isRefresh,
                    errorMessage = null,
                    paginationErrorMessage = null
                )
            }

            try {
                val response = repository.getUsers(page = 1, perPage = DEFAULT_PER_PAGE)
                _uiState.update {
                    it.copy(
                        users = response.data,
                        currentPage = response.page,
                        totalPages = response.totalPages,
                        isInitialLoading = false,
                        isRefreshing = false,
                        isLoadingMore = false,
                        errorMessage = null,
                        paginationErrorMessage = null
                    )
                }
            } catch (e: Exception) {
                _uiState.update {
                    it.copy(
                        isInitialLoading = false,
                        isRefreshing = false,
                        errorMessage = if (it.users.isEmpty()) {
                            e.localizedMessage ?: "Failed to load users"
                        } else {
                            null
                        },
                        paginationErrorMessage = if (it.users.isNotEmpty()) {
                            e.localizedMessage ?: "Failed to refresh users"
                        } else {
                            null
                        }
                    )
                }
            }
        }
    }

    fun loadNextPage() {
        val current = _uiState.value
        if (current.isInitialLoading || current.isRefreshing || current.isLoadingMore) return
        if (!current.hasMorePages || current.currentPage == 0) return

        val nextPage = current.currentPage + 1
        viewModelScope.launch {
            _uiState.update {
                it.copy(
                    isLoadingMore = true,
                    paginationErrorMessage = null
                )
            }

            try {
                val response = repository.getUsers(page = nextPage, perPage = DEFAULT_PER_PAGE)
                _uiState.update { state ->
                    val existingIds = state.users.map { it.id }.toSet()
                    val newUsers = response.data.filterNot { it.id in existingIds }
                    state.copy(
                        users = state.users + newUsers,
                        currentPage = response.page,
                        totalPages = response.totalPages,
                        isLoadingMore = false,
                        paginationErrorMessage = null
                    )
                }
            } catch (e: Exception) {
                _uiState.update {
                    it.copy(
                        isLoadingMore = false,
                        paginationErrorMessage = e.localizedMessage ?: "Failed to load more users"
                    )
                }
            }
        }
    }
}
