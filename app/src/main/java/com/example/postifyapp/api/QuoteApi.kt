package com.example.postifyapp.api // Isay check kar lena apne project ke mutabiq

import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import retrofit2.http.GET

// 1. Model
data class Quote(val q: String, val a: String)

// 2. Interface
interface QuoteApiService {
    @GET("random")
    suspend fun getRandomQuote(): List<Quote>
}

// 3. Retrofit Instance
object RetrofitInstance {
    val api: QuoteApiService by lazy {
        Retrofit.Builder()
            .baseUrl("https://zenquotes.io/api/")
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(QuoteApiService::class.java)
    }
}