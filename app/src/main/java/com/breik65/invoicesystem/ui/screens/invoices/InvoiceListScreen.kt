package com.breik65.invoicesystem.ui.screens.invoices

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import com.breik65.invoicesystem.R
import com.breik65.invoicesystem.data.database.entities.Invoice
import com.breik65.invoicesystem.data.database.entities.InvoiceStatus
import com.breik65.invoicesystem.ui.navigation.Screen
import com.breik65.invoicesystem.ui.viewmodel.ClientViewModel
import com.breik65.invoicesystem.ui.viewmodel.InvoiceViewModel
import java.text.SimpleDateFormat
import java.util.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun InvoiceListScreen(
    navController: NavController,
    vm: InvoiceViewModel = viewModel(),
    clientVm: ClientViewModel = viewModel()
) {
    val invoices by vm.invoices.collectAsState()
    val clients by clientVm.clients.collectAsState()
    var deleteTarget by remember { mutableStateOf<Invoice?>(null) }
    val dateFormat = remember { SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(stringResource(R.string.invoices)) },
                actions = {
                    IconButton(onClick = { navController.navigate(Screen.ClientList.route) }) { Icon(Icons.Default.People, null) }
                    IconButton(onClick = { navController.navigate(Screen.ProductList.route) }) { Icon(Icons.Default.Inventory, null) }
                    IconButton(onClick = { navController.navigate(Screen.Reports.route) }) { Icon(Icons.Default.BarChart, null) }
                    IconButton(onClick = { navController.navigate(Screen.Settings.route) }) { Icon(Icons.Default.Settings, null) }
                }
            )
        },
        floatingActionButton = {
            FloatingActionButton(onClick = { navController.navigate(Screen.InvoiceForm.route()) }) {
                Icon(Icons.Default.Add, null)
            }
        }
    ) { padding ->
        LazyColumn(Modifier.padding(padding)) {
            items(invoices, key = { it.id }) { invoice ->
                val client = clients.find { it.id == invoice.clientId }
                ListItem(
                    headlineContent = { Text("#${invoice.invoiceNumber}") },
                    supportingContent = {
                        Column {
                            if (client != null) Text(client.name, style = MaterialTheme.typography.bodySmall)
                            Text(dateFormat.format(Date(invoice.issueDate)), style = MaterialTheme.typography.bodySmall)
                        }
                    },
                    leadingContent = { Icon(Icons.Default.Receipt, null) },
                    trailingContent = {
                        Column(horizontalAlignment = androidx.compose.ui.Alignment.End) {
                            StatusChip(invoice.status)
                            Text("${"%.2f".format(invoice.totalAmount)}", style = MaterialTheme.typography.bodyMedium)
                        }
                    },
                    modifier = Modifier.clickable { navController.navigate(Screen.InvoiceDetail.route(invoice.id)) }
                )
                HorizontalDivider()
            }
        }
    }

    deleteTarget?.let { inv ->
        AlertDialog(
            onDismissRequest = { deleteTarget = null },
            title = { Text(stringResource(R.string.delete_confirm)) },
            text = { Text("#${inv.invoiceNumber}") },
            confirmButton = { TextButton(onClick = { vm.delete(inv); deleteTarget = null }) { Text(stringResource(R.string.delete)) } },
            dismissButton = { TextButton(onClick = { deleteTarget = null }) { Text(stringResource(R.string.cancel)) } }
        )
    }
}

@Composable
fun StatusChip(status: InvoiceStatus) {
    val (label, color) = when (status) {
        InvoiceStatus.PAID -> Pair("Paid", Color(0xFF2E7D32))
        InvoiceStatus.PARTIAL -> Pair("Partial", Color(0xFFE65100))
        InvoiceStatus.UNPAID -> Pair("Unpaid", Color(0xFFB00020))
    }
    Surface(color = color.copy(alpha = 0.12f), shape = MaterialTheme.shapes.small) {
        Text(label, modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp), color = color, style = MaterialTheme.typography.labelSmall)
    }
}
