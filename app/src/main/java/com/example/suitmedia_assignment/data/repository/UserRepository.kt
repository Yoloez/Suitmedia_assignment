package com.example.suitmedia_assignment.data.repository

import com.example.suitmedia_assignment.data.model.UsersResponse
import com.example.suitmedia_assignment.data.remote.NetworkModule
import com.example.suitmedia_assignment.data.remote.ReqResApiService

interface UserRepository {
    suspend fun getUsers(page: Int, perPage: Int = 10): UsersResponse
}

class DefaultUserRepository(
    private val apiService: ReqResApiService = NetworkModule.apiService
) : UserRepository {
    override suspend fun getUsers(page: Int, perPage: Int): UsersResponse {
        return apiService.getUsers(page = page, perPage = perPage)
    }
}
