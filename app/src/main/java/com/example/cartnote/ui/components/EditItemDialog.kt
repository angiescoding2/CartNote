package com.example.cartnote.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.cartnote.data.Section
import com.example.cartnote.data.ShoppingItem


// Dialogen "Redigera vara": samma fält och rullgardin som när man lägger till
@Composable
fun EditItemDialog(
    item: ShoppingItem,
    onDismiss: () -> Unit,
    onSave: (String, Section) -> Unit
) {
    // Startar med varans nuvarande namn och avdelning
    var name by remember { mutableStateOf(item.name) }
    var section by remember { mutableStateOf(item.section) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Redigera vara") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text("Vara") },
                    singleLine = true,
                    isError = name.isBlank(),
                    supportingText = if (name.isBlank()) {
                        { Text("Namnet kan inte vara tomt") }
                    } else null,
                    modifier = Modifier.fillMaxWidth()
                )
                // Samma rullgardin som i "Lägg till", återanvänd
                SectionDropdown(
                    selected = section,
                    onSelect = { section = it },
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        // Spara går bara att trycka på när namnet inte är tomt
        confirmButton = {
            TextButton(
                onClick = { onSave(name, section) },
                enabled = name.isNotBlank()
            ) { Text("Spara") }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Avbryt") }
        }
    )
}