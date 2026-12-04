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
fun AlcoholDetailCalculation(
    state: CalcState,
    onAction: (CalcAction) -> Unit
) {
    var startGravity by remember { mutableStateOf("") }
    var finishGravity by remember { mutableStateOf("") }

    Column(modifier = Modifier.padding(20.dp)) {
        Text(text = "Berechnung Alkohol", style = MaterialTheme.typography.titleMedium)
        OutlinedTextField(
            value = startGravity,
            onValueChange = {
                startGravity = it
                onAction(CalcAction.CalculateAlcohol(startGravity, finishGravity))
            },
            label = { Text("Dichte vor Gärung") },
            modifier = Modifier.fillMaxWidth().padding(top = 8.dp)
        )
        OutlinedTextField(
            value = finishGravity,
            onValueChange = {
                finishGravity = it
                onAction(CalcAction.CalculateAlcohol(startGravity, finishGravity))
            },
            label = { Text("Dichte nach Gärung") },
            modifier = Modifier.fillMaxWidth().padding(top = 8.dp)
        )
        Text(
            text = state.resultAlcohol,
            modifier = Modifier.padding(top = 20.dp),
            fontSize = 20.sp
        )
    }
}