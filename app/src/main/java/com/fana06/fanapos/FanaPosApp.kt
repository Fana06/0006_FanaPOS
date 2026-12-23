package com.fana06.fanapos

import android.app.Application
import com.fana06.fanapos.data.local.SessionManager
import com.fana06.fanapos.data.remote.ApiClient
import com.fana06.fanapos.data.remote.FanaPosApiService
import com.fana06.fanapos.data.repository.AuthRepository
import com.fana06.fanapos.data.repository.KategoriRepository
import com.fana06.fanapos.data.repository.KeuanganRepository
import com.fana06.fanapos.data.repository.LaporanRepository
import com.fana06.fanapos.data.repository.ProdukRepository
import com.fana06.fanapos.data.repository.TransaksiRepository

class AppContainer(application: Application) {
    val sessionManager = SessionManager(application)
    val apiService: FanaPosApiService = ApiClient.createService(sessionManager)

    val authRepository = AuthRepository(apiService, sessionManager)
    val kategoriRepository = KategoriRepository(apiService)
    val produkRepository = ProdukRepository(apiService)
    val transaksiRepository = TransaksiRepository(apiService)
    val keuanganRepository = KeuanganRepository(apiService)
    val laporanRepository = LaporanRepository(apiService)
}

class FanaPosApp : Application() {
    lateinit var container: AppContainer
        private set

    override fun onCreate() {
        super.onCreate()
        container = AppContainer(this)
    }
}
