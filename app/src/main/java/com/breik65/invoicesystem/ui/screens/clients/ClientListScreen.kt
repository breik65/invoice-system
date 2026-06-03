package com.breik65.invoicesystem.ui.screens.clients

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import com.breik65.invoicesystem.R
import com.breik65.invoicesystem.data.database.entities.Client
import com.breik65.invoicesystem.ui.navigation.Screen
import com.breik65.invoicesystem.ui.viewmodel.ClientViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ClientListScreen(navController: NavController, vm: ClientViewModel = viewModel()) {
    val clients by vm.clients.collectAsState()
    val query by vm.query.collectAsState()
    var deleteTarget by remember { mutableStateOf<Client?>(null) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(stringResource(R.string.clients)) },
                navigationIcon = {
                    IconButton(onClick = { navController.popBackStack() }) {
                        Icon(Icons.Default.ArrowBack, null)
                    }
                }
            )
        },
        floatingActionButton = {
            FloatingActionButton(onClick = { navController.navigate(Screen.ClientForm.route()) }) {
                Icon(Icons.Default.Add, null)
            }
        }
    ) { padding ->
        Column(Modifier.padding(padding)) {
            OutlinedTextField(
                value = query,
                onValueChange = vm::search,
                modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 8.dp),
                placeholder = { Text(stringResource(R.string.search)) },
                leadingIcon = { Icon(Icons.Default.Search, null) },
                singleLine = true
            )
            LazyColumn {
                items(clients, key = { it.id }) { client ->
                    ListItem(
                        headlineContent = { Text(client.name) },
                        supportingContent = { Text(client.phone) },
                        leadingContent = { Icon(Icons.Default.Person, null) },
                        trailingContent = {
                            Row {
                                IconButton(onClick = { navController.navigate(Screen.ClientForm.route(client.id)) }) {
                                    Icon(Icons.Default.Edit, null)
                                }
                                IconButton(onClick = { deleteTarget = client }) {
                                    Icon(Icons.Default.Delete, null)
                                }
                            }
                        },
                        modifier = Modifier.clickable { navController.navigate(Screen.ClientForm.route(client.id)) }
                    )
                    HorizontalDivider()
                }
            }
        }
    }

    deleteTarget?.let { client ->
        AlertDialog(
            onDismissRequest = { deleteTarget = null },
            title = { Text(stringResource(R.string.delete_confirm)) },
            text = { Text(client.name) },
            confirmButton = {
                TextButton(onClick = { vm.delete(client); deleteTarget = null }) {
                    Text(stringResource(R.string.delete))
                }
            },
            dismissButton = {
                TextButton(onClick = { deleteTarget = null }) { Text(stringResource(R.string.cancel)) }
            }
        )
    }
}
