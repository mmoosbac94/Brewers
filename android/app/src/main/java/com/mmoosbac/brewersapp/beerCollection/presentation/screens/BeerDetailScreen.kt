package com.mmoosbac.brewersapp.beerCollection.presentation.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.mmoosbac.brewersapp.beerCollection.domain.models.BeerItem
import com.mmoosbac.brewersapp.beerCollection.utils.toFormattedDate
import kotlinx.serialization.Serializable

@Serializable
data class BeerDetail(val beerId: Int)

@Composable
fun BeerDetailScreen(
    beer: BeerItem,
    modifier: Modifier = Modifier
) {
    val formattedDate = remember(beer.createdAt) { beer.createdAt.toFormattedDate() }

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        BeerDetailCard(label = "Name", value = beer.name)
        BeerDetailCard(label = "Typ", value = beer.type.ifBlank { "–" })
        BeerDetailCard(label = "Bewertung", value = beer.rating.ifBlank { "–" })
        BeerDetailCard(label = "Hinzugefügt am", value = formattedDate)
    }
}

@Composable
private fun BeerDetailCard(label: String, value: String, modifier: Modifier = Modifier) {
    Card(
        modifier = modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Text(
                text = value,
                style = MaterialTheme.typography.bodyLarge,
                modifier = Modifier.padding(top = 4.dp)
            )
        }
    }
}