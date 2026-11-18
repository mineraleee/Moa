package com.example.moa.feature.currency.navigation

import androidx.compose.ui.res.stringResource
import androidx.navigation.NavGraphBuilder
import androidx.navigation.compose.composable
import com.example.moa.R
import com.example.moa.core.designsystem.component.MoaComingSoon
import kotlinx.serialization.Serializable

@Serializable
data object CurrencyRoute

// TODO: replace the placeholder once the design for this tab is ready.
fun NavGraphBuilder.currencyScreen() {
    composable<CurrencyRoute> {
        MoaComingSoon(title = stringResource(R.string.nav_currency))
    }
}
