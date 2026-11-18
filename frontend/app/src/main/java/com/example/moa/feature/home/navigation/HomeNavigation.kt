package com.example.moa.feature.home.navigation

import androidx.compose.ui.res.stringResource
import androidx.navigation.NavGraphBuilder
import androidx.navigation.compose.composable
import com.example.moa.R
import com.example.moa.core.designsystem.component.MoaComingSoon
import kotlinx.serialization.Serializable

@Serializable
data object HomeRoute

// TODO: replace the placeholder once the design for this tab is ready.
fun NavGraphBuilder.homeScreen() {
    composable<HomeRoute> {
        MoaComingSoon(title = stringResource(R.string.nav_home))
    }
}
