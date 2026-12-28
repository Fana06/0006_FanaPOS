package com.fana06.fanapos.viewmodel

import com.fana06.fanapos.fake.FakeRepositoryLaporan
import com.fana06.fanapos.rules.MainDispatcherRule
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test

class HomeViewModelTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    @Test
    fun loadDashboard_success_updatesStatusUiHomeToSuccess() = runTest {
        val fakeRepo = FakeRepositoryLaporan()
        val viewModel = HomeViewModel(fakeRepo)

        viewModel.loadDashboard()

        val status = viewModel.statusUiHome
        assertTrue(status is StatusUiHome.Success)
        assertEquals(5, (status as StatusUiHome.Success).dashboard.transaksiHariIni)
        assertEquals(1100000.0, status.dashboard.labaBulanIni, 0.001)
    }

    @Test
    fun loadDashboard_failure_updatesStatusUiHomeToError() = runTest {
        val fakeRepo = FakeRepositoryLaporan(shouldFail = true)
        val viewModel = HomeViewModel(fakeRepo)

        viewModel.loadDashboard()

        val status = viewModel.statusUiHome
        assertTrue(status is StatusUiHome.Error)
        assertEquals("Gagal memuat ringkasan", (status as StatusUiHome.Error).pesan)
    }
}
