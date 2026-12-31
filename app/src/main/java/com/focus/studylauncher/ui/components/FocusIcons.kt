package com.focus.studylauncher.ui.components

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.path
import androidx.compose.ui.unit.dp

object FocusIcons {

    val Play: ImageVector by lazy {
        ImageVector.Builder("Play", 24.dp, 24.dp, 24f, 24f).apply {
            path(
                fill = SolidColor(Color.Black),
                stroke = SolidColor(Color.Black),
                strokeLineWidth = 1.2f,
                strokeLineJoin = StrokeJoin.Round
            ) {
                moveTo(8f, 6.2f)
                lineTo(18.5f, 12f)
                lineTo(8f, 17.8f)
                close()
            }
        }.build()
    }

    val Pause: ImageVector by lazy {
        ImageVector.Builder("Pause", 24.dp, 24.dp, 24f, 24f).apply {
            path(
                stroke = SolidColor(Color.Black),
                strokeLineWidth = 2.6f,
                strokeLineCap = StrokeCap.Round
            ) {
                moveTo(9f, 6.5f)
                lineTo(9f, 17.5f)
                moveTo(15f, 6.5f)
                lineTo(15f, 17.5f)
            }
        }.build()
    }

    val Reset: ImageVector by lazy {
        ImageVector.Builder("Reset", 24.dp, 24.dp, 24f, 24f).apply {
            path(
                stroke = SolidColor(Color.Black),
                strokeLineWidth = 1.9f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round
            ) {
                moveTo(4.5f, 12f)
                arcTo(7.5f, 7.5f, 0f, true, true, 7f, 17.6f)
                moveTo(4.5f, 7.2f)
                lineTo(4.5f, 12f)
                lineTo(9.2f, 12f)
            }
        }.build()
    }

    val ArrowBack: ImageVector by lazy {
        ImageVector.Builder("ArrowBack", 24.dp, 24.dp, 24f, 24f).apply {
            path(
                stroke = SolidColor(Color.Black),
                strokeLineWidth = 1.9f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round
            ) {
                moveTo(15f, 5.5f)
                lineTo(8.5f, 12f)
                lineTo(15f, 18.5f)
            }
        }.build()
    }

    val Close: ImageVector by lazy {
        ImageVector.Builder("Close", 24.dp, 24.dp, 24f, 24f).apply {
            path(
                stroke = SolidColor(Color.Black),
                strokeLineWidth = 1.9f,
                strokeLineCap = StrokeCap.Round
            ) {
                moveTo(6.5f, 6.5f)
                lineTo(17.5f, 17.5f)
                moveTo(17.5f, 6.5f)
                lineTo(6.5f, 17.5f)
            }
        }.build()
    }

    val Search: ImageVector by lazy {
        ImageVector.Builder("Search", 24.dp, 24.dp, 24f, 24f).apply {
            path(
                stroke = SolidColor(Color.Black),
                strokeLineWidth = 1.9f,
                strokeLineCap = StrokeCap.Round
            ) {
                moveTo(11f, 4.5f)
                arcTo(6.5f, 6.5f, 0f, true, true, 10.99f, 4.5f)
                moveTo(16f, 16f)
                lineTo(20f, 20f)
            }
        }.build()
    }

    val Settings: ImageVector by lazy {
        ImageVector.Builder("Settings", 24.dp, 24.dp, 24f, 24f).apply {
            path(
                stroke = SolidColor(Color.Black),
                strokeLineWidth = 1.8f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round
            ) {
                // Minimal sliders icon representing clean Launcher Settings
                moveTo(4f, 7.5f)
                lineTo(9.5f, 7.5f)
                moveTo(14.5f, 7.5f)
                lineTo(20f, 7.5f)
                moveTo(12f, 5f)
                arcTo(2.5f, 2.5f, 0f, true, true, 11.99f, 5f)

                moveTo(4f, 16.5f)
                lineTo(11.5f, 16.5f)
                moveTo(16.5f, 16.5f)
                lineTo(20f, 16.5f)
                moveTo(14f, 14f)
                arcTo(2.5f, 2.5f, 0f, true, true, 13.99f, 14f)
            }
        }.build()
    }

