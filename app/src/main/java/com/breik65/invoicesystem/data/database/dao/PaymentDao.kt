package com.breik65.invoicesystem.data.database.dao

import androidx.room.*
import com.breik65.invoicesystem.data.database.entities.Payment
import kotlinx.coroutines.flow.Flow

@Dao
interface PaymentDao {
    @Query("SELECT * FROM payments WHERE invoiceId = :invoiceId ORDER BY date DESC")
    fun getByInvoice(invoiceId: Long): Flow<List<Payment>>

    @Query("SELECT * FROM payments ORDER BY date DESC")
    fun getAll(): Flow<List<Payment>>

    @Query("SELECT SUM(amount) FROM payments WHERE invoiceId = :invoiceId")
    suspend fun totalPaid(invoiceId: Long): Double?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(payment: Payment): Long

    @Delete
    suspend fun delete(payment: Payment)
}
