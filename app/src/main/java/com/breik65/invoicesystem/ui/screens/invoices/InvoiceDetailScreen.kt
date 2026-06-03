package com.breik65.invoicesystem.ui.screens.invoices

import android.content.Intent
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import com.breik65.invoicesystem.R
import com.breik65.invoicesystem.data.database.entities.*
import com.breik65.invoicesystem.ui.navigation.Screen
import com.breik65.invoicesystem.ui.viewmodel.ClientViewModel
import com.breik65.invoicesystem.ui.viewmodel.InvoiceViewModel
import com.breik65.invoicesystem.ui.viewmodel.PaymentViewModel
import com.breik65.invoicesystem.util.PdfExporter
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun InvoiceDetailScreen(
    navController: NavController,
    invoiceId: Long,
    vm: InvoiceViewModel = viewModel(),
    clientVm: ClientViewModel = viewModel(),
    paymentVm: PaymentViewModel = viewModel()
) {
    val scope = rememberCoroutineScope()
    val context = LocalContext.current
    val dateFormat = remember { SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()) }

    var invoice by remember { mutableStateOf<Invoice?>(null) }
    val items by vm.getItems(invoiceId).collectAsState(initial = emptyList())
    val payments by paymentVm.getByInvoice(invoiceId).collectAsState(initial = emptyList())
    val clients by clientVm.clients.collectAsState()

    var showPaymentDialog by remember { mutableStateOf(false) }
    var paymentAmount by remember { mutableStateOf("") }
    var paymentNote by remember { mutableStateOf("") }

    LaunchedEffect(invoiceId) { invoice = vm.getById(invoiceId) }
    LaunchedEffect(vm.invoices) { vm.invoices.collect { invoice = it.find { i -> i.id == invoiceId } } }

    val pdfLauncher = rememberLauncherForActivityResult(ActivityResultContracts.CreateDocument("application/pdf")) { uri ->
        if (uri != null && invoice != null) {
            val client = clients.find { it.id == invoice!!.clientId }
            PdfExporter.export(context, uri, invoice!!, client, items)
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("#${invoice?.invoiceNumber ?: ""}") },
                navigationIcon = { IconButton(onClick = { navController.popBackStack() }) { Icon(Icons.Default.ArrowBack, null) } },
                actions = {
                    IconButton(onClick = { navController.navigate(Screen.InvoiceForm.route(invoiceId)) }) { Icon(Icons.Default.Edit, null) }
                    IconButton(onClick = { pdfLauncher.launch("invoice-${invoice?.invoiceNumber}.pdf") }) { Icon(Icons.Default.PictureAsPdf, null) }
                }
            )
        },
        floatingActionButton = {
            FloatingActionButton(onClick = { showPaymentDialog = true }) {
                Icon(Icons.Default.Payment, null)
            }
        }
    ) { padding ->
        val inv = invoice
        if (inv == null) {
            Box(Modifier.padding(padding).fillMaxSize(), contentAlignment = androidx.compose.ui.Alignment.Center) {
                CircularProgressIndicator()
            }
            return@Scaffold
        }
        LazyColumn(Modifier.padding(padding).padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            item {
                val client = clients.find { it.id == inv.clientId }
                Card(Modifier.fillMaxWidth()) {
                    Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        if (client != null) { Text(client.name, style = MaterialTheme.typography.titleMedium); Text(client.phone, style = MaterialTheme.typography.bodySmall) }
                        Text("${stringResource(R.string.issue_date)}: ${dateFormat.format(Date(inv.issueDate))}", style = MaterialTheme.typography.bodySmall)
                        Text("${stringResource(R.string.due_date)}: ${dateFormat.format(Date(inv.dueDate))}", style = MaterialTheme.typography.bodySmall)
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            StatusChip(inv.status)
                        }
                    }
                }
            }
            item { Text(stringResource(R.string.items), style = MaterialTheme.typography.titleMedium) }
            items(items) { item ->
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Column(Modifier.weight(1f)) {
                        Text(item.productName)
                        Text("${item.quantity} x ${"%.2f".format(item.unitPrice)}", style = MaterialTheme.typography.bodySmall)
                    }
                    Text("${"%.2f".format(item.total)}")
                }
                HorizontalDivider()
            }
            item {
                Card(Modifier.fillMaxWidth()) {
                    Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) { Text(stringResource(R.string.total)); Text("${"%.2f".format(inv.totalAmount)}") }
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) { Text(stringResource(R.string.paid)); Text("${"%.2f".format(inv.paidAmount)}") }
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) { Text(stringResource(R.string.balance), style = MaterialTheme.typography.titleSmall); Text("${"%.2f".format(inv.totalAmount - inv.paidAmount)}", style = MaterialTheme.typography.titleSmall) }
                    }
                }
            }
            item { Text(stringResource(R.string.payments), style = MaterialTheme.typography.titleMedium) }
            items(payments) { payment ->
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Column {
                        Text("${"%.2f".format(payment.amount)}")
                        Text("${payment.method.name} • ${dateFormat.format(Date(payment.date))}", style = MaterialTheme.typography.bodySmall)
                    }
                    IconButton(onClick = { paymentVm.delete(payment) }) { Icon(Icons.Default.Delete, null) }
                }
                HorizontalDivider()
            }
            if (inv.notes.isNotBlank()) {
                item {
                    Text(stringResource(R.string.notes), style = MaterialTheme.typography.titleMedium)
                    Text(inv.notes, style = MaterialTheme.typography.bodyMedium)
                }
            }
        }
    }

    if (showPaymentDialog) {
        AlertDialog(
            onDismissRequest = { showPaymentDialog = false },
            title = { Text(stringResource(R.string.record_payment)) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(value = paymentAmount, onValueChange = { paymentAmount = it }, label = { Text(stringResource(R.string.amount)) }, singleLine = true)
                    OutlinedTextField(value = paymentNote, onValueChange = { paymentNote = it }, label = { Text(stringResource(R.string.notes)) }, singleLine = true)
                }
            },
            confirmButton = {
                TextButton(onClick = {
                    val amount = paymentAmount.toDoubleOrNull() ?: return@TextButton
                    scope.launch {
                        paymentVm.record(Payment(invoiceId = invoiceId, amount = amount, note = paymentNote))
                        showPaymentDialog = false
                        paymentAmount = ""
                        paymentNote = ""
                    }
                }) { Text(stringResource(R.string.save)) }
            },
            dismissButton = { TextButton(onClick = { showPaymentDialog = false }) { Text(stringResource(R.string.cancel)) } }
        )
    }
}
