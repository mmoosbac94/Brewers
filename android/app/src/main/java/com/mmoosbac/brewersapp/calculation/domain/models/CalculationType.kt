package com.mmoosbac.brewersapp.calculation.domain.models

import kotlinx.serialization.Serializable

@Serializable
enum class CalculationType(val displayName: String) {
    Alkohol("Alkoholgehalt"),
    Stammwuerze("Stammwürze"),
    Karbonisierung("Karbonisierung"),
    IBU("IBU-Hopfen")
}