package com.breik65.invoicesystem.ui.screens.reports

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import com.breik65.invoicesystem.R
import com.breik65.invoicesystem.ui.viewmodel.ClientViewModel
import com.breik65.invoicesystem.ui.viewmodel.ReportViewModel
import java.text.SimpleDateFormat
import java.util.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ReportScreen(
    navController: NavController,
    vm: ReportViewModel = viewModel(),
    clientVm: ClientViewModel = viewModel()
) {
    val summary by vm.summary.collectAsState()
    val invoices by vm.invoicesInRange.collectAsState()
    val clients by clientVm.clients.collectAsState()
    val dateFormat = remember { SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(stringResource(R.string.reports)) },
                navigationIcon = { IconButton(onClick = { navController.popBackStack() }) { Icon(Icons.Default.ArrowBack, null) } }
            )
        }
    ) { padding ->
        LazyColumn(Modifier.padding(padding).padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            item {
                Card(Modifier.fillMaxWidth()) {
                    Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text(stringResource(R.string.summary), style = MaterialTheme.typography.titleMedium)
                        SummaryRow(stringResource(R.string.total_sales), "${"%.2f".format(summary.totalSales)}")
                        SummaryRow(stringResource(R.string.total_collected), "${"%.2f".format(summary.totalCollected)}")
                        SummaryRow(stringResource(R.string.outstanding), "${"%.2f".format(summary.totalOutstanding)}")
                        SummaryRow(stringResource(R.string.invoice_count), "${invoices.size}")
                    }
                }
            }
            item { Text(stringResource(R.string.invoices_in_period), style = MaterialTheme.typography.titleMedium) }
            items(invoices, key = { it.id }) { invoice ->
                val client = clients.find { it.id == invoice.clientId }
                ListItem(
                    headlineContent = { Text("#${invoice.invoiceNumber}") },
                    supportingContent = { Text(client?.name ?: "") },
                    trailingContent = { Text("${"%.2f".format(invoice.totalAmount)}") }
                )
                HorizontalDivider()
            }
        }
    }
}

@Composable
private fun SummaryRow(label: String, value: String) {
    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
        Text(label, style = MaterialTheme.typography.bodyMedium)
        Text(value, style = MaterialTheme.typography.bodyMedium)
    }
}
