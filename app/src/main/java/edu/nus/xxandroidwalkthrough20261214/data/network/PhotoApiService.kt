package edu.nus.xxandroidwalkthrough20261214.data.network

import edu.nus.xxandroidwalkthrough20261214.data.model.Photo
import okhttp3.MultipartBody
import retrofit2.http.GET
import retrofit2.http.Multipart
import retrofit2.http.POST
import retrofit2.http.Part
import retrofit2.http.Path

interface PhotoApiService {

    @GET("api/users/{userId}/photos")
    suspend fun getPhotos(@Path("userId") userId: Long) : List<Photo>

    @Multipart
    @POST("api/users/{userId}/photos")
    suspend fun uploadPhotos(@Path("userId") userId : Long, @Part files : List<MultipartBody.Part>) : List<Photo>
}
