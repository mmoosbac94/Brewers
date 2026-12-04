package com.mmoosbac.brewersapp.calculation.domain.usecases

import com.mmoosbac.brewersapp.calculation.utils.CalcUtilities
import com.mmoosbac.brewersapp.calculation.utils.roundTo
import javax.inject.Inject

class CalcGlucoseUseCase @Inject constructor() {

    fun invoke(beerTemperature: String, co2Wish: String): Result<String> {
        return if (beerTemperature.isEmpty() || co2Wish.isEmpty()) {
            Result.failure(Exception("Beide Felder müssen ausgefüllt werden."))
        } else {
            try {
                val doubleBeerTemperature = beerTemperature.toDouble()
                val doubleCo2Wish = co2Wish.toDouble()
                val glucoseResult = CalcUtilities.calcGlucose(doubleBeerTemperature, doubleCo2Wish)
                val glucoseResultRounded = glucoseResult.roundTo(2)
                Result.success("$glucoseResultRounded g Traubenzucker/Liter")
            } catch (_: NumberFormatException) {
                Result.failure(Exception("Es sind nur valide Zahlen zulässig."))
            }
        }
    }

}