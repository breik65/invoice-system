package com.breik65.invoicesystem.data.database.dao

import androidx.room.*
import com.breik65.invoicesystem.data.database.entities.Invoice
import com.breik65.invoicesystem.data.database.entities.InvoiceStatus
import kotlinx.coroutines.flow.Flow

@Dao
interface InvoiceDao {
    @Query("SELECT * FROM invoices ORDER BY issueDate DESC")
    fun getAll(): Flow<List<Invoice>>

    @Query("SELECT * FROM invoices WHERE clientId = :clientId ORDER BY issueDate DESC")
    fun getByClient(clientId: Long): Flow<List<Invoice>>

    @Query("SELECT * FROM invoices WHERE status = :status ORDER BY issueDate DESC")
    fun getByStatus(status: InvoiceStatus): Flow<List<Invoice>>

    @Query("SELECT * FROM invoices WHERE id = :id")
    suspend fun getById(id: Long): Invoice?

    @Query("SELECT * FROM invoices WHERE issueDate BETWEEN :from AND :to ORDER BY issueDate DESC")
    fun getByDateRange(from: Long, to: Long): Flow<List<Invoice>>

    @Query("SELECT SUM(totalAmount) FROM invoices WHERE issueDate BETWEEN :from AND :to")
    suspend fun totalSales(from: Long, to: Long): Double?

    @Query("SELECT SUM(paidAmount) FROM invoices WHERE issueDate BETWEEN :from AND :to")
    suspend fun totalCollected(from: Long, to: Long): Double?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(invoice: Invoice): Long

    @Update
    suspend fun update(invoice: Invoice)

    @Delete
    suspend fun delete(invoice: Invoice)
}
