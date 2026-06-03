package com.breik65.invoicesystem.ui.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.breik65.invoicesystem.data.database.AppDatabase
import com.breik65.invoicesystem.data.database.entities.Invoice
import com.breik65.invoicesystem.data.repository.InvoiceRepository
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import java.util.*

data class ReportSummary(
    val totalSales: Double = 0.0,
    val totalCollected: Double = 0.0,
    val totalOutstanding: Double = 0.0,
    val invoiceCount: Int = 0
)

class ReportViewModel(app: Application) : AndroidViewModel(app) {
    private val db = AppDatabase.getInstance(app)
    private val repo = InvoiceRepository(db.invoiceDao(), db.invoiceItemDao())

    private val _from = MutableStateFlow(startOfMonth())
    private val _to = MutableStateFlow(System.currentTimeMillis())
    val from: StateFlow<Long> = _from
    val to: StateFlow<Long> = _to

    val invoicesInRange: StateFlow<List<Invoice>> = combine(_from, _to) { f, t ->
        Pair(f, t)
    }.flatMapLatest { (f, t) -> repo.getByDateRange(f, t) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    private val _summary = MutableStateFlow(ReportSummary())
    val summary: StateFlow<ReportSummary> = _summary

    init {
        viewModelScope.launch {
            combine(_from, _to) { f, t -> Pair(f, t) }.collect { (f, t) ->
                val sales = repo.totalSales(f, t)
                val collected = repo.totalCollected(f, t)
                _summary.value = ReportSummary(
                    totalSales = sales,
                    totalCollected = collected,
                    totalOutstanding = sales - collected,
                    invoiceCount = invoicesInRange.value.size
                )
            }
        }
    }

    fun setRange(from: Long, to: Long) {
        _from.value = from
        _to.value = to
    }

    private fun startOfMonth(): Long {
        val cal = Calendar.getInstance()
        cal.set(Calendar.DAY_OF_MONTH, 1)
        cal.set(Calendar.HOUR_OF_DAY, 0)
        cal.set(Calendar.MINUTE, 0)
        cal.set(Calendar.SECOND, 0)
        cal.set(Calendar.MILLISECOND, 0)
        return cal.timeInMillis
    }
}
