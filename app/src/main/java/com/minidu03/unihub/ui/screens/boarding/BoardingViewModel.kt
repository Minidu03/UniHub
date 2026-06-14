package com.minidu03.unihub.ui.screens.boarding

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.minidu03.unihub.data.local.AppDatabase
import com.minidu03.unihub.data.model.BoardingPlace
import com.minidu03.unihub.data.repository.BoardingRepository
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class BoardingViewModel(application: Application) : AndroidViewModel(application) {

    private val repository = BoardingRepository(AppDatabase.getDatabase(application))

    val listings = repository.getAllListings()
        .stateIn(viewModelScope, SharingStarted.Lazily, emptyList())

    var isSyncing = false
        private set

    var syncError: String? = null
        private set

    init {
        syncWithFirestore()
    }

    fun syncWithFirestore() {
        viewModelScope.launch {
            isSyncing = true
            syncError = null
            repository.syncFromFirestore()
                .onFailure { e ->
                    syncError = "Offline — showing saved listings (${e.message})"
                }
            isSyncing = false
        }
    }
}