package com.mmoosbac.brewersapp.calculation.presentation.viewmodels

import androidx.lifecycle.ViewModel
import com.mmoosbac.brewersapp.calculation.domain.usecases.CalcAlcoholUseCase
import com.mmoosbac.brewersapp.calculation.domain.usecases.CalcGlucoseUseCase
import com.mmoosbac.brewersapp.calculation.domain.usecases.CalcStammwuerzeUseCase
import com.mmoosbac.brewersapp.calculation.presentation.actions.CalcAction
import com.mmoosbac.brewersapp.calculation.presentation.states.CalcState
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import javax.inject.Inject

@HiltViewModel
class CalcViewModel @Inject constructor(
    private val calculateAlcoholUseCase: CalcAlcoholUseCase,
    private val calcGlucoseUseCase: CalcGlucoseUseCase,
    private val calcStammwuerzeUseCase: CalcStammwuerzeUseCase
) : ViewModel() {

    private val _state = MutableStateFlow(CalcState())
    val state: StateFlow<CalcState> = _state.asStateFlow()

    fun onAction(action: CalcAction) {
        when (action) {
            is CalcAction.CalculateAlcohol ->
                calculateAlcohol(action.startGravity, action.finishGravity)

            is CalcAction.CalculateGlucose ->
                calculateGlucose(action.beerTemperature, action.co2Wish)

            is CalcAction.CalculateStammwuerzeWithBrix ->
                calculateStammwuerzeWithBrix(action.brixValue)
        }
    }

    private fun calculateAlcohol(startGravity: String, finishGravity: String) {
        val result = calculateAlcoholUseCase.invoke(startGravity, finishGravity)

        _state.update { currentState ->
            currentState.copy(
                resultAlcohol = result.fold(
                    onSuccess = { it },
                    onFailure = { it.message ?: "Ein Fehler ist aufgetreten." }
                )
            )
        }
    }

    private fun calculateGlucose(beerTemperature: String, co2Wish: String) {
        val result = calcGlucoseUseCase.invoke(beerTemperature, co2Wish)

        _state.update { currentState ->
            currentState.copy(
                resultGlucose = result.fold(
                    onSuccess = { it },
                    onFailure = { it.message ?: "Ein Fehler ist aufgetreten." }
                )
            )
        }
    }

    private fun calculateStammwuerzeWithBrix(brix: String) {
        val result = calcStammwuerzeUseCase.invoke(brix)

        _state.update { currentState ->
            currentState.copy(
                resultStammwuerze = result.fold(
                    onSuccess = { it },
                    onFailure = { it.message ?: "Ein Fehler ist aufgetreten." }
                )
            )
        }
    }

}
