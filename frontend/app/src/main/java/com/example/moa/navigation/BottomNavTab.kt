package com.example.moa.navigation

import androidx.annotation.DrawableRes
import androidx.annotation.StringRes
import com.example.moa.R
import com.example.moa.feature.currency.navigation.CurrencyRoute
import com.example.moa.feature.home.navigation.HomeRoute
import com.example.moa.feature.pockets.navigation.PocketsRoute
import com.example.moa.feature.profile.navigation.ProfileGraph
import kotlin.reflect.KClass

enum class BottomNavTab(
    val route: Any,
    val routeClass: KClass<*>,
    @param:DrawableRes val icon: Int,
    @param:StringRes val label: Int,
) {
    HOME(HomeRoute, HomeRoute::class, R.drawable.ic_house, R.string.nav_home),
    POCKETS(PocketsRoute, PocketsRoute::class, R.drawable.ic_wallet, R.string.nav_pockets),
    CURRENCY(CurrencyRoute, CurrencyRoute::class, R.drawable.ic_arrow_left_right, R.string.nav_currency),
    PROFILE(ProfileGraph, ProfileGraph::class, R.drawable.ic_person, R.string.nav_profile),
}
