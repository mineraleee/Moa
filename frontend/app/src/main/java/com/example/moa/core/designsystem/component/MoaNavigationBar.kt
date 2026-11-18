package com.example.moa.core.designsystem.component

import androidx.annotation.DrawableRes
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.moa.R
import com.example.moa.core.designsystem.theme.MoaTheme

@Composable
fun MoaNavigationBar(
    modifier: Modifier = Modifier,
    content: @Composable RowScope.() -> Unit,
) {
    Surface(
        modifier = modifier,
        shape = MoaTheme.shapes.sheet,
        color = MoaTheme.colors.surface,
        shadowElevation = 16.dp,
    ) {
        NavigationBar(
            containerColor = MoaTheme.colors.surface,
            tonalElevation = 0.dp,
            content = content,
        )
    }
}

//active tab
@Composable
fun RowScope.MoaNavigationBarItem(
    selected: Boolean,
    onClick: () -> Unit,
    @DrawableRes icon: Int,
    label: String,
) {
    val colors = MoaTheme.colors
    NavigationBarItem(
        selected = selected,
        onClick = onClick,
        icon = {
            Icon(
                painter = painterResource(icon),
                contentDescription = null,
                modifier = Modifier.size(MoaTheme.sizes.iconMedium + 2.dp),
            )
        },
        label = {
            Text(
                text = label,
                style = MoaTheme.typography.bodySmall.copy(
                    fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Normal,
                ),
            )
        },
        colors = NavigationBarItemDefaults.colors(
            selectedIconColor = colors.textPrimary,
            selectedTextColor = colors.textPrimary,
            indicatorColor = colors.primaryLight,
            unselectedIconColor = colors.textSecondary,
            unselectedTextColor = colors.textSecondary,
        ),
    )
}

@Preview
@Composable
private fun MoaNavigationBarPreview() {
    MoaTheme {
        MoaNavigationBar {
            MoaNavigationBarItem(selected = false, onClick = {}, icon = R.drawable.ic_house, label = "Home")
            MoaNavigationBarItem(selected = false, onClick = {}, icon = R.drawable.ic_wallet, label = "Pockets")
            MoaNavigationBarItem(selected = false, onClick = {}, icon = R.drawable.ic_arrow_left_right, label = "Currency")
            MoaNavigationBarItem(selected = true, onClick = {}, icon = R.drawable.ic_person, label = "Profile")
        }
    }
}
