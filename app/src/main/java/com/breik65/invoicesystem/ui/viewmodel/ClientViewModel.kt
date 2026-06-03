package com.breik65.invoicesystem.ui.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.breik65.invoicesystem.data.database.AppDatabase
import com.breik65.invoicesystem.data.database.entities.Client
import com.breik65.invoicesystem.data.repository.ClientRepository
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

class ClientViewModel(app: Application) : AndroidViewModel(app) {
    private val repo = ClientRepository(AppDatabase.getInstance(app).clientDao())

    private val _query = MutableStateFlow("")
    val query: StateFlow<String> = _query

    val clients: StateFlow<List<Client>> = _query
        .debounce(300)
        .flatMapLatest { q -> if (q.isBlank()) repo.getAll() else repo.search(q) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    fun search(q: String) { _query.value = q }
    fun save(client: Client) = viewModelScope.launch { repo.save(client) }
    fun update(client: Client) = viewModelScope.launch { repo.update(client) }
    fun delete(client: Client) = viewModelScope.launch { repo.delete(client) }
}
