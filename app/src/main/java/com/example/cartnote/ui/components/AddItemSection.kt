package com.example.cartnote.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.cartnote.data.Section

// Inmatning: fältet "Vara", rullgardinen "Avdelning" och knappen "Lägg till"
@Composable
fun AddItemSection(onAdd: (String, Section) -> Unit) {
    // Det användaren skriver och väljer
    var name by remember { mutableStateOf("") }
    var section by remember { mutableStateOf(Section.FRUIT_VEG) }
    var showError by remember { mutableStateOf(false) }

    Column(modifier = Modifier.padding(top = 16.dp)) {
        // Två fält bredvid varandra
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {

            // Fältet "Vara"
            OutlinedTextField(
                value = name,
                onValueChange = { name = it; showError = false },
                label = { Text("Vara") },
                placeholder = { Text("T.ex. mjölk") },
                singleLine = true,
                isError = showError,
                supportingText = if (showError) {
                    { Text("Skriv in en vara först") }
                } else null,
                modifier = Modifier.weight(1f)
            )

            // Rullgardinen "Avdelning" (återanvänds i dialogen)
            SectionDropdown(
                selected = section,
                onSelect = { section = it },
                modifier = Modifier.weight(1f)
            )
        }

        Spacer(Modifier.height(8.dp))

        // Knappen "Lägg till"
        Button(
            onClick = {
                if (name.isBlank()) {
                    showError = true   // Tom text sparas inte
                } else {
                    onAdd(name, section)
                    name = ""          // Töm fältet efteråt
                }
            },
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Lägg till")
        }
    }
}