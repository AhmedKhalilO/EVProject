package com.yolo.evproject.api

import com.yolo.evproject.Constants
import com.yolo.evproject.interfaces.OpenChargeMapApi
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory

object RetrofitInstance {

    private val logging = HttpLoggingInterceptor().apply {
        level = HttpLoggingInterceptor.Level.BODY
    }

    private val client = OkHttpClient.Builder()
        .addInterceptor { chain ->
            val original = chain.request()
            val originalUrl = original.url

            // ➕ Ajouter la clé API à l'URL
            val newUrl = originalUrl.newBuilder()
                .addQueryParameter("key", Constants.OCM_API_KEY)
                .build()

            // 🔧 Nouvelle requête avec URL + Header
            val newRequest = original.newBuilder()
                .url(newUrl)
                .addHeader(
                    "User-Agent",
                    "EVLocator/1.0 (mailto:${Constants.MY_EMAIL})"
                )
                .build()

            chain.proceed(newRequest)
        }

        .addInterceptor(logging)
        .build()



    val api: OpenChargeMapApi by lazy {
        Retrofit.Builder()
            .baseUrl(Constants.BASE_URL)
            .client(client)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(OpenChargeMapApi::class.java)
    }
}
