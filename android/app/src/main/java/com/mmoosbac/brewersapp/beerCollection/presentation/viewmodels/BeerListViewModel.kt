package com.mmoosbac.brewersapp.beerCollection.presentation.viewmodels

import androidx.lifecycle.ViewModel
import com.mmoosbac.brewersapp.beerCollection.domain.models.BeerItem
import com.mmoosbac.brewersapp.beerCollection.presentation.actions.BeerListAction
import com.mmoosbac.brewersapp.beerCollection.presentation.states.BeerListState
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import javax.inject.Inject

@HiltViewModel
class BeerListViewModel @Inject constructor() : ViewModel() {
    private val _state = MutableStateFlow(BeerListState())
    var state = _state.asStateFlow()

    init {
        loadBeers()
    }

    fun onAction(action: BeerListAction) {
        when (action) {
            is BeerListAction.LoadBeers -> loadBeers()
            is BeerListAction.AddBeer -> addBeer(action.beer)
        }
    }

    private fun loadBeers() {
        _state.update { currentState ->
            currentState.copy(
                beers = listOf(
                    BeerItem(1, "Früh Kölsch", "Kölsch", "4-", System.currentTimeMillis()),
                    BeerItem(2, "Guiness", "Stout", "1-", System.currentTimeMillis()),
                    BeerItem(3, "Brewdog Punk", "IPA", "2", System.currentTimeMillis()),
                )
            )
        }
    }

    fun addBeer(beer: BeerItem) {
        _state.update { currentState ->
            currentState.copy(
                beers = currentState.beers + beer
            )
        }
    }

}