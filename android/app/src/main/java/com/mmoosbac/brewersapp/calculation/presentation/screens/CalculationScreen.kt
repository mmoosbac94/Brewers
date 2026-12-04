package com.mmoosbac.brewersapp.calculation.presentation.screens

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavController
import com.mmoosbac.brewersapp.CalculationDetail
import com.mmoosbac.brewersapp.calculation.presentation.screens.components.CalculationDetailScreen
import com.mmoosbac.brewersapp.calculation.presentation.screens.components.CalculationGridLayout
import com.mmoosbac.brewersapp.calculation.presentation.viewmodels.CalcViewModel

@Composable
fun CalculationGridContent(
    navController: NavController
) {
    CalculationGridLayout(
        onBoxClick = { type ->
            navController.navigate(CalculationDetail(type = type))
        }
    )
}

@Composable
fun CalculationDetailContent(
    detail: CalculationDetail,
    calcViewModel: CalcViewModel = hiltViewModel()
) {
    val state by calcViewModel.state.collectAsStateWithLifecycle()

    CalculationDetailScreen(
        type = detail.type,
        state = state,
        onAction = calcViewModel::onAction
    )
}
