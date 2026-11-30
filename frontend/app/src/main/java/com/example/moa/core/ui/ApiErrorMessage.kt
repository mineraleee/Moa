package com.example.moa.core.ui

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import com.example.moa.R
import com.example.moa.core.designsystem.theme.MoaTheme
import com.example.moa.core.network.ApiError

/** User-facing text for a backend/network error. */
@Composable
fun ApiError.message(): String = when (this) {
    ApiError.Unreachable -> stringResource(R.string.error_unreachable)
    ApiError.Timeout -> stringResource(R.string.error_timeout)
    is ApiError.Unauthorized -> message ?: stringResource(R.string.error_unauthorized)
    is ApiError.Server -> message ?: stringResource(R.string.error_generic)
    is ApiError.Unknown -> cause.message ?: stringResource(R.string.error_generic)
}

/** Red error line under a form; renders nothing when [error] is null. */
@Composable
fun ApiErrorText(
    error: ApiError?,
    modifier: Modifier = Modifier,
) {
    if (error == null) return
    Text(
        text = error.message(),
        style = MoaTheme.typography.bodySmall,
        color = MoaTheme.colors.statusOverLimit,
        modifier = modifier
            .fillMaxWidth()
            .padding(bottom = MoaTheme.spacing.sm),
    )
}
