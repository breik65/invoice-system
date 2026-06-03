package com.breik65.invoicesystem.ui.screens.invoices

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import com.breik65.invoicesystem.R
import com.breik65.invoicesystem.data.database.entities.*
import com.breik65.invoicesystem.ui.viewmodel.ClientViewModel
import com.breik65.invoicesystem.ui.viewmodel.InvoiceViewModel
import com.breik65.invoicesystem.ui.viewmodel.ProductViewModel
import kotlinx.coroutines.launch
import java.util.*

data class ItemDraft(
    val productId: Long? = null,
    val productName: String = "",
    val quantity: String = "1",
    val unitPrice: String = ""
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun InvoiceFormScreen(
    navController: NavController,
    invoiceId: Long?,
    vm: InvoiceViewModel = viewModel(),
    clientVm: ClientViewModel = viewModel(),
    productVm: ProductViewModel = viewModel()
) {
    val scope = rememberCoroutineScope()
    val clients by clientVm.clients.collectAsState()
    val products by productVm.products.collectAsState()

    var invoiceNumber by remember { mutableStateOf("INV-${System.currentTimeMillis() / 1000}") }
    var selectedClientId by remember { mutableStateOf<Long?>(null) }
    var notes by remember { mutableStateOf("") }
    var dueDate by remember { mutableStateOf(System.currentTimeMillis() + 30L * 24 * 60 * 60 * 1000) }
    var items by remember { mutableStateOf(listOf(ItemDraft())) }
    var clientExpanded by remember { mutableStateOf(false) }
    var original by remember { mutableStateOf<Invoice?>(null) }

    LaunchedEffect(invoiceId) {
        if (invoiceId != null) {
            val inv = vm.getById(invoiceId)
            val invItems = vm.getItemsOnce(invoiceId)
            if (inv != null) {
                original = inv
                invoiceNumber = inv.invoiceNumber
                selectedClientId = inv.clientId
                notes = inv.notes
                dueDate = inv.dueDate
                items = invItems.map { ItemDraft(it.productId, it.productName, it.quantity.toString(), it.unitPrice.toString()) }
            }
        }
    }

    val total = items.sumOf { (it.quantity.toDoubleOrNull() ?: 0.0) * (it.unitPrice.toDoubleOrNull() ?: 0.0) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(if (invoiceId == null) stringResource(R.string.new_invoice) else stringResource(R.string.edit_invoice)) },
                navigationIcon = { IconButton(onClick = { navController.popBackStack() }) { Icon(Icons.Default.ArrowBack, null) } }
            )
        }
    ) { padding ->
        LazyColumn(
            Modifier.padding(padding).padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item { Spacer(Modifier.height(4.dp)) }
            item {
                OutlinedTextField(value = invoiceNumber, onValueChange = { invoiceNumber = it }, label = { Text(stringResource(R.string.invoice_number)) }, modifier = Modifier.fillMaxWidth(), singleLine = true)
            }
            item {
                ExposedDropdownMenuBox(expanded = clientExpanded, onExpandedChange = { clientExpanded = it }) {
                    OutlinedTextField(
                        value = clients.find { it.id == selectedClientId }?.name ?: "",
                        onValueChange = {},
                        readOnly = true,
                        label = { Text(stringResource(R.string.client)) },
                        trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(clientExpanded) },
                        modifier = Modifier.fillMaxWidth().menuAnchor()
                    )
                    ExposedDropdownMenu(expanded = clientExpanded, onDismissRequest = { clientExpanded = false }) {
                        DropdownMenuItem(text = { Text(stringResource(R.string.none)) }, onClick = { selectedClientId = null; clientExpanded = false })
                        clients.forEach { c ->
                            DropdownMenuItem(text = { Text(c.name) }, onClick = { selectedClientId = c.id; clientExpanded = false })
                        }
                    }
                }
            }
            item { Text(stringResource(R.string.items), style = MaterialTheme.typography.titleMedium) }
            itemsIndexed(items) { index, item ->
                ItemRow(
                    item = item,
                    products = products,
                    onUpdate = { items = items.toMutableList().also { l -> l[index] = it } },
                    onRemove = if (items.size > 1) ({ items = items.toMutableList().also { l -> l.removeAt(index) } }) else null
                )
            }
            item {
                OutlinedButton(onClick = { items = items + ItemDraft() }, modifier = Modifier.fillMaxWidth()) {
                    Icon(Icons.Default.Add, null)
                    Spacer(Modifier.width(4.dp))
                    Text(stringResource(R.string.add_item))
                }
            }
            item { OutlinedTextField(value = notes, onValueChange = { notes = it }, label = { Text(stringResource(R.string.notes)) }, modifier = Modifier.fillMaxWidth(), minLines = 2) }
            item {
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Text(stringResource(R.string.total), style = MaterialTheme.typography.titleMedium)
                    Text("${"%.2f".format(total)}", style = MaterialTheme.typography.titleMedium)
                }
            }
            item {
                Button(
                    onClick = {
                        if (invoiceNumber.isBlank()) return@Button
                        scope.launch {
                            val invoice = Invoice(
                                id = original?.id ?: 0,
                                clientId = selectedClientId,
                                invoiceNumber = invoiceNumber.trim(),
                                dueDate = dueDate,
                                notes = notes.trim(),
                                totalAmount = total,
                                paidAmount = original?.paidAmount ?: 0.0,
                                status = original?.status ?: InvoiceStatus.UNPAID
                            )
                            val invoiceItems = items.filter { it.productName.isNotBlank() }.map {
                                InvoiceItem(
                                    invoiceId = original?.id ?: 0,
                                    productId = it.productId,
                                    productName = it.productName.trim(),
                                    quantity = it.quantity.toDoubleOrNull() ?: 1.0,
                                    unitPrice = it.unitPrice.toDoubleOrNull() ?: 0.0
                                )
                            }
                            if (original == null) vm.save(invoice, invoiceItems) else vm.update(invoice, invoiceItems)
                            navController.popBackStack()
                        }
                    },
                    modifier = Modifier.fillMaxWidth()
                ) { Text(stringResource(R.string.save)) }
            }
            item { Spacer(Modifier.height(16.dp)) }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun ItemRow(
    item: ItemDraft,
    products: List<com.breik65.invoicesystem.data.database.entities.Product>,
    onUpdate: (ItemDraft) -> Unit,
    onRemove: (() -> Unit)?
) {
    var expanded by remember { mutableStateOf(false) }
    Card(Modifier.fillMaxWidth()) {
        Column(Modifier.padding(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            ExposedDropdownMenuBox(expanded = expanded, onExpandedChange = { expanded = it }) {
                OutlinedTextField(
                    value = item.productName,
                    onValueChange = { onUpdate(item.copy(productName = it, productId = null)) },
                    label = { Text("Product") },
                    trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded) },
                    modifier = Modifier.fillMaxWidth().menuAnchor(),
                    singleLine = true
                )
                ExposedDropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }) {
                    products.forEach { p ->
                        DropdownMenuItem(
                            text = { Text(p.name) },
                            onClick = { onUpdate(item.copy(productId = p.id, productName = p.name, unitPrice = p.price.toString())); expanded = false }
                        )
                    }
                }
            }
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                OutlinedTextField(value = item.quantity, onValueChange = { onUpdate(item.copy(quantity = it)) }, label = { Text("Qty") }, modifier = Modifier.weight(1f), singleLine = true, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal))
                OutlinedTextField(value = item.unitPrice, onValueChange = { onUpdate(item.copy(unitPrice = it)) }, label = { Text("Price") }, modifier = Modifier.weight(1f), singleLine = true, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal))
                if (onRemove != null) IconButton(onClick = onRemove) { Icon(Icons.Default.Remove, null) }
            }
            val lineTotal = (item.quantity.toDoubleOrNull() ?: 0.0) * (item.unitPrice.toDoubleOrNull() ?: 0.0)
            Text("Total: ${"%.2f".format(lineTotal)}", style = MaterialTheme.typography.bodySmall)
        }
    }
}
