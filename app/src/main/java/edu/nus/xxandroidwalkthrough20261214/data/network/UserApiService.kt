package edu.nus.xxandroidwalkthrough20261214.data.network

import edu.nus.xxandroidwalkthrough20261214.data.model.User
import edu.nus.xxandroidwalkthrough20261214.data.model.UserRequest
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.PUT
import retrofit2.http.Path

interface UserApiService {

    @GET("api/users")
    suspend fun getUsers(): List<User>

    @GET("api/users/{id}")
    suspend fun getUser(@Path("id") id: Long) : User

    @POST("api/users")
    suspend fun createUser(@Body request: UserRequest) : User

    @PUT("api/users/{id}")
    suspend fun updateUser(@Path("id") id: Long, @Body request: UserRequest) : User

    @DELETE("api/users/{id}")
    suspend fun deleteUser(@Path("id") id: Long): Response<Unit>
}
