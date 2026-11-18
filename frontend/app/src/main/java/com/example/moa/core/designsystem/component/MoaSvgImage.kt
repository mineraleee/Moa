package com.example.moa.core.designsystem.component

import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import coil3.compose.AsyncImage

//renders an svg
@Composable
fun MoaSvgImage(
    assetPath: String,
    modifier: Modifier = Modifier,
    contentDescription: String? = null,
    contentScale: ContentScale = ContentScale.Fit,
    alignment: Alignment = Alignment.Center,
) {
    AsyncImage(
        model = "file:///android_asset/$assetPath",
        contentDescription = contentDescription,
        contentScale = contentScale,
        alignment = alignment,
        modifier = modifier,
    )
}

/** Asset paths (relative to `src/main/assets`) of the illustrations exported from the design. */
object MoaIllustrations {
    const val LANDING_1 = "illustrations/landing_1.svg"
    const val LANDING_2 = "illustrations/landing_2.svg"
    const val LANDING_3 = "illustrations/landing_3.svg"
    const val LOGIN_BACKGROUND = "illustrations/login_background.svg"
    const val REGISTER_BACKGROUND = "illustrations/register_background.svg"
    const val PROFILE_BACKGROUND = "illustrations/profile_background.svg"

    /** width / height of the background SVGs' viewBox. */
    const val LOGIN_BACKGROUND_RATIO = 402f / 351f
    const val REGISTER_BACKGROUND_RATIO = 401f / 310f
    const val PROFILE_BACKGROUND_RATIO = 402f / 258f
}