    val Phone: ImageVector by lazy {
        ImageVector.Builder("Phone", 24.dp, 24.dp, 24f, 24f).apply {
            path(
                stroke = SolidColor(Color.Black),
                strokeLineWidth = 1.8f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round
            ) {
                moveTo(6.6f, 4.2f)
                horizontalLineTo(9.5f)
                lineTo(11f, 8.2f)
                lineTo(8.9f, 9.8f)
                curveTo(10.1f, 12.2f, 11.8f, 13.9f, 14.2f, 15.1f)
                lineTo(15.8f, 13f)
                lineTo(19.8f, 14.5f)
                verticalLineTo(17.4f)
                curveTo(19.8f, 18.7f, 18.7f, 19.8f, 17.4f, 19.8f)
                curveTo(10.1f, 19.4f, 4.6f, 13.9f, 4.2f, 6.6f)
                curveTo(4.2f, 5.3f, 5.3f, 4.2f, 6.6f, 4.2f)
                close()
            }
        }.build()
    }

    val Check: ImageVector by lazy {
        ImageVector.Builder("Check", 24.dp, 24.dp, 24f, 24f).apply {
            path(
                stroke = SolidColor(Color.Black),
                strokeLineWidth = 2.1f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round
            ) {
                moveTo(5.5f, 12.5f)
                lineTo(10f, 17f)
                lineTo(18.5f, 7.5f)
            }
        }.build()
    }

    val Backspace: ImageVector by lazy {
        ImageVector.Builder("Backspace", 24.dp, 24.dp, 24f, 24f).apply {
            path(
                stroke = SolidColor(Color.Black),
                strokeLineWidth = 1.8f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round
            ) {
                moveTo(9f, 6.5f)
                horizontalLineTo(19f)
                curveTo(19.8f, 6.5f, 20.5f, 7.2f, 20.5f, 8f)
                verticalLineTo(16f)
                curveTo(20.5f, 16.8f, 19.8f, 17.5f, 19f, 17.5f)
                horizontalLineTo(9f)
                lineTo(4f, 12f)
                close()
                moveTo(12f, 9.8f)
                lineTo(16.4f, 14.2f)
                moveTo(16.4f, 9.8f)
                lineTo(12f, 14.2f)
            }
        }.build()
    }

    val ArrowUpRight: ImageVector by lazy {
        ImageVector.Builder("ArrowUpRight", 24.dp, 24.dp, 24f, 24f).apply {
            path(
                stroke = SolidColor(Color.Black),
                strokeLineWidth = 1.7f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round
            ) {
                moveTo(8f, 16f)
                lineTo(16.5f, 7.5f)
                moveTo(9.5f, 7.5f)
                horizontalLineTo(16.5f)
                verticalLineTo(14.5f)
            }
        }.build()
    }

    val ChevronRight: ImageVector by lazy {
        ImageVector.Builder("ChevronRight", 24.dp, 24.dp, 24f, 24f).apply {
            path(
                stroke = SolidColor(Color.Black),
                strokeLineWidth = 1.8f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round
            ) {
                moveTo(9.5f, 6.5f)
                lineTo(15f, 12f)
                lineTo(9.5f, 17.5f)
            }
        }.build()
    }

    val Edit: ImageVector by lazy {
        ImageVector.Builder("Edit", 24.dp, 24.dp, 24f, 24f).apply {
            path(
                stroke = SolidColor(Color.Black),
                strokeLineWidth = 1.7f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round
            ) {
                moveTo(5f, 19f)
                lineTo(6.2f, 14.8f)
                lineTo(15.7f, 5.3f)
                curveTo(16.5f, 4.5f, 17.8f, 4.5f, 18.6f, 5.3f)
                curveTo(19.4f, 6.1f, 19.4f, 7.4f, 18.6f, 8.2f)
                lineTo(9.1f, 17.7f)
                close()
            }
        }.build()
    }

    val Lock: ImageVector by lazy {
        ImageVector.Builder("Lock", 24.dp, 24.dp, 24f, 24f).apply {
            path(
                stroke = SolidColor(Color.Black),
                strokeLineWidth = 1.8f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round
            ) {
                moveTo(6.5f, 11f)
                horizontalLineTo(17.5f)
                curveTo(18.3f, 11f, 19f, 11.7f, 19f, 12.5f)
                verticalLineTo(18.5f)
                curveTo(19f, 19.3f, 18.3f, 20f, 17.5f, 20f)
                horizontalLineTo(6.5f)
                curveTo(5.7f, 20f, 5f, 19.3f, 5f, 18.5f)
                verticalLineTo(12.5f)
                curveTo(5f, 11.7f, 5.7f, 11f, 6.5f, 11f)
                close()
                moveTo(8.5f, 11f)
                verticalLineTo(8f)
                arcTo(3.5f, 3.5f, 0f, true, true, 15.5f, 8f)
                verticalLineTo(11f)
            }
        }.build()
    }
}
