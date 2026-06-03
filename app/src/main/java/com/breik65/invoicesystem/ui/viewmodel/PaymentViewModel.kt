package com.breik65.invoicesystem.ui.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.breik65.invoicesystem.data.database.AppDatabase
import com.breik65.invoicesystem.data.database.entities.Payment
import com.breik65.invoicesystem.data.repository.PaymentRepository
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

class PaymentViewModel(app: Application) : AndroidViewModel(app) {
    private val db = AppDatabase.getInstance(app)
    private val repo = PaymentRepository(db.paymentDao(), db.invoiceDao())

    fun getByInvoice(invoiceId: Long): Flow<List<Payment>> = repo.getByInvoice(invoiceId)

    fun record(payment: Payment) = viewModelScope.launch { repo.recordPayment(payment) }
    fun delete(payment: Payment) = viewModelScope.launch { repo.delete(payment) }
}
