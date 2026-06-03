package com.breik65.invoicesystem.util

import android.content.Context
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.pdf.PdfDocument
import android.net.Uri
import com.breik65.invoicesystem.data.database.entities.Client
import com.breik65.invoicesystem.data.database.entities.Invoice
import com.breik65.invoicesystem.data.database.entities.InvoiceItem
import java.text.SimpleDateFormat
import java.util.*

object PdfExporter {

    private val dateFormat = SimpleDateFormat("yyyy-MM-dd", Locale.US)

    fun export(
        context: Context,
        uri: Uri,
        invoice: Invoice,
        client: Client?,
        items: List<InvoiceItem>
    ): Result<Unit> = runCatching {
        val doc = PdfDocument()
        val pageInfo = PdfDocument.PageInfo.Builder(595, 842, 1).create() // A4
        val page = doc.startPage(pageInfo)
        draw(page.canvas, invoice, client, items)
        doc.finishPage(page)
        context.contentResolver.openOutputStream(uri)?.use { doc.writeTo(it) }
            ?: error("Cannot open output stream")
        doc.close()
    }

    private fun draw(canvas: Canvas, invoice: Invoice, client: Client?, items: List<InvoiceItem>) {
        val bold = Paint().apply { isFakeBoldText = true; textSize = 18f; color = Color.BLACK }
        val regular = Paint().apply { textSize = 13f; color = Color.DKGRAY }
        val small = Paint().apply { textSize = 11f; color = Color.GRAY }
        val header = Paint().apply { isFakeBoldText = true; textSize = 22f; color = Color.BLACK }
        val line = Paint().apply { color = Color.LTGRAY; strokeWidth = 1f }

        var y = 60f

        // Title
        canvas.drawText("INVOICE", 40f, y, header)
        canvas.drawText("#${invoice.invoiceNumber}", 300f, y, bold)
        y += 30f

        canvas.drawLine(40f, y, 555f, y, line)
        y += 20f

        // Dates
        canvas.drawText("Issue Date: ${dateFormat.format(Date(invoice.issueDate))}", 40f, y, small)
        canvas.drawText("Due Date: ${dateFormat.format(Date(invoice.dueDate))}", 300f, y, small)
        y += 25f

        // Client info
        if (client != null) {
            canvas.drawText("Bill To:", 40f, y, bold.apply { textSize = 13f })
            y += 18f
            canvas.drawText(client.name, 40f, y, regular)
            y += 16f
            if (client.phone.isNotBlank()) { canvas.drawText(client.phone, 40f, y, small); y += 16f }
            if (client.address.isNotBlank()) { canvas.drawText(client.address, 40f, y, small); y += 16f }
        }
        y += 10f
        canvas.drawLine(40f, y, 555f, y, line)
        y += 20f

        // Items header
        canvas.drawText("Description", 40f, y, bold.apply { textSize = 12f })
        canvas.drawText("Qty", 320f, y, bold)
        canvas.drawText("Unit Price", 380f, y, bold)
        canvas.drawText("Total", 480f, y, bold)
        y += 18f
        canvas.drawLine(40f, y, 555f, y, line)
        y += 16f

        // Items
        for (item in items) {
            canvas.drawText(item.productName, 40f, y, regular)
            canvas.drawText(item.quantity.formatNum(), 320f, y, regular)
            canvas.drawText(item.unitPrice.formatNum(), 380f, y, regular)
            canvas.drawText(item.total.formatNum(), 480f, y, regular)
            y += 18f
        }
        y += 10f
        canvas.drawLine(40f, y, 555f, y, line)
        y += 20f

        // Totals
        canvas.drawText("Total:", 380f, y, bold.apply { textSize = 14f })
        canvas.drawText(invoice.totalAmount.formatNum(), 480f, y, bold)
        y += 20f
        canvas.drawText("Paid:", 380f, y, small)
        canvas.drawText(invoice.paidAmount.formatNum(), 480f, y, small)
        y += 20f
        canvas.drawText("Balance:", 380f, y, bold)
        canvas.drawText((invoice.totalAmount - invoice.paidAmount).formatNum(), 480f, y, bold)
        y += 30f

        if (invoice.notes.isNotBlank()) {
            canvas.drawText("Notes:", 40f, y, bold.apply { textSize = 12f })
            y += 16f
            canvas.drawText(invoice.notes, 40f, y, small)
        }
    }

    private fun Double.formatNum() = "%.2f".format(this)
}
