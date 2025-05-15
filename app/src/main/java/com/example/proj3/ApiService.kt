package com.example.proj3

import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.PUT
import retrofit2.http.Path

interface ApiService {
    @GET("/db/api/sales")
    suspend fun getSales(): List<Sale>

    @POST("db/api/sales")
    suspend fun addSale(@Body sale: Sale): Response<Void>

    @PUT("/db/api/sales/{id}")
    suspend fun updateSale(@Path("id") id: Int, @Body sale: Sale):
            Response<Void>

    @DELETE("/db/api/sales/{id}")
    suspend fun deleteSale(@Path("id") id: Int): Response<Void>
}