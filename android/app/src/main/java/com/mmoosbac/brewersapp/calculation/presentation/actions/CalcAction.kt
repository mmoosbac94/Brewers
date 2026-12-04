package com.mmoosbac.brewersapp.calculation.presentation.actions

sealed interface CalcAction {

    data class CalculateAlcohol(val startGravity: String, val finishGravity: String) :
        CalcAction

    data class CalculateGlucose(val beerTemperature: String, val co2Wish: String) :
        CalcAction

    data class CalculateStammwuerzeWithBrix(val brixValue: String) : CalcAction

}