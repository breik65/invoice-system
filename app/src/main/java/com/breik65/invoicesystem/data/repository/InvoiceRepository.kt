package com.breik65.invoicesystem.data.repository

import com.breik65.invoicesystem.data.database.dao.InvoiceDao
import com.breik65.invoicesystem.data.database.dao.InvoiceItemDao
import com.breik65.invoicesystem.data.database.entities.Invoice
import com.breik65.invoicesystem.data.database.entities.InvoiceItem
import com.breik65.invoicesystem.data.database.entities.InvoiceStatus
import kotlinx.coroutines.flow.Flow

class InvoiceRepository(
    private val invoiceDao: InvoiceDao,
    private val itemDao: InvoiceItemDao
) {
    fun getAll(): Flow<List<Invoice>> = invoiceDao.getAll()
    fun getByClient(clientId: Long): Flow<List<Invoice>> = invoiceDao.getByClient(clientId)
    fun getByStatus(status: InvoiceStatus): Flow<List<Invoice>> = invoiceDao.getByStatus(status)
    fun getByDateRange(from: Long, to: Long): Flow<List<Invoice>> = invoiceDao.getByDateRange(from, to)
    fun getItems(invoiceId: Long): Flow<List<InvoiceItem>> = itemDao.getByInvoice(invoiceId)
    suspend fun getById(id: Long): Invoice? = invoiceDao.getById(id)
    suspend fun getItemsOnce(invoiceId: Long): List<InvoiceItem> = itemDao.getByInvoiceOnce(invoiceId)
    suspend fun totalSales(from: Long, to: Long): Double = invoiceDao.totalSales(from, to) ?: 0.0
    suspend fun totalCollected(from: Long, to: Long): Double = invoiceDao.totalCollected(from, to) ?: 0.0

    suspend fun save(invoice: Invoice, items: List<InvoiceItem>): Long {
        val id = invoiceDao.insert(invoice)
        val mapped = items.map { it.copy(invoiceId = id) }
        itemDao.insertAll(mapped)
        return id
    }

    suspend fun update(invoice: Invoice, items: List<InvoiceItem>) {
        invoiceDao.update(invoice)
        itemDao.deleteByInvoice(invoice.id)
        itemDao.insertAll(items.map { it.copy(invoiceId = invoice.id) })
    }

    suspend fun delete(invoice: Invoice) = invoiceDao.delete(invoice)
}
