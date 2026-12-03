package com.example.moa.feature.notifications.component

import androidx.annotation.StringRes
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.text.InlineTextContent
import androidx.compose.foundation.text.appendInlineContent
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.Placeholder
import androidx.compose.ui.text.PlaceholderVerticalAlign
import androidx.compose.ui.text.rememberTextMeasurer
import com.example.moa.core.designsystem.component.MoaTag
import com.example.moa.core.ui.tint
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.painter.Painter
import androidx.compose.ui.graphics.vector.rememberVectorPainter
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.moa.R
import com.example.moa.core.designsystem.component.MoaCard
import com.example.moa.core.designsystem.theme.MoaTheme
import com.example.moa.core.model.AssignedBy
import com.example.moa.core.model.Pocket
import com.example.moa.core.model.PocketCategory
import com.example.moa.core.model.Transaction
import com.example.moa.core.util.SeoulZone
import com.example.moa.core.util.formatWon
import com.example.moa.feature.notifications.Notification
import java.time.Instant
import java.time.LocalDate
import java.time.OffsetDateTime
import java.time.ZoneOffset
import java.time.format.DateTimeFormatter
import java.util.Locale

/**
 * One notification: tinted icon, title + time, body with bold key numbers, and for payments a
 * "Wrong pocket? Move" link. Unread → small coral dot on the icon.
 */
@Composable
fun NotificationCard(
    notification: Notification,
    isUnread: Boolean,
    today: LocalDate,
    onMoveClick: (Transaction) -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = MoaTheme.colors
    val spacing = MoaTheme.spacing
    val style = notification.style()

    MoaCard(
        modifier = modifier.fillMaxWidth(),
        elevation = 8.dp,
        contentPadding = PaddingValues(spacing.md),
    ) {
        Row(verticalAlignment = Alignment.Top) {
            NotificationIcon(painter = style.icon, tint = style.tint, background = style.background, isUnread = isUnread)
            Spacer(Modifier.width(spacing.sm))
            Column(Modifier.weight(1f)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Text(
                        text = notification.title(),
                        style = MoaTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold),
                        color = colors.textPrimary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f, fill = false),
                    )
                    Spacer(Modifier.width(spacing.xs))
                    Text(
                        text = formatTimestamp(notification.timestamp, today),
                        style = MoaTheme.typography.caption,
                        color = colors.textSecondary,
                        maxLines = 1,
                    )
                }
                Spacer(Modifier.height(spacing.xxs))
                val body = notification.body()
                Text(
                    text = body.text,
                    inlineContent = body.inlineContent,
                    style = MoaTheme.typography.bodySmall,
                    color = colors.textSecondary,
                )
                if (notification is Notification.NewTransaction) {
                    Spacer(Modifier.height(spacing.xxs))
                    Text(
                        text = stringResource(R.string.notification_wrong_pocket_move),
                        style = MoaTheme.typography.labelSmall,
                        color = colors.primary,
                        textDecoration = TextDecoration.Underline,
                        modifier = Modifier.clickable(role = Role.Button) { onMoveClick(notification.transaction) },
                    )
                }
            }
        }
    }
}

private class NotificationStyle(val icon: Painter, val tint: Color, val background: Color)

@Composable
private fun Notification.style(): NotificationStyle {
    val colors = MoaTheme.colors
    return when (this) {
        is Notification.BudgetWarning -> NotificationStyle(
            icon = rememberVectorPainter(NotificationIcons.Clock),
            tint = colors.statusAlmostFull,
            background = colors.statusAlmostFull.copy(alpha = 0.15f),
        )

        is Notification.BudgetOver -> NotificationStyle(
            icon = rememberVectorPainter(NotificationIcons.Warning),
            tint = colors.statusOverLimit,
            background = colors.statusOverLimit.copy(alpha = 0.15f),
        )

        is Notification.NewTransaction -> NotificationStyle(
            icon = painterResource(R.drawable.ic_credit_card),
            tint = colors.secondary,
            background = colors.secondary.copy(alpha = 0.15f),
        )
    }
}

@Composable
private fun NotificationIcon(painter: Painter, tint: Color, background: Color, isUnread: Boolean) {
    val colors = MoaTheme.colors
    Box {
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier
                .size(44.dp)
                .background(background, MoaTheme.shapes.medium),
        ) {
            Icon(painter = painter, contentDescription = null, tint = tint, modifier = Modifier.size(22.dp))
        }
        if (isUnread) {
            val unread = stringResource(R.string.cd_notifications_unread)
            Box(
                Modifier
                    .align(Alignment.TopEnd)
                    .offset(x = 3.dp, y = (-3).dp)
                    .size(10.dp)
                    .border(2.dp, colors.surface, CircleShape)
                    .padding(1.dp)
                    .background(colors.primary, CircleShape)
                    .semantics { contentDescription = unread },
            )
        }
    }
}

@Composable
private fun Notification.title(): String = when (this) {
    is Notification.BudgetWarning -> stringResource(R.string.notification_budget_warning_title)
    is Notification.BudgetOver -> stringResource(R.string.notification_budget_over_title)
    is Notification.NewTransaction ->
        stringResource(R.string.notification_transaction_title, transaction.merchant, transaction.amount.formatWon())
}

/** Body text plus the inline pocket tags it refers to. */
private class NotificationBody(val text: AnnotatedString, val inlineContent: Map<String, InlineTextContent>)

/** A body placeholder value: styled text, or a pocket tag drawn like the transaction list's. */
private sealed interface BodyArg {
    data class Styled(val text: String, val style: SpanStyle) : BodyArg
    data class Tag(val text: String, val background: Color) : BodyArg
}

@Composable
private fun Notification.body(): NotificationBody {
    val colors = MoaTheme.colors
    val bold = SpanStyle(fontWeight = FontWeight.SemiBold, color = colors.textPrimary)
    return when (this) {
        is Notification.BudgetWarning -> formatBody(
            R.string.notification_budget_warning_body,
            pocket.tagArg(),
            BodyArg.Styled(stringResource(R.string.notification_percent, (pocket.progress * 100).toInt()), bold),
            BodyArg.Styled((pocket.budget - pocket.spent).coerceAtLeast(0).formatWon(), bold),
        )

        is Notification.BudgetOver -> formatBody(
            R.string.notification_budget_over_body,
            pocket.tagArg(),
            BodyArg.Styled(pocket.budget.formatWon(), bold),
            BodyArg.Styled((pocket.spent - pocket.budget).formatWon(), bold.copy(color = colors.statusOverLimit)),
        )

        is Notification.NewTransaction -> formatBody(
            R.string.notification_transaction_body,
            assignedPocket?.tagArg()
                ?: BodyArg.Tag(stringResource(R.string.category_others), colors.divider),
        )
    }
}

@Composable
private fun Pocket.tagArg(): BodyArg = BodyArg.Tag(name, category.tint)

private val PlaceholderRegex = Regex("""%(\d+)\${'$'}s""")

/**
 * Like `stringResource(id, args)`, but each argument can be styled text or an inline pocket tag.
 * The template's placeholders must be `%n$s`.
 */
@Composable
private fun formatBody(@StringRes id: Int, vararg args: BodyArg): NotificationBody {
    val template = stringResource(id)
    val inlineContent = mutableMapOf<String, InlineTextContent>()
    val text = buildAnnotatedString {
        var last = 0
        PlaceholderRegex.findAll(template).forEach { match ->
            append(template.substring(last, match.range.first))
            when (val arg = args[match.groupValues[1].toInt() - 1]) {
                is BodyArg.Styled -> withStyle(arg.style) { append(arg.text) }
                is BodyArg.Tag -> {
                    val key = "tag-${inlineContent.size}"
                    // alternateText → screen readers read the pocket name.
                    appendInlineContent(key, alternateText = arg.text)
                    inlineContent[key] = pocketTagContent(arg)
                }
            }
            last = match.range.last + 1
        }
        append(template.substring(last))
    }
    return NotificationBody(text, inlineContent)
}

/** Inline text needs the tag's size up front: measure the label, add [MoaTag]'s padding. */
@Composable
private fun pocketTagContent(tag: BodyArg.Tag): InlineTextContent {
    val measurer = rememberTextMeasurer()
    val density = LocalDensity.current
    val labelStyle = MoaTheme.typography.caption
    val labelWidth = measurer.measure(tag.text, labelStyle, maxLines = 1).size.width
    val (width, height) = with(density) {
        val padH = MoaTheme.spacing.xs.toPx() * 2
        val padV = 2.dp.toPx() * 2
        // + 1px so rounding never wraps the label.
        (labelWidth + padH + 1).toSp() to (labelStyle.lineHeight.toPx() + padV).toSp()
    }
    return InlineTextContent(Placeholder(width, height, PlaceholderVerticalAlign.TextCenter)) {
        MoaTag(text = tag.text, background = tag.background)
    }
}

private val TimeFormat = DateTimeFormatter.ofPattern("HH:mm", Locale.US)
private val DateFormat = DateTimeFormatter.ofPattern("MMM d", Locale.US)

/** Today → "09:12", yesterday → "Yesterday", older → "Nov 12". Unknown time → nothing. */
@Composable
private fun formatTimestamp(timestamp: Instant, today: LocalDate): String {
    if (timestamp == Instant.EPOCH) return ""
    val local = timestamp.atZone(SeoulZone)
    return when (local.toLocalDate()) {
        today -> local.format(TimeFormat)
        today.minusDays(1) -> stringResource(R.string.notifications_time_yesterday)
        else -> local.format(DateFormat)
    }
}

// ---------------------------------------------------------------------------------------------
// Previews
// ---------------------------------------------------------------------------------------------

private val previewToday = LocalDate.of(2026, 11, 27)
private val previewNow = OffsetDateTime.of(2026, 11, 27, 13, 22, 0, 0, ZoneOffset.ofHours(9))

@Preview(showBackground = true, backgroundColor = 0xFFFDF1EE, widthDp = 402)
@Composable
private fun NotificationCardPreview() {
    val food = Pocket("food", "Food", PocketCategory.FOOD, budget = 500_000, spent = 420_000)
    val shopping = Pocket("shopping", "Shopping", PocketCategory.SHOPPING, budget = 300_000, spent = 310_000)
    val txn = Transaction("t1", "acc", "Coupang", 32_900, true, previewNow, "shopping", AssignedBy.KEYWORD)
    MoaTheme {
        Column(Modifier.padding(16.dp)) {
            NotificationCard(
                notification = Notification.BudgetWarning("w", previewNow.minusHours(4).toInstant(), food),
                isUnread = true,
                today = previewToday,
                onMoveClick = {},
            )
            Spacer(Modifier.height(12.dp))
            NotificationCard(
                notification = Notification.BudgetOver("o", previewNow.toInstant(), shopping),
                isUnread = false,
                today = previewToday,
                onMoveClick = {},
            )
            Spacer(Modifier.height(12.dp))
            NotificationCard(
                notification = Notification.NewTransaction("t", previewNow.minusDays(1).toInstant(), txn, shopping),
                isUnread = false,
                today = previewToday,
                onMoveClick = {},
            )
        }
    }
}
