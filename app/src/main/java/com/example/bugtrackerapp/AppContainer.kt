package com.example.bugtrackerapp

import android.content.Context
import com.example.bugtrackerapp.data.local.AppDatabase
import com.example.bugtrackerapp.data.remote.IssueTicketApi
import com.example.bugtrackerapp.data.repository.IssueTicketRepository
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory

class AppContainer(context: Context) {

    private val database = AppDatabase.getDatabase(context)

    private val okHttp = OkHttpClient.Builder()
        .addInterceptor(HttpLoggingInterceptor().apply {
            level = HttpLoggingInterceptor.Level.BODY
        })
        .build()

    // Placeholder endpoint. The app works fully offline; SyncWorker will fail
    // gracefully against this URL and retry with backoff.
    private val api: IssueTicketApi = Retrofit.Builder()
        .baseUrl("https://6b0d1231895470b8a15f8f2a.mockapi.io/api/v1/")
        .client(okHttp)
        .addConverterFactory(GsonConverterFactory.create())
        .build()
        .create(IssueTicketApi::class.java)

    val repository = IssueTicketRepository(database.issueTicketDao(), api)
}