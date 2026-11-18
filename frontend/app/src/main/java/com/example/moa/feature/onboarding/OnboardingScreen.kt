package com.example.moa.feature.onboarding

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.moa.R
import com.example.moa.core.designsystem.component.MoaHighlightedText
import com.example.moa.core.designsystem.component.MoaPageIndicator
import com.example.moa.core.designsystem.component.MoaPrimaryButton
import com.example.moa.core.designsystem.component.MoaSecondaryButton
import com.example.moa.core.designsystem.component.MoaSvgImage
import com.example.moa.core.designsystem.theme.MoaTheme

/** Height reserved for the page indicator between illustration and text. */
private val IndicatorSlotHeight = 44.dp

/** Fixed height for title + body so every page lines up and the indicator stays put. */
private val TextBlockHeight = 150.dp

/**
 * Landing pages 1–3 as a swipeable pager.
 * Illustration + text slide with the page; indicator and buttons stay fixed.
 */
@Composable
fun OnboardingScreen(
    onCreateAccountClick: () -> Unit,
    onLoginClick: () -> Unit,
    modifier: Modifier = Modifier,
    pages: List<OnboardingPage> = onboardingPages,
) {
    val spacing = MoaTheme.spacing
    val pagerState = rememberPagerState(pageCount = { pages.size })

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    listOf(MoaTheme.colors.backgroundBlush, MoaTheme.colors.background),
                )
            )
            .statusBarsPadding()
            .navigationBarsPadding(),
    ) {
        Box(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth(),
        ) {
            HorizontalPager(state = pagerState, modifier = Modifier.fillMaxSize()) { index ->
                OnboardingPageContent(page = pages[index])
            }
            // Overlay with the same vertical structure as a page so the indicator sits in its slot.
            Column(Modifier.fillMaxSize(), horizontalAlignment = Alignment.CenterHorizontally) {
                Spacer(Modifier.weight(1f))
                Box(Modifier.height(IndicatorSlotHeight), contentAlignment = Alignment.Center) {
                    MoaPageIndicator(pageCount = pages.size, currentPage = pagerState.currentPage)
                }
                Spacer(Modifier.height(TextBlockHeight))
            }
        }

        Column(
            modifier = Modifier
                .padding(horizontal = spacing.screenHorizontal)
                .padding(top = spacing.sm, bottom = spacing.lg),
        ) {
            MoaPrimaryButton(
                text = stringResource(R.string.action_create_account),
                onClick = onCreateAccountClick,
            )
            Spacer(Modifier.height(spacing.xs))
            MoaSecondaryButton(
                text = stringResource(R.string.action_log_in),
                onClick = onLoginClick,
            )
        }
    }
}

@Composable
private fun OnboardingPageContent(page: OnboardingPage) {
    val colors = MoaTheme.colors
    val spacing = MoaTheme.spacing

    Column(
        modifier = Modifier.fillMaxSize(),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Box(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .padding(start = spacing.xxl, end = spacing.xxl, top = spacing.md),
            contentAlignment = Alignment.BottomCenter,
        ) {
            // Anchor the drawing to the bottom so it sits right above the indicator
            // instead of floating in the middle of the available space.
            MoaSvgImage(
                assetPath = page.illustration,
                alignment = Alignment.BottomCenter,
                modifier = Modifier
                    .widthIn(max = 260.dp)
                    .fillMaxSize(),
            )
        }
        Spacer(Modifier.height(IndicatorSlotHeight))
        Column(
            modifier = Modifier
                .height(TextBlockHeight)
                .padding(horizontal = spacing.screenHorizontal),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            MoaHighlightedText(
                text = stringResource(page.title),
                highlight = stringResource(page.titleHighlight),
                style = MoaTheme.typography.displayLarge,
                color = colors.textPrimary,
                highlightStyle = SpanStyle(color = colors.primary),
            )
            Spacer(Modifier.height(spacing.xs))
            Text(
                text = stringResource(page.body),
                style = MoaTheme.typography.bodyLarge,
                color = colors.textSecondary,
                textAlign = TextAlign.Center,
            )
        }
    }
}

@Preview(showBackground = true, widthDp = 402, heightDp = 874)
@Composable
private fun OnboardingScreenPreview() {
    MoaTheme { OnboardingScreen(onCreateAccountClick = {}, onLoginClick = {}) }
}
