package edu.nus.xxandroidwalkthrough20261214.data.repository

import edu.nus.xxandroidwalkthrough20261214.data.model.User
import edu.nus.xxandroidwalkthrough20261214.data.model.UserRequest
import edu.nus.xxandroidwalkthrough20261214.data.network.RetrofitClient
import edu.nus.xxandroidwalkthrough20261214.data.network.UserApiService
import edu.nus.xxandroidwalkthrough20261214.data.network.apiCall
import retrofit2.HttpException

class UserRepository(
    private val api: UserApiService = RetrofitClient.userApi
) {
    suspend fun getUsers(): Result<List<User>> = apiCall { api.getUsers() }
    suspend fun createUser(request: UserRequest): Result<User> = apiCall { api.createUser(request) }
    suspend fun  updateUser(id: Long, request: UserRequest): Result<User> =
        apiCall { api.updateUser(id,request) }
    suspend fun deleteUser(id: Long): Result<Unit> = apiCall {
        val response = api.deleteUser(id)
        if (!response.isSuccessful) throw HttpException(response)
    }
}