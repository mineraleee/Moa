package com.example.moa.feature.pockets.navigation

import androidx.compose.ui.res.stringResource
import androidx.navigation.NavGraphBuilder
import androidx.navigation.compose.composable
import com.example.moa.R
import com.example.moa.core.designsystem.component.MoaComingSoon
import kotlinx.serialization.Serializable

@Serializable
data object PocketsRoute

// TODO: replace the placeholder once the design for this tab is ready.
fun NavGraphBuilder.pocketsScreen() {
    composable<PocketsRoute> {
        MoaComingSoon(title = stringResource(R.string.nav_pockets))
    }
}
