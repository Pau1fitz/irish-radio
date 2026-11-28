package io.github.pau1fitz.irishradio.ui.favourites

import android.app.Application
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import io.github.pau1fitz.irishradio.data.FavouritesRepository
import kotlinx.coroutines.launch

class FavouritesViewModel(application: Application) : AndroidViewModel(application) {

    private val repository = FavouritesRepository(application)

    var favouriteIds by mutableStateOf<Set<String>>(emptySet())
        private set

    init {
        viewModelScope.launch {
            repository.favouriteIds.collect { favouriteIds = it }
        }
    }

    fun toggle(id: String) {
        viewModelScope.launch { repository.toggle(id) }
    }
}
