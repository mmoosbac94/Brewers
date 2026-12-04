package com.mmoosbac.brewersapp.beerCollection.presentation.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Button
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.mmoosbac.brewersapp.beerCollection.domain.models.BeerItem
import com.mmoosbac.brewersapp.beerCollection.presentation.actions.BeerListAction
import com.mmoosbac.brewersapp.calculation.presentation.screens.components.SimpleTopBar
import java.time.LocalDate

@Composable
fun AddBeerScreen(
    onBack: () -> Unit,
    onAction: (BeerListAction) -> Unit,
    modifier: Modifier = Modifier
) {
    var name by remember { mutableStateOf("") }
    var type by remember { mutableStateOf("") }
    var rating by remember { mutableStateOf("") }

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        OutlinedTextField(
            value = name,
            onValueChange = { name = it },
            label = { Text("Name des Bieres") },
            modifier = Modifier.fillMaxWidth()
        )

        OutlinedTextField(
            value = type,
            onValueChange = { type = it },
            label = { Text("Typ") },
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(modifier = Modifier.height(16.dp))

        Text(
            text = "Bewertung (Schulnote)",
            style = MaterialTheme.typography.labelLarge,
            modifier = Modifier.padding(bottom = 8.dp)
        )

        val schoolNotes = remember {
            listOf(
                "1+", "1", "1-", "2+", "2", "2-", "3+", "3", "3-",
                "4+", "4", "4-", "5+", "5", "5-", "6+", "6", "6-"
            )
        }

        LazyRow(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            items(schoolNotes) { note ->
                FilterChip(
                    selected = rating == note,
                    onClick = { rating = note },
                    label = { Text(note) }
                )
            }
        }

        Spacer(modifier = Modifier.weight(1f))

        Button(
            onClick = {
                if (name.isNotBlank()) {
                    onAction.invoke(
                        BeerListAction.AddBeer(
                            BeerItem(
                                (0..1000).random(),
                                name,
                                type,
                                rating,
                                System.currentTimeMillis())
                        )
                    )
                    onBack()
                }
            },
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 16.dp),
            enabled = name.isNotBlank()
        ) {
            Text("Hinzufügen")
        }
    }
}
