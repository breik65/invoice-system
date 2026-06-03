package com.breik65.invoicesystem.data.repository

import com.breik65.invoicesystem.data.database.dao.InvoiceDao
import com.breik65.invoicesystem.data.database.dao.PaymentDao
import com.breik65.invoicesystem.data.database.entities.Invoice
import com.breik65.invoicesystem.data.database.entities.InvoiceStatus
import com.breik65.invoicesystem.data.database.entities.Payment
import kotlinx.coroutines.flow.Flow

class PaymentRepository(
    private val paymentDao: PaymentDao,
    private val invoiceDao: InvoiceDao
) {
    fun getByInvoice(invoiceId: Long): Flow<List<Payment>> = paymentDao.getByInvoice(invoiceId)
    fun getAll(): Flow<List<Payment>> = paymentDao.getAll()

    suspend fun recordPayment(payment: Payment) {
        paymentDao.insert(payment)
        val invoice = invoiceDao.getById(payment.invoiceId) ?: return
        val totalPaid = (paymentDao.totalPaid(payment.invoiceId) ?: 0.0)
        val newStatus = when {
            totalPaid >= invoice.totalAmount -> InvoiceStatus.PAID
            totalPaid > 0 -> InvoiceStatus.PARTIAL
            else -> InvoiceStatus.UNPAID
        }
        invoiceDao.update(invoice.copy(paidAmount = totalPaid, status = newStatus))
    }

    suspend fun delete(payment: Payment) {
        paymentDao.delete(payment)
        val invoice = invoiceDao.getById(payment.invoiceId) ?: return
        val totalPaid = paymentDao.totalPaid(payment.invoiceId) ?: 0.0
        val newStatus = when {
            totalPaid >= invoice.totalAmount -> InvoiceStatus.PAID
            totalPaid > 0 -> InvoiceStatus.PARTIAL
            else -> InvoiceStatus.UNPAID
        }
        invoiceDao.update(invoice.copy(paidAmount = totalPaid, status = newStatus))
    }
}
