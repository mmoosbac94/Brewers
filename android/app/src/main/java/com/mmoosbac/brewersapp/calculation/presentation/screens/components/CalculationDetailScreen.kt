package com.mmoosbac.brewersapp.calculation.presentation.screens.components

import androidx.compose.runtime.Composable
import com.mmoosbac.brewersapp.calculation.domain.models.CalculationType
import com.mmoosbac.brewersapp.calculation.presentation.actions.CalcAction
import com.mmoosbac.brewersapp.calculation.presentation.states.CalcState

@Composable
fun CalculationDetailScreen(
    type: CalculationType,
    state: CalcState,
    onAction: (CalcAction) -> Unit
) {
    when (type) {
        CalculationType.Alkohol -> AlcoholDetailCalculation(state = state, onAction = onAction)
        CalculationType.Stammwuerze -> StammwuerzeDetailCalculation(state = state, onAction = onAction)
        CalculationType.Karbonisierung -> KarbonisierungDetailCalculation(state = state, onAction = onAction)
        CalculationType.IBU -> IbuCalculationWebView()
    }
}