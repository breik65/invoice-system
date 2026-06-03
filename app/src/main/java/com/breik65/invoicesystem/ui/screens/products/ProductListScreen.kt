package com.breik65.invoicesystem.ui.screens.products

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import com.breik65.invoicesystem.R
import com.breik65.invoicesystem.data.database.entities.Product
import com.breik65.invoicesystem.ui.navigation.Screen
import com.breik65.invoicesystem.ui.viewmodel.ProductViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProductListScreen(navController: NavController, vm: ProductViewModel = viewModel()) {
    val products by vm.products.collectAsState()
    val query by vm.query.collectAsState()
    var deleteTarget by remember { mutableStateOf<Product?>(null) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(stringResource(R.string.products)) },
                navigationIcon = { IconButton(onClick = { navController.popBackStack() }) { Icon(Icons.Default.ArrowBack, null) } }
            )
        },
        floatingActionButton = {
            FloatingActionButton(onClick = { navController.navigate(Screen.ProductForm.route()) }) {
                Icon(Icons.Default.Add, null)
            }
        }
    ) { padding ->
        Column(Modifier.padding(padding)) {
            OutlinedTextField(
                value = query, onValueChange = vm::search,
                modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 8.dp),
                placeholder = { Text(stringResource(R.string.search)) },
                leadingIcon = { Icon(Icons.Default.Search, null) }, singleLine = true
            )
            LazyColumn {
                items(products, key = { it.id }) { product ->
                    ListItem(
                        headlineContent = { Text(product.name) },
                        supportingContent = { Text("${stringResource(R.string.price)}: ${"%.2f".format(product.price)}  ${stringResource(R.string.stock)}: ${product.stock}") },
                        leadingContent = { Icon(Icons.Default.Inventory, null) },
                        trailingContent = {
                            Row {
                                IconButton(onClick = { navController.navigate(Screen.ProductForm.route(product.id)) }) { Icon(Icons.Default.Edit, null) }
                                IconButton(onClick = { deleteTarget = product }) { Icon(Icons.Default.Delete, null) }
                            }
                        },
                        modifier = Modifier.clickable { navController.navigate(Screen.ProductForm.route(product.id)) }
                    )
                    HorizontalDivider()
                }
            }
        }
    }

    deleteTarget?.let { product ->
        AlertDialog(
            onDismissRequest = { deleteTarget = null },
            title = { Text(stringResource(R.string.delete_confirm)) },
            text = { Text(product.name) },
            confirmButton = { TextButton(onClick = { vm.delete(product); deleteTarget = null }) { Text(stringResource(R.string.delete)) } },
            dismissButton = { TextButton(onClick = { deleteTarget = null }) { Text(stringResource(R.string.cancel)) } }
        )
    }
}
