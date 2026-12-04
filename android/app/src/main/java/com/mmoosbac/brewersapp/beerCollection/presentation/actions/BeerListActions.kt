package com.mmoosbac.brewersapp.beerCollection.presentation.actions

import com.mmoosbac.brewersapp.beerCollection.domain.models.BeerItem

sealed interface BeerListAction {

    object LoadBeers : BeerListAction

    data class AddBeer(val beer: BeerItem) : BeerListAction

}