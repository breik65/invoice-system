package com.breik65.invoicesystem.data.database.entities

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "invoices",
    foreignKeys = [ForeignKey(
        entity = Client::class,
        parentColumns = ["id"],
        childColumns = ["clientId"],
        onDelete = ForeignKey.SET_NULL
    )],
    indices = [Index("clientId")]
)
data class Invoice(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val clientId: Long?,
    val invoiceNumber: String,
    val issueDate: Long = System.currentTimeMillis(),
    val dueDate: Long,
    val notes: String = "",
    val status: InvoiceStatus = InvoiceStatus.UNPAID,
    val totalAmount: Double = 0.0,
    val paidAmount: Double = 0.0
)

enum class InvoiceStatus { UNPAID, PARTIAL, PAID }
