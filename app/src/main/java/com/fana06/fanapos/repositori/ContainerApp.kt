package com.fana06.fanapos.repositori

import android.app.Application
import android.content.Context
import com.fana06.fanapos.BuildConfig
import com.fana06.fanapos.apiservice.AuthInterceptor
import com.fana06.fanapos.apiservice.ServiceApiFanaPos
import com.fana06.fanapos.apiservice.TokenAuthenticator
import com.jakewharton.retrofit2.converter.kotlinx.serialization.asConverterFactory
import kotlinx.serialization.json.Json
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import java.util.concurrent.TimeUnit

interface ContainerApp {
    val sessionManager: SessionManager
    val repositoryAuth: RepositoryAuth
    val repositoryKategori: RepositoryKategori
    val repositoryProduk: RepositoryProduk
    val repositoryTransaksi: RepositoryTransaksi
    val repositoryKeuangan: RepositoryKeuangan
    val repositoryLaporan: RepositoryLaporan
}

class DefaultContainerApp(context: Context) : ContainerApp {

    override val sessionManager: SessionManager by lazy {
        SessionManager(context)
    }

    private val jsonConfig = Json {
        ignoreUnknownKeys = true
        prettyPrint = true
        isLenient = true
        coerceInputValues = true
    }

    private val rawClient: OkHttpClient by lazy {
        OkHttpClient.Builder()
            .connectTimeout(15, TimeUnit.SECONDS)
            .readTimeout(20, TimeUnit.SECONDS)
            .writeTimeout(20, TimeUnit.SECONDS)
            .build()
    }

    private val okHttpClient: OkHttpClient by lazy {
        val loggingInterceptor = HttpLoggingInterceptor().apply {
            level = if (BuildConfig.DEBUG) {
                HttpLoggingInterceptor.Level.BODY
            } else {
                HttpLoggingInterceptor.Level.NONE
            }
        }
        OkHttpClient.Builder()
            .connectTimeout(15, TimeUnit.SECONDS)
            .readTimeout(20, TimeUnit.SECONDS)
            .writeTimeout(20, TimeUnit.SECONDS)
            .addInterceptor(AuthInterceptor(sessionManager))
            .addInterceptor(loggingInterceptor)
            .authenticator(TokenAuthenticator(sessionManager, rawClient, jsonConfig))
            .build()
    }

    private val retrofit: Retrofit by lazy {
        Retrofit.Builder()
            .baseUrl(sessionManager.getBaseUrl())
            .client(okHttpClient)
            .addConverterFactory(jsonConfig.asConverterFactory("application/json".toMediaType()))
            .build()
    }

    private val retrofitService: ServiceApiFanaPos by lazy {
        retrofit.create(ServiceApiFanaPos::class.java)
    }

    override val repositoryAuth: RepositoryAuth by lazy {
        JaringanRepositoryAuth(retrofitService, sessionManager)
    }

    override val repositoryKategori: RepositoryKategori by lazy {
        JaringanRepositoryKategori(retrofitService)
    }

    override val repositoryProduk: RepositoryProduk by lazy {
        JaringanRepositoryProduk(retrofitService)
    }

    override val repositoryTransaksi: RepositoryTransaksi by lazy {
        JaringanRepositoryTransaksi(retrofitService)
    }

    override val repositoryKeuangan: RepositoryKeuangan by lazy {
        JaringanRepositoryKeuangan(retrofitService)
    }

    override val repositoryLaporan: RepositoryLaporan by lazy {
        JaringanRepositoryLaporan(retrofitService)
    }
}

class AplikasiFanaPos : Application() {

    lateinit var container: ContainerApp

    override fun onCreate() {
        super.onCreate()
        this.container = DefaultContainerApp(this)
    }
}
