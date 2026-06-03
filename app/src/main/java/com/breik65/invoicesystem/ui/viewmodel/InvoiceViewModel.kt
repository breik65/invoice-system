package com.breik65.invoicesystem.ui.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.breik65.invoicesystem.data.database.AppDatabase
import com.breik65.invoicesystem.data.database.entities.Invoice
import com.breik65.invoicesystem.data.database.entities.InvoiceItem
import com.breik65.invoicesystem.data.repository.InvoiceRepository
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

class InvoiceViewModel(app: Application) : AndroidViewModel(app) {
    private val db = AppDatabase.getInstance(app)
    private val repo = InvoiceRepository(db.invoiceDao(), db.invoiceItemDao())

    val invoices: StateFlow<List<Invoice>> = repo.getAll()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    fun getItems(invoiceId: Long): Flow<List<InvoiceItem>> = repo.getItems(invoiceId)

    fun save(invoice: Invoice, items: List<InvoiceItem>) = viewModelScope.launch {
        repo.save(invoice, items)
    }

    fun update(invoice: Invoice, items: List<InvoiceItem>) = viewModelScope.launch {
        repo.update(invoice, items)
    }

    fun delete(invoice: Invoice) = viewModelScope.launch { repo.delete(invoice) }

    suspend fun getById(id: Long): Invoice? = repo.getById(id)
    suspend fun getItemsOnce(invoiceId: Long): List<InvoiceItem> = repo.getItemsOnce(invoiceId)
}
