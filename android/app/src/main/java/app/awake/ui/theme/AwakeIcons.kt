package app.awake.ui.theme

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.path
import androidx.compose.ui.unit.dp

/**
 * Lightweight inline 24x24 vector icons used by Awake.
 * Replaces material-icons-extended to cut APK size by >10 MB.
 */
object AwakeIcons {

    private fun buildIcon(name: String, pathData: ImageVector.Builder.() -> Unit): ImageVector {
        return ImageVector.Builder(
            name = name,
            defaultWidth = 24.dp,
            defaultHeight = 24.dp,
            viewportWidth = 24f,
            viewportHeight = 24f
        ).apply(pathData).build()
    }

    val Home: ImageVector by lazy {
        buildIcon("AwakeHome") {
            path(fill = SolidColor(Color.Black)) {
                moveTo(12f, 3f); lineTo(3f, 11f); horizontalLineTo(6f); verticalLineTo(20f)
                horizontalLineTo(11f); verticalLineTo(14f); horizontalLineTo(13f); verticalLineTo(20f)
                horizontalLineTo(18f); verticalLineTo(11f); horizontalLineTo(21f); close()
            }
        }
    }

    val Apps: ImageVector by lazy {
        buildIcon("AwakeApps") {
            path(fill = SolidColor(Color.Black)) {
                moveTo(4f, 4f); horizontalLineTo(10f); verticalLineTo(10f); horizontalLineTo(4f); close()
                moveTo(14f, 4f); horizontalLineTo(20f); verticalLineTo(10f); horizontalLineTo(14f); close()
                moveTo(4f, 14f); horizontalLineTo(10f); verticalLineTo(20f); horizontalLineTo(4f); close()
                moveTo(14f, 14f); horizontalLineTo(20f); verticalLineTo(20f); horizontalLineTo(14f); close()
            }
        }
    }

    val Sparkle: ImageVector by lazy {
        buildIcon("AwakeSparkle") {
            path(fill = SolidColor(Color.Black)) {
                moveTo(12f, 2f); lineTo(14.5f, 9.2f); lineTo(22f, 12f); lineTo(14.5f, 14.8f)
                lineTo(12f, 22f); lineTo(9.5f, 14.8f); lineTo(2f, 12f); lineTo(9.5f, 9.2f); close()
            }
        }
    }

    val BarChart: ImageVector by lazy {
        buildIcon("AwakeBarChart") {
            path(fill = SolidColor(Color.Black)) {
                moveTo(4f, 10f); horizontalLineTo(8f); verticalLineTo(20f); horizontalLineTo(4f); close()
                moveTo(10f, 4f); horizontalLineTo(14f); verticalLineTo(20f); horizontalLineTo(10f); close()
                moveTo(16f, 13f); horizontalLineTo(20f); verticalLineTo(20f); horizontalLineTo(16f); close()
            }
        }
    }

    val Tune: ImageVector by lazy {
        buildIcon("AwakeTune") {
            path(fill = SolidColor(Color.Black)) {
                moveTo(3f, 6f); horizontalLineTo(13f); verticalLineTo(8f); horizontalLineTo(3f); close()
                moveTo(15f, 4f); horizontalLineTo(17f); verticalLineTo(10f); horizontalLineTo(15f); close()
                moveTo(18f, 6f); horizontalLineTo(21f); verticalLineTo(8f); horizontalLineTo(18f); close()
                moveTo(3f, 11f); horizontalLineTo(7f); verticalLineTo(13f); horizontalLineTo(3f); close()
                moveTo(9f, 9f); horizontalLineTo(11f); verticalLineTo(15f); horizontalLineTo(9f); close()
                moveTo(12f, 11f); horizontalLineTo(21f); verticalLineTo(13f); horizontalLineTo(12f); close()
                moveTo(3f, 16f); horizontalLineTo(13f); verticalLineTo(18f); horizontalLineTo(3f); close()
                moveTo(15f, 14f); horizontalLineTo(17f); verticalLineTo(20f); horizontalLineTo(15f); close()
                moveTo(18f, 16f); horizontalLineTo(21f); verticalLineTo(18f); horizontalLineTo(18f); close()
            }
        }
    }

    val Refresh: ImageVector by lazy {
        buildIcon("AwakeRefresh") {
            path(fill = SolidColor(Color.Black)) {
                moveTo(17.65f, 6.35f)
                arcToRelative(8f, 8f, 0f, true, false, 2.13f, 7.65f)
                horizontalLineToRelative(-2.08f)
                arcToRelative(6f, 6f, 0f, true, true, -1.46f, -6.24f)
                lineTo(13f, 11f)
                horizontalLineToRelative(7f)
                verticalLineTo(4f)
                close()
            }
        }
    }

