package com.example.moa.feature.notifications.component

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.addPathNodes
import androidx.compose.ui.unit.dp

/**
 * Stroke icons for notification types, drawn in code: the app has no Material icons dependency
 * (and adding one is out of scope). Paths are Lucide "clock" and "triangle-alert" (ISC license),
 * same family as the app's res/drawable icons. Tint them with `Icon(tint = …)`.
 */
internal object NotificationIcons {

    val Clock: ImageVector by lazy {
        lucideIcon(
            name = "clock",
            "M2,12 a10,10 0 1,0 20,0 a10,10 0 1,0 -20,0 z",
            "M12,6 v6 l4,2",
        )
    }

    val Warning: ImageVector by lazy {
        lucideIcon(
            name = "triangle-alert",
            "M21.73,18 l-8,-14 a2,2 0 0,0 -3.48,0 l-8,14 A2,2 0 0,0 4,21 h16 a2,2 0 0,0 1.73,-3 z",
            "M12,9 v4",
            "M12,17 h0.01",
        )
    }
}

private fun lucideIcon(name: String, vararg paths: String): ImageVector =
    ImageVector.Builder(
        name = name,
        defaultWidth = 24.dp,
        defaultHeight = 24.dp,
        viewportWidth = 24f,
        viewportHeight = 24f,
    ).apply {
        paths.forEach { data ->
            addPath(
                pathData = addPathNodes(data),
                stroke = SolidColor(Color.Black),
                strokeLineWidth = 2f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round,
            )
        }
    }.build()
