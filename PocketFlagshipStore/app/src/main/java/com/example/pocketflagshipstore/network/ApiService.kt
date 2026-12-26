package com.example.pocketflagshipstore.network

import com.example.pocketflagshipstore.model.PhoneProduct
import retrofit2.Response
import retrofit2.http.GET

interface ApiService {
    // Remote endpoint to fetch smartphone list from web API
    @GET("phones_catalog.json")
    suspend fun getPhoneCatalog(): Response<List<PhoneProduct>>
}