    val Schedule: ImageVector by lazy {
        buildIcon("AwakeSchedule") {
            path(fill = SolidColor(Color.Black)) {
                moveTo(12f, 2f)
                arcToRelative(10f, 10f, 0f, true, false, 0f, 20f)
                arcToRelative(10f, 10f, 0f, true, false, 0f, -20f)
                close()
                moveTo(12f, 4f)
                arcToRelative(8f, 8f, 0f, true, true, 0f, 16f)
                arcToRelative(8f, 8f, 0f, true, true, 0f, -16f)
                close()
                moveTo(11f, 7f); verticalLineTo(13f); lineTo(16.2f, 16.1f); lineTo(17f, 14.8f)
                lineTo(12.5f, 12.1f); verticalLineTo(7f); close()
            }
        }
    }

    val AutoGraph: ImageVector by lazy {
        buildIcon("AwakeAutoGraph") {
            path(fill = SolidColor(Color.Black)) {
                moveTo(3f, 17f); lineTo(9f, 11f); lineTo(13f, 15f); lineTo(21f, 7f)
                lineTo(22.4f, 8.4f); lineTo(13f, 17.8f); lineTo(9f, 13.8f); lineTo(4.4f, 18.4f); close()
            }
        }
    }

    val Lock: ImageVector by lazy {
        buildIcon("AwakeLock") {
            path(fill = SolidColor(Color.Black)) {
                moveTo(18f, 9f); horizontalLineToRelative(-1f); verticalLineTo(7f)
                arcToRelative(5f, 5f, 0f, false, false, -10f, 0f)
                verticalLineToRelative(2f); horizontalLineTo(6f)
                arcToRelative(2f, 2f, 0f, false, false, -2f, 2f)
                verticalLineToRelative(9f)
                arcToRelative(2f, 2f, 0f, false, false, 2f, 2f)
                horizontalLineToRelative(12f)
                arcToRelative(2f, 2f, 0f, false, false, 2f, -2f)
                verticalLineToRelative(-9f)
                arcToRelative(2f, 2f, 0f, false, false, -2f, -2f)
                close()
                moveTo(9f, 7f)
                arcToRelative(3f, 3f, 0f, false, true, 6f, 0f)
                verticalLineToRelative(2f); horizontalLineTo(9f); close()
            }
        }
    }

    val Share: ImageVector by lazy {
        buildIcon("AwakeShare") {
            path(fill = SolidColor(Color.Black)) {
                moveTo(18f, 16f)
                arcToRelative(3f, 3f, 0f, false, false, -2.2f, 1f)
                lineTo(8.9f, 13f)
                arcToRelative(3f, 3f, 0f, false, false, 0f, -2f)
                lineToRelative(6.9f, -4f)
                arcToRelative(3f, 3f, 0f, true, false, -0.9f, -2.1f)
                lineTo(8f, 8.9f)
                arcToRelative(3f, 3f, 0f, true, false, 0f, 6.2f)
                lineToRelative(6.9f, 4f)
                arcToRelative(3f, 3f, 0f, true, false, 3.1f, -3.1f)
                close()
            }
        }
    }

    val Code: ImageVector by lazy {
        buildIcon("AwakeCode") {
            path(fill = SolidColor(Color.Black)) {
                moveTo(9.4f, 16.6f); lineTo(4.8f, 12f); lineTo(9.4f, 7.4f); lineTo(8f, 6f)
                lineTo(2f, 12f); lineTo(8f, 18f); close()
                moveTo(14.6f, 16.6f); lineTo(19.2f, 12f); lineTo(14.6f, 7.4f); lineTo(16f, 6f)
                lineTo(22f, 12f); lineTo(16f, 18f); close()
            }
        }
    }

    val Bell: ImageVector by lazy {
        buildIcon("AwakeBell") {
            path(fill = SolidColor(Color.Black)) {
                moveTo(12f, 22f)
                arcToRelative(2f, 2f, 0f, false, false, 2f, -2f)
                horizontalLineToRelative(-4f)
                arcToRelative(2f, 2f, 0f, false, false, 2f, 2f)
                close()
                moveTo(18f, 16f); verticalLineTo(11f)
                curveTo(18f, 7.9f, 16.4f, 5.4f, 13.5f, 4.7f); verticalLineTo(4f)
                arcToRelative(1.5f, 1.5f, 0f, false, false, -3f, 0f); verticalLineToRelative(0.7f)
                curveTo(7.6f, 5.4f, 6f, 7.9f, 6f, 11f); verticalLineToRelative(5f)
                lineTo(4f, 18f); verticalLineToRelative(1f); horizontalLineToRelative(16f)
                verticalLineToRelative(-1f); close()
            }
        }
    }

    val Download: ImageVector by lazy {
        buildIcon("AwakeDownload") {
            path(fill = SolidColor(Color.Black)) {
                moveTo(5f, 20f); horizontalLineToRelative(14f); verticalLineToRelative(-2f); horizontalLineTo(5f); close()
                moveTo(19f, 9f); horizontalLineToRelative(-4f); verticalLineTo(3f); horizontalLineTo(9f)
                verticalLineToRelative(6f); horizontalLineTo(5f); lineTo(12f, 16f); close()
            }
        }
    }
}
