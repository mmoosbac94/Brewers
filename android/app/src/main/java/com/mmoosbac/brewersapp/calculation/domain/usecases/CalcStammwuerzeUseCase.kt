package com.mmoosbac.brewersapp.calculation.domain.usecases

import com.mmoosbac.brewersapp.calculation.utils.CalcUtilities
import javax.inject.Inject

class CalcStammwuerzeUseCase @Inject constructor() {

    fun invoke(brix: String): Result<String> {
        return if (brix.isEmpty()) {
            Result.failure(Exception("Das Feld muss ausgefüllt werden."))
        } else {
            try {
                val doubleBrix = brix.toDouble()
                val stammwuerzeResult = CalcUtilities.calcStammwuerzeWithBrix(doubleBrix)
                Result.success("$stammwuerzeResult °Plato")
            } catch (_: NumberFormatException) {
                Result.failure(Exception("Es sind nur valide Zahlen zulässig."))
            }
        }
    }

}