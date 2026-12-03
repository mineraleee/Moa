package com.example.moa.feature.notifications

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.moa.R
import com.example.moa.core.designsystem.component.MoaCard
import com.example.moa.core.designsystem.component.MoaPrimaryButton
import com.example.moa.core.designsystem.theme.MoaTheme
import com.example.moa.core.model.AssignedBy
import com.example.moa.core.model.Pocket
import com.example.moa.core.model.PocketCategory
import com.example.moa.core.model.Transaction
import com.example.moa.core.network.ApiError
import com.example.moa.core.ui.ApiErrorText
import com.example.moa.core.ui.message
import com.example.moa.feature.home.component.MovePocketSheet
import com.example.moa.feature.notifications.component.NotificationCard
import com.example.moa.feature.notifications.component.NotificationFilterChips
import java.time.Instant
import java.time.LocalDate
import java.time.OffsetDateTime
import java.time.ZoneOffset

@Composable
fun NotificationsScreen(
    onBackClick: () -> Unit,
    viewModel: NotificationsViewModel = viewModel(),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    // Runs each time the screen becomes visible → fresh data.
    LaunchedEffect(Unit) { viewModel.onScreenShown() }

    NotificationsContent(
        uiState = uiState,
        actions = NotificationsActions(
            onBackClick = onBackClick,
            onMarkAllRead = viewModel::onMarkAllRead,
            onRefresh = viewModel::onRefresh,
            onRetry = viewModel::onRetry,
            onFilterChange = viewModel::onFilterChange,
            onDismissActionError = viewModel::onDismissActionError,
            onMoveClick = viewModel::onMoveClick,
            onMoveToPocket = viewModel::onMoveToPocket,
            onMoveDismiss = viewModel::onMoveDismiss,
        ),
    )
}

/** All user actions on Notifications, grouped to keep [NotificationsContent]'s signature readable. */
data class NotificationsActions(
    val onBackClick: () -> Unit = {},
    val onMarkAllRead: () -> Unit = {},
    val onRefresh: () -> Unit = {},
    val onRetry: () -> Unit = {},
    val onFilterChange: (NotificationFilter) -> Unit = {},
    val onDismissActionError: () -> Unit = {},
    val onMoveClick: (Transaction) -> Unit = {},
    val onMoveToPocket: (String) -> Unit = {},
    val onMoveDismiss: () -> Unit = {},
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun NotificationsContent(
    uiState: NotificationsUiState,
    actions: NotificationsActions,
) {
    val colors = MoaTheme.colors

    Column(
        Modifier
            .fillMaxSize()
            .background(colors.backgroundBlush),
    ) {
        NotificationsTopBar(
            canMarkAllRead = uiState.unreadCount > 0,
            onBackClick = actions.onBackClick,
            onMarkAllRead = actions.onMarkAllRead,
        )
        Box(
            Modifier
                .weight(1f)
                .fillMaxWidth(),
        ) {
            when {
                uiState.isLoading && !uiState.hasData -> CircularProgressIndicator(
                    color = colors.primary,
                    modifier = Modifier.align(Alignment.Center),
                )

                uiState.loadError != null && !uiState.hasData -> NotificationsLoadError(
                    error = uiState.loadError,
                    onRetry = actions.onRetry,
                    modifier = Modifier.align(Alignment.Center),
                )

                else -> PullToRefreshBox(
                    isRefreshing = uiState.isRefreshing,
                    onRefresh = actions.onRefresh,
                    modifier = Modifier.fillMaxSize(),
                ) {
                    NotificationsBody(uiState = uiState, actions = actions)
                }
            }
        }
    }

    uiState.movingTransaction?.let { transaction ->
        MovePocketSheet(
            transaction = transaction,
            pockets = uiState.pockets,
            isSaving = uiState.isSaving,
            onPocketSelected = actions.onMoveToPocket,
            onDismiss = actions.onMoveDismiss,
        )
    }
}

/** Back + "Notifications" on the left, "Mark all read" on the right. */
@Composable
private fun NotificationsTopBar(
    canMarkAllRead: Boolean,
    onBackClick: () -> Unit,
    onMarkAllRead: () -> Unit,
) {
    val colors = MoaTheme.colors
    val spacing = MoaTheme.spacing
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier
            .fillMaxWidth()
            .statusBarsPadding()
            .padding(start = spacing.xs, end = spacing.md, top = spacing.md),
    ) {
        IconButton(onClick = onBackClick) {
            Icon(
                painter = painterResource(R.drawable.ic_chevron_left),
                contentDescription = stringResource(R.string.action_back),
                tint = colors.textPrimary,
                modifier = Modifier.size(MoaTheme.sizes.iconMedium + 2.dp),
            )
        }
        Text(
            text = stringResource(R.string.notifications_title),
            style = MoaTheme.typography.headline,
            color = colors.textPrimary,
            modifier = Modifier.weight(1f),
        )
        Text(
            text = stringResource(R.string.notifications_mark_all_read),
            style = MoaTheme.typography.labelSmall,
            color = if (canMarkAllRead) colors.textSecondary else colors.textSecondary.copy(alpha = 0.4f),
            modifier = Modifier
                .clickable(enabled = canMarkAllRead, role = Role.Button, onClick = onMarkAllRead)
                .padding(spacing.xs),
        )
    }
}

@Composable
private fun NotificationsBody(
    uiState: NotificationsUiState,
    actions: NotificationsActions,
) {
    val spacing = MoaTheme.spacing
    val groups = uiState.groupedNotifications

    LazyColumn(
        contentPadding = PaddingValues(
            start = spacing.screenHorizontal,
            end = spacing.screenHorizontal,
            top = spacing.md,
            bottom = spacing.xl,
        ),
        verticalArrangement = Arrangement.spacedBy(spacing.sm),
        modifier = Modifier.fillMaxSize(),
    ) {
        item(key = "filters", contentType = "filters") {
            NotificationFilterChips(selected = uiState.filter, onSelect = actions.onFilterChange)
        }
        uiState.actionError?.let { error ->
            item(key = "error", contentType = "error") {
                ApiErrorText(error = error, modifier = Modifier.clickable(onClick = actions.onDismissActionError))
            }
        }
        if (groups.isEmpty()) {
            item(key = "empty", contentType = "empty") { EmptyNotifications() }
        }
        groups.forEach { (group, notifications) ->
            item(key = "header-$group", contentType = "header") { GroupHeader(group) }
            items(notifications, key = { it.id }, contentType = { "notification" }) { notification ->
                NotificationCard(
                    notification = notification,
                    isUnread = notification.isUnread(uiState.lastReadTimestamp),
                    today = uiState.today,
                    onMoveClick = actions.onMoveClick,
                )
            }
        }
    }
}

@Composable
private fun GroupHeader(group: NotificationDateGroup) {
    Text(
        text = stringResource(
            when (group) {
                NotificationDateGroup.TODAY -> R.string.notifications_today
                NotificationDateGroup.EARLIER -> R.string.notifications_earlier
            },
        ),
        style = MoaTheme.typography.labelSmall,
        color = MoaTheme.colors.textSecondary,
        modifier = Modifier.padding(top = MoaTheme.spacing.md),
    )
}

@Composable
private fun EmptyNotifications() {
    val colors = MoaTheme.colors
    MoaCard(
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = MoaTheme.spacing.md),
        contentPadding = PaddingValues(vertical = MoaTheme.spacing.xxl, horizontal = MoaTheme.spacing.lg),
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.fillMaxWidth()) {
            Icon(
                painter = painterResource(R.drawable.ic_bell),
                contentDescription = null,
                tint = colors.textSecondary,
                modifier = Modifier.size(MoaTheme.sizes.iconMedium + 8.dp),
            )
            Spacer(Modifier.height(MoaTheme.spacing.sm))
            Text(
                text = stringResource(R.string.notifications_empty_title),
                style = MoaTheme.typography.titleSmall,
                color = colors.textPrimary,
            )
            Spacer(Modifier.height(MoaTheme.spacing.xxs))
            Text(
                text = stringResource(R.string.notifications_empty_body),
                style = MoaTheme.typography.bodySmall,
                color = colors.textSecondary,
                textAlign = TextAlign.Center,
            )
        }
    }
}

@Composable
private fun NotificationsLoadError(
    error: ApiError,
    onRetry: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = modifier.padding(MoaTheme.spacing.xl),
    ) {
        Text(
            text = error.message(),
            style = MoaTheme.typography.bodyMedium,
            color = MoaTheme.colors.textSecondary,
            textAlign = TextAlign.Center,
        )
        Spacer(Modifier.height(MoaTheme.spacing.lg))
        MoaPrimaryButton(text = stringResource(R.string.action_retry), onClick = onRetry)
    }
}

// ---------------------------------------------------------------------------------------------
// Previews
// ---------------------------------------------------------------------------------------------

private val previewToday = LocalDate.of(2026, 11, 27)
private val previewNow = OffsetDateTime.of(2026, 11, 27, 13, 22, 0, 0, ZoneOffset.ofHours(9))

private fun previewState(): NotificationsUiState {
    val pockets = listOf(
        Pocket("food", "Food", PocketCategory.FOOD, budget = 500_000, spent = 420_000),
        Pocket("shopping", "Shopping", PocketCategory.SHOPPING, budget = 300_000, spent = 310_000),
        Pocket("transport", "Transport", PocketCategory.TRANSPORT, budget = 0, spent = 12_000),
    )
    val transactions = listOf(
        Transaction("t1", "acc", "Coupang", 32_900, true, previewNow, "shopping", AssignedBy.KEYWORD),
        Transaction("t2", "acc", "Baemin", 14_900, true, previewNow.minusDays(1), "food", AssignedBy.KEYWORD),
        Transaction("t3", "acc", "Kakao T", 12_000, true, previewNow.minusDays(15), "transport", AssignedBy.KEYWORD),
    )
    return NotificationsUiState(
        today = previewToday,
        isLoading = false,
        hasData = true,
        pockets = pockets,
        allNotifications = buildNotifications(pockets, transactions, previewToday),
        lastReadTimestamp = previewNow.minusDays(1).toInstant(),
    )
}

@Preview(showBackground = true, widthDp = 402, heightDp = 900)
@Composable
private fun NotificationsContentPreview() {
    MoaTheme { NotificationsContent(uiState = previewState(), actions = NotificationsActions()) }
}

@Preview(showBackground = true, widthDp = 402, heightDp = 600)
@Composable
private fun NotificationsEmptyPreview() {
    MoaTheme {
        NotificationsContent(
            uiState = NotificationsUiState(today = previewToday, isLoading = false, hasData = true),
            actions = NotificationsActions(),
        )
    }
}

@Preview(showBackground = true, widthDp = 402, heightDp = 600)
@Composable
private fun NotificationsErrorPreview() {
    MoaTheme {
        NotificationsContent(
            uiState = NotificationsUiState(
                today = previewToday,
                isLoading = false,
                loadError = ApiError.Unreachable,
                lastReadTimestamp = Instant.EPOCH,
            ),
            actions = NotificationsActions(),
        )
    }
}
