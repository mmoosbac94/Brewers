package com.mmoosbac.brewersapp.calculation.domain.usecases

import com.mmoosbac.brewersapp.calculation.utils.CalcUtilities
import com.mmoosbac.brewersapp.calculation.utils.roundTo
import javax.inject.Inject

class CalcAlcoholUseCase @Inject constructor() {

    fun invoke(startGravity: String, finishGravity: String): Result<String> {
        return if (startGravity.isEmpty() || finishGravity.isEmpty()) {
            Result.failure(Exception("Beide Felder müssen ausgefüllt werden."))
        } else {
            try {
                val doubleStartGravity = startGravity.toDouble()
                val doubleFinishGravity = finishGravity.toDouble()
                val alcoholResult = CalcUtilities.calcAlcohol(doubleStartGravity, doubleFinishGravity)
                val alcoholResultRounded = alcoholResult.roundTo(2)
                Result.success("$alcoholResultRounded Vol. %")
            } catch (_: NumberFormatException) {
                Result.failure(Exception("Es sind nur valide Zahlen zulässig."))
            }
        }
    }

}
