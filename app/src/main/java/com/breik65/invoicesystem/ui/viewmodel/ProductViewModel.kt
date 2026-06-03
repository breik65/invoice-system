package com.breik65.invoicesystem.ui.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.breik65.invoicesystem.data.database.AppDatabase
import com.breik65.invoicesystem.data.database.entities.Product
import com.breik65.invoicesystem.data.repository.ProductRepository
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

class ProductViewModel(app: Application) : AndroidViewModel(app) {
    private val repo = ProductRepository(AppDatabase.getInstance(app).productDao())

    private val _query = MutableStateFlow("")
    val query: StateFlow<String> = _query

    val products: StateFlow<List<Product>> = _query
        .debounce(300)
        .flatMapLatest { q -> if (q.isBlank()) repo.getAll() else repo.search(q) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    fun search(q: String) { _query.value = q }
    fun save(product: Product) = viewModelScope.launch { repo.save(product) }
    fun update(product: Product) = viewModelScope.launch { repo.update(product) }
    fun delete(product: Product) = viewModelScope.launch { repo.delete(product) }
}
