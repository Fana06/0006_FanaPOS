package com.fana06.fanapos.viewmodel

import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.createSavedStateHandle
import androidx.lifecycle.viewmodel.CreationExtras
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.fana06.fanapos.repositori.AplikasiFanaPos

fun CreationExtras.aplikasiFanaPos(): AplikasiFanaPos =
    this[ViewModelProvider.AndroidViewModelFactory.APPLICATION_KEY] as AplikasiFanaPos

object PenyediaViewModel {

    val Factory = viewModelFactory {

        initializer {
            AuthViewModel(
                aplikasiFanaPos().container.repositoryAuth,
                aplikasiFanaPos().container.sessionManager
            )
        }

        initializer {
            HomeViewModel(
                aplikasiFanaPos().container.repositoryLaporan
            )
        }

        initializer {
            KasirViewModel(
                aplikasiFanaPos().container.repositoryProduk,
                aplikasiFanaPos().container.repositoryKategori,
                aplikasiFanaPos().container.repositoryTransaksi
            )
        }

        initializer {
            ProdukViewModel(
                aplikasiFanaPos().container.repositoryProduk,
                aplikasiFanaPos().container.repositoryKategori
            )
        }

        initializer {
            EntryProdukViewModel(
                aplikasiFanaPos().container.repositoryProduk,
                aplikasiFanaPos().container.repositoryKategori
            )
        }

        initializer {
            DetailProdukViewModel(
                this.createSavedStateHandle(),
                aplikasiFanaPos().container.repositoryProduk
            )
        }

        initializer {
            EditProdukViewModel(
                this.createSavedStateHandle(),
                aplikasiFanaPos().container.repositoryProduk,
                aplikasiFanaPos().container.repositoryKategori
            )
        }

        initializer {
            KategoriViewModel(
                aplikasiFanaPos().container.repositoryKategori
            )
        }

        initializer {
            KeuanganViewModel(
                aplikasiFanaPos().container.repositoryKeuangan
            )
        }

        initializer {
            EntryKeuanganViewModel(
                aplikasiFanaPos().container.repositoryKeuangan
            )
        }

        initializer {
            EditKeuanganViewModel(
                this.createSavedStateHandle(),
                aplikasiFanaPos().container.repositoryKeuangan
            )
        }

        initializer {
            RiwayatViewModel(
                aplikasiFanaPos().container.repositoryTransaksi
            )
        }

        initializer {
            DetailTransaksiViewModel(
                this.createSavedStateHandle(),
                aplikasiFanaPos().container.repositoryTransaksi
            )
        }

        initializer {
            LaporanViewModel(
                aplikasiFanaPos().container.repositoryLaporan
            )
        }
    }
}
