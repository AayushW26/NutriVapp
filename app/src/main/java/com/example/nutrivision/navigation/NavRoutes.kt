package com.example.nutrivision.navigation

import androidx.navigation3.runtime.NavKey
import kotlinx.serialization.Serializable

@Serializable
sealed interface NavRoute : NavKey {
    @Serializable
    data object Dashboard : NavRoute

    @Serializable
    data object Scanner : NavRoute

    @Serializable
    data object Search : NavRoute

    @Serializable
    data object Chat : NavRoute

    @Serializable
    data object History : NavRoute

    @Serializable
    data object Profile : NavRoute

    @Serializable
    data object Score : NavRoute

    @Serializable
    data object Onboarding : NavRoute

    @Serializable
    data object Auth : NavRoute

    @Serializable
    data object Splash : NavRoute
}
