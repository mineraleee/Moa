package com.example.moa.core.designsystem.component

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.moa.core.designsystem.theme.MoaTheme

//Popup
@Composable
fun MoaMessageDialog(
    title: String,
    message: String,
    confirmText: String,
    onConfirm: () -> Unit,
    onDismissRequest: () -> Unit,
    dismissOnOutsideClick: Boolean = false,
) {
    Dialog(
        onDismissRequest = onDismissRequest,
        properties = DialogProperties(
            dismissOnClickOutside = dismissOnOutsideClick,
            usePlatformDefaultWidth = false,
        ),
    ) {
        MoaMessageDialogContent(title = title, message = message, confirmText = confirmText, onConfirm = onConfirm)
    }
}

@Composable
private fun MoaMessageDialogContent(
    title: String,
    message: String,
    confirmText: String,
    onConfirm: () -> Unit,
) {
    val spacing = MoaTheme.spacing
    Surface(
        shape = MoaTheme.shapes.large,
        color = MoaTheme.colors.surface,
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = spacing.xl),
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier.padding(horizontal = spacing.xl, vertical = spacing.xl),
        ) {
            Text(
                text = title,
                style = MoaTheme.typography.titleLarge,
                color = MoaTheme.colors.textPrimary,
                textAlign = TextAlign.Center,
            )
            Spacer(Modifier.height(spacing.xs))
            Text(
                text = message,
                style = MoaTheme.typography.bodyMedium,
                color = MoaTheme.colors.textSecondary,
                textAlign = TextAlign.Center,
            )
            Spacer(Modifier.height(spacing.lg))
            MoaPrimaryButton(text = confirmText, onClick = onConfirm)
        }
    }
}

@Preview(showBackground = true, backgroundColor = 0xFF8E8E8E)
@Composable
private fun MoaMessageDialogPreview() {
    MoaTheme {
        Column(Modifier.padding(vertical = 24.dp)) {
            MoaMessageDialogContent(
                title = "Bank Connected!",
                message = "Mock Bank is linked and your card transactions are now in Moa.",
                confirmText = "Go to Home",
                onConfirm = {},
            )
        }
    }
}
