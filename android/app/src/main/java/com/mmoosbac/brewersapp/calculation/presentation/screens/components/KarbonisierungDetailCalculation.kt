package com.mmoosbac.brewersapp.calculation.presentation.screens.components

import android.annotation.SuppressLint
import android.graphics.Color
import android.webkit.WebView
import android.webkit.WebViewClient
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.graphics.Color.Companion.Transparent
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import com.mmoosbac.brewersapp.calculation.presentation.actions.CalcAction
import com.mmoosbac.brewersapp.calculation.presentation.states.CalcState

@SuppressLint("SetJavaScriptEnabled")
@Composable
fun KarbonisierungDetailCalculation(
    state: CalcState,
    onAction: (CalcAction) -> Unit
) {
    var beerTemp by remember { mutableStateOf("") }
    var co2Wish by remember { mutableStateOf("") }
    var isWebViewLoading by remember { mutableStateOf(true) }

    Column(modifier = Modifier.padding(20.dp)) {
        Text(text = "Berechnung Karbonisierung", style = MaterialTheme.typography.titleMedium)
        OutlinedTextField(
            value = beerTemp,
            onValueChange = {
                beerTemp = it
                onAction(CalcAction.CalculateGlucose(beerTemp, co2Wish))
            },
            label = { Text("Biertemperatur (°C)") },
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 8.dp)
        )
        OutlinedTextField(
            value = co2Wish,
            onValueChange = {
                co2Wish = it
                onAction(CalcAction.CalculateGlucose(beerTemp, co2Wish))
            },
            label = { Text("Gewünschter CO2 Gehalt (g/L)") },
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 8.dp)
        )
        Text(
            text = state.resultGlucose,
            modifier = Modifier.padding(top = 20.dp),
            fontSize = 20.sp
        )

        Spacer(modifier = Modifier.height(24.dp))

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
                .clipToBounds()
                .background(Transparent),
            contentAlignment = Alignment.Center
        ) {
            AndroidView(
                modifier = Modifier.fillMaxSize(),
                factory = { context ->
                    WebView(context).apply {
                        setBackgroundColor(Color.TRANSPARENT)
                        webViewClient = object : WebViewClient() {
                            override fun onPageFinished(view: WebView, url: String) {
                                isWebViewLoading = false
                            }
                        }
                        loadUrl("https://hobbybrauer.de/forum/wiki/doku.php/co2-gehalt_verschiedener_biersorten")
                    }
                }
            )
            if (isWebViewLoading) {
                CircularProgressIndicator()
            }
        }
    }
}