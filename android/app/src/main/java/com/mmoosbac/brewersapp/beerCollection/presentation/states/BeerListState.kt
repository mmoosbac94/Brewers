package com.mmoosbac.brewersapp.beerCollection.presentation.states

import com.mmoosbac.brewersapp.beerCollection.domain.models.BeerItem

data class BeerListState(
    val beers: List<BeerItem> = emptyList(),
    val isLoading: Boolean = false,
    val error: String? = null
)