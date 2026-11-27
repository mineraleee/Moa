package com.example.moa.feature.pockets.navigation

import androidx.navigation.NavGraphBuilder
import androidx.navigation.compose.composable
import com.example.moa.core.model.Pocket
import com.example.moa.feature.pockets.PocketsScreen
import kotlinx.serialization.Serializable

@Serializable
data object PocketsRoute

fun NavGraphBuilder.pocketsScreen(
    // TODO(Pocket Detail): wire to the detail route once that screen exists.
    onPocketClick: (Pocket) -> Unit = {},
) {
    composable<PocketsRoute> {
        PocketsScreen(onPocketClick = onPocketClick)
    }
}
