package com.example.cartnote.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ShoppingCart
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.SnackbarResult
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.cartnote.data.ShoppingItem
import com.example.cartnote.ui.components.AddItemSection
import com.example.cartnote.ui.components.EditItemDialog
import com.example.cartnote.ui.components.EmptyState
import com.example.cartnote.ui.components.FilterRow
import com.example.cartnote.ui.components.ShoppingRow
import com.example.cartnote.ui.components.StatsRow
import kotlinx.coroutines.launch

// det vi ser på skärmen
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CartNoteScreen(viewModel: ShoppingViewModel = viewModel()) {
    // Skärmens tillstånd från ViewModel. Skärmen ritas om när det ändras.
    val state by viewModel.uiState.collectAsState()
    // Vilken vara som redigeras just nu (null = ingen dialog visas)
    var editingItem by remember { mutableStateOf<ShoppingItem?>(null) }
    // Snackbaren längst ner, och en "scope" som kan vänta på att den stängs
    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()

    // Visa dialogen när en vara är vald för redigering
    editingItem?.let { item ->
        EditItemDialog(
            item = item,
            onDismiss = { editingItem = null },
            onSave = { name, section ->
                viewModel.updateItem(item.id, name, section)
                editingItem = null
            }
        )
    }
    Scaffold(
        // Plats för snackbaren längst ner på skärmen
        snackbarHost = { SnackbarHost(snackbarHostState) },
        // Topplisten med appens namn
        topBar = {
            TopAppBar(
                // Kundvagnsikonen bredvid appens namn, i en gul ruta
                navigationIcon = {
                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier
                            .padding(start = 12.dp)
                            .size(36.dp)
                            .background(
                                color = MaterialTheme.colorScheme.primaryContainer,
                                shape = RoundedCornerShape(12.dp)
                            )
                    ) {
                        Icon(
                            Icons.Default.ShoppingCart,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onPrimaryContainer,
                            modifier = Modifier.size(22.dp)
                        )
                    }
                },
                title = { Text("CartNote") },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.primary,
                    titleContentColor = MaterialTheme.colorScheme.onPrimary
                )
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(horizontal = 16.dp)
        ) {
            // Fält och knapp för att lägga till en vara
            AddItemSection(onAdd = { name, section -> viewModel.addItem(name, section) })

            Spacer(Modifier.height(16.dp))

            // Statistikrad: visas alltid, även "0 av 0 köpta"
            StatsRow(
                bought = state.boughtCount,
                total = state.totalCount
            )

            Spacer(Modifier.height(12.dp))

            // Filter: Alla / Kvar / Köpta
            FilterRow(
                selected = state.filter,
                onSelect = { viewModel.setFilter(it) }
            )

            Spacer(Modifier.height(8.dp))

            // Tomt läge: bara när det inte finns några varor
            if (state.isEmpty) {
                EmptyState()
            }

            // Det finns varor, men inga som passar filtret
            if (state.noMatches) {
                Text(
                    text = "Inga varor här just nu",
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(vertical = 24.dp)
                )
            }

            // Den rullande listan med varor (blir snyggare i steg 6)
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(state.items, key = { it.id }) { item ->
                    // Varje vara visas som en egen rad. id:t ser till att bara den raden påverkas.
                    ShoppingRow(
                        item = item,
                        onToggle = { viewModel.toggleBought(item.id) },
                        onEdit = { editingItem = item },
                        onDelete = {
                            viewModel.deleteItem(item.id)
                            scope.launch {
                                // Stäng en eventuell gammal snackbar först
                                snackbarHostState.currentSnackbarData?.dismiss()
                                val result = snackbarHostState.showSnackbar(
                                    message = "${item.name} borttagen",
                                    actionLabel = "Ångra",
                                    duration = SnackbarDuration.Short
                                )
                                // Användaren tryckte på "Ångra"
                                if (result == SnackbarResult.ActionPerformed) {
                                    viewModel.undoDelete()
                                }
                            }
                        })
                }
            }
        }
    }
}