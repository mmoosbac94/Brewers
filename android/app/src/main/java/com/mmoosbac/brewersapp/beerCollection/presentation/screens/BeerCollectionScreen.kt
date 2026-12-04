package com.mmoosbac.brewersapp.beerCollection.presentation.screens

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement.spacedBy
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment.Companion.BottomEnd
import com.mmoosbac.brewersapp.beerCollection.utils.toFormattedDate
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.mmoosbac.brewersapp.beerCollection.domain.models.BeerItem
import com.mmoosbac.brewersapp.beerCollection.presentation.states.BeerListState
import kotlinx.serialization.Serializable

@Serializable
object AddBeer

@Composable
fun BeerCollectionScreen(
    state: BeerListState,
    onAddBeerClick: () -> Unit,
    onBeerClick: (BeerItem) -> Unit,
    modifier: Modifier = Modifier
) {
    Box(modifier = modifier.fillMaxSize()) {
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            verticalArrangement = spacedBy(10.dp),
            contentPadding = PaddingValues(16.dp)
        ) {
            items(state.beers) { beer ->
                BeerItemRow(item = beer, onClick = { onBeerClick(beer) })
            }
        }

        FloatingActionButton(
            onClick = onAddBeerClick,
            modifier = Modifier
                .align(BottomEnd)
                .padding(16.dp)
        ) {
            Icon(Icons.Default.Add, contentDescription = "Add Beer")
        }
    }
}

@Composable
fun BeerItemRow(modifier: Modifier = Modifier, item: BeerItem, onClick: () -> Unit = {}) {
    val formattedDate = remember(item.createdAt) { item.createdAt.toFormattedDate() }

    Column(
        modifier = modifier
            .fillMaxWidth()
            .clickable { onClick() }
            .padding(8.dp)
    ) {
        Text(
            text = item.name,
            style = MaterialTheme.typography.titleLarge
        )
        Text(
            text = "Gebraut am: $formattedDate",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}
