package com.mmoosbac.brewersapp.calculation.utils

import kotlin.math.pow

object CalcUtilities {

    // Carbonation
    fun calcGlucose(beerTemperature: Double, co2Wish: Double): Double {
        val co2Pressure = 10.13 * Math.E.pow(-10.73797 + (2617.25 / (beerTemperature + 273.15)))
        val co2Difference = co2Wish - co2Pressure
        return co2Difference / 0.44
    }

    // Stammwuerze
    fun calcStammwuerzeWithBrix(brix: Double): Double {
        return brix * 0.962
    }

    // Alcohol
    fun calcAlcohol(startGravity: Double, finishGravity: Double): Double {
        return ((startGravity - finishGravity) / 10) / 0.776
    }

}

fun Double.roundTo(decimalPlaces: Int) = "%.${decimalPlaces}f".format(this)