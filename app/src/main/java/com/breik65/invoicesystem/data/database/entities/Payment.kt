package com.breik65.invoicesystem.data.database.entities

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "payments",
    foreignKeys = [ForeignKey(
        entity = Invoice::class,
        parentColumns = ["id"],
        childColumns = ["invoiceId"],
        onDelete = ForeignKey.CASCADE
    )],
    indices = [Index("invoiceId")]
)
data class Payment(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val invoiceId: Long,
    val amount: Double,
    val date: Long = System.currentTimeMillis(),
    val method: PaymentMethod = PaymentMethod.CASH,
    val note: String = ""
)

enum class PaymentMethod { CASH, BANK_TRANSFER, CARD, OTHER }
