package com.example.suitmedia_assignment.data.remote

import com.example.suitmedia_assignment.data.model.UsersResponse
import retrofit2.http.GET
import retrofit2.http.Query

interface ReqResApiService {
    @GET("api/users")
    suspend fun getUsers(
        @Query("page") page: Int,
        @Query("per_page") perPage: Int = 10
    ): UsersResponse
}
