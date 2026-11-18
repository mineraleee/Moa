package com.example.moa.feature.onboarding

import androidx.annotation.StringRes
import com.example.moa.R
import com.example.moa.core.designsystem.component.MoaIllustrations

data class OnboardingPage(
    val illustration: String,
    @param:StringRes val title: Int,
    @param:StringRes val titleHighlight: Int,
    @param:StringRes val body: Int,
)

val onboardingPages = listOf(
    OnboardingPage(
        illustration = MoaIllustrations.LANDING_1,
        title = R.string.onboarding_1_title,
        titleHighlight = R.string.onboarding_1_highlight,
        body = R.string.onboarding_1_body,
    ),
    OnboardingPage(
        illustration = MoaIllustrations.LANDING_2,
        title = R.string.onboarding_2_title,
        titleHighlight = R.string.onboarding_2_highlight,
        body = R.string.onboarding_2_body,
    ),
    OnboardingPage(
        illustration = MoaIllustrations.LANDING_3,
        title = R.string.onboarding_3_title,
        titleHighlight = R.string.onboarding_3_highlight,
        body = R.string.onboarding_3_body,
    ),
)
