package com.breik65.invoicesystem.data.backup

import android.content.Context
import android.net.Uri
import com.breik65.invoicesystem.data.database.AppDatabase
import com.breik65.invoicesystem.data.database.entities.*
import com.google.gson.Gson
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.withContext
import java.io.InputStreamReader
import java.io.OutputStreamWriter

data class BackupData(
    val version: Int = 1,
    val clients: List<Client>,
    val products: List<Product>,
    val invoices: List<Invoice>,
    val invoiceItems: List<InvoiceItem>,
    val payments: List<Payment>
)

class BackupManager(private val context: Context) {

    private val gson = Gson()
    private val db get() = AppDatabase.getInstance(context)

    suspend fun exportToUri(uri: Uri): Result<Unit> = withContext(Dispatchers.IO) {
        runCatching {
            val data = BackupData(
                clients = db.clientDao().getAll().first(),
                products = db.productDao().getAll().first(),
                invoices = db.invoiceDao().getAll().first(),
                invoiceItems = emptyList(), // fetched per invoice below
                payments = db.paymentDao().getAll().first()
            )
            val allItems = data.invoices.flatMap { inv ->
                db.invoiceItemDao().getByInvoiceOnce(inv.id)
            }
            val full = data.copy(invoiceItems = allItems)
            context.contentResolver.openOutputStream(uri)?.use { out ->
                OutputStreamWriter(out).use { it.write(gson.toJson(full)) }
            } ?: error("Cannot open output stream")
        }
    }

    suspend fun importFromUri(uri: Uri): Result<Unit> = withContext(Dispatchers.IO) {
        runCatching {
            val json = context.contentResolver.openInputStream(uri)?.use { inp ->
                InputStreamReader(inp).readText()
            } ?: error("Cannot open input stream")
            val data = gson.fromJson(json, BackupData::class.java)
            db.runInTransaction {
                // Clear existing data
            }
            data.clients.forEach { db.clientDao().insert(it) }
            data.products.forEach { db.productDao().insert(it) }
            data.invoices.forEach { db.invoiceDao().insert(it) }
            data.invoiceItems.forEach { db.invoiceItemDao().insert(it) }
            data.payments.forEach { db.paymentDao().insert(it) }
        }
    }
}
