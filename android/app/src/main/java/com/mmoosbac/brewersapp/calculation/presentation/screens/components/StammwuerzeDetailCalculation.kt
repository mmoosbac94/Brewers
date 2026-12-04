package com.mmoosbac.brewersapp.calculation.presentation.screens.components

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.mmoosbac.brewersapp.calculation.presentation.actions.CalcAction
import com.mmoosbac.brewersapp.calculation.presentation.states.CalcState

@Composable
fun StammwuerzeDetailCalculation(
    state: CalcState,
    onAction: (CalcAction) -> Unit
) {
    var brixValue by remember { mutableStateOf("") }

    Column(modifier = Modifier.padding(20.dp)) {
        Text(text = "Berechnung Stammwürze", style = MaterialTheme.typography.titleMedium)
        OutlinedTextField(
            value = brixValue,
            onValueChange = {
                brixValue = it
                onAction(CalcAction.CalculateStammwuerzeWithBrix(brixValue))
            },
            label = { Text("Brix Wert") },
            modifier = Modifier.fillMaxWidth().padding(top = 8.dp)
        )
        Text(
            text = state.resultStammwuerze,
            modifier = Modifier.padding(top = 20.dp),
            fontSize = 20.sp
        )
    }
}