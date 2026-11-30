package com.example.moa.core.ui

import androidx.compose.foundation.ScrollState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember

/**
 * Scroll state for a main tab: it starts at the top every time the screen is shown again
 * (e.g. after switching bottom-bar tabs).
 *
 * Unlike `rememberScrollState()`, it is deliberately NOT saved/restored, so the user never lands
 * in the middle of a page they left earlier.
 */
@Composable
fun rememberScrollStateFromTop(): ScrollState = remember { ScrollState(initial = 0) }
