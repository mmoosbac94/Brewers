package com.mmoosbac.brewersapp.calculation.presentation.screens.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.mmoosbac.brewersapp.calculation.domain.models.CalculationType

@Composable
fun CalculationGridLayout(onBoxClick: (CalculationType) -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            CalculationBox(name = "Stammwürze", modifier = Modifier.weight(1f), onClick = { onBoxClick(
                CalculationType.Stammwuerze) })
            CalculationBox(name = "Alkohol", modifier = Modifier.weight(1f), onClick = { onBoxClick(CalculationType.Alkohol) })
        }
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            CalculationBox(name = "Karbonisierung", modifier = Modifier.weight(1f), onClick = { onBoxClick(CalculationType.Karbonisierung) })
            CalculationBox(name = "IBU-Hopfen", modifier = Modifier.weight(1f), onClick = { onBoxClick(CalculationType.IBU) })
        }
    }
}