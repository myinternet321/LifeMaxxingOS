package com.example.ui.components

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.PathBuilder
import androidx.compose.ui.graphics.vector.path
import androidx.compose.ui.unit.dp

/**
 * Centralized Lucide-style outlined vector iconography for LifeMaxxing OS.
 *
 * Standard specifications:
 * - 24x24 viewport
 * - 2px consistent stroke width
 * - Rounded stroke caps and joins
 * - Outlined geometry (no heavy fills)
 */
object LucideIcons {

    private val strokeBrush = SolidColor(Color.Black)

    private inline fun lucideIcon(
        name: String,
        autoMirror: Boolean = false,
        block: ImageVector.Builder.() -> Unit
    ): ImageVector = ImageVector.Builder(
        name = "Lucide.$name",
        defaultWidth = 24.dp,
        defaultHeight = 24.dp,
        viewportWidth = 24f,
        viewportHeight = 24f,
        autoMirror = autoMirror
    ).apply(block).build()

    private inline fun ImageVector.Builder.strokePath(
        block: PathBuilder.() -> Unit
    ) {
        path(
            fill = null,
            stroke = strokeBrush,
            strokeLineWidth = 2f,
            strokeLineCap = StrokeCap.Round,
            strokeLineJoin = StrokeJoin.Round,
            pathBuilder = block
        )
    }

    val Home: ImageVector by lazy {
        lucideIcon("Home") {
            strokePath {
                moveTo(3f, 10f)
                lineTo(12f, 3f)
                lineTo(21f, 10f)
                verticalLineTo(20f)
                arcTo(1f, 1f, 0f, false, true, 20f, 21f)
                horizontalLineTo(15f)
                verticalLineTo(14f)
                arcTo(1f, 1f, 0f, false, false, 14f, 13f)
                horizontalLineTo(10f)
                arcTo(1f, 1f, 0f, false, false, 9f, 14f)
                verticalLineTo(21f)
                horizontalLineTo(4f)
                arcTo(1f, 1f, 0f, false, true, 3f, 20f)
                close()
            }
        }
    }

    val CheckCircle: ImageVector by lazy {
        lucideIcon("CheckCircle") {
            strokePath {
                moveTo(22f, 12f)
                arcTo(10f, 10f, 0f, true, true, 2f, 12f)
                arcTo(10f, 10f, 0f, true, true, 22f, 12f)
                close()
            }
            strokePath {
                moveTo(9f, 12f)
                lineTo(11f, 14f)
                lineTo(15f, 10f)
            }
        }
    }

    val Circle: ImageVector by lazy {
        lucideIcon("Circle") {
            strokePath {
                moveTo(22f, 12f)
                arcTo(10f, 10f, 0f, true, true, 2f, 12f)
                arcTo(10f, 10f, 0f, true, true, 22f, 12f)
                close()
            }
        }
    }

    val CirclePlus: ImageVector by lazy {
        lucideIcon("CirclePlus") {
            strokePath {
                moveTo(22f, 12f)
                arcTo(10f, 10f, 0f, true, true, 2f, 12f)
                arcTo(10f, 10f, 0f, true, true, 22f, 12f)
                close()
            }
            strokePath {
                moveTo(8f, 12f)
                horizontalLineTo(16f)
            }
            strokePath {
                moveTo(12f, 8f)
                verticalLineTo(16f)
            }
        }
    }

    val Calendar: ImageVector by lazy {
        lucideIcon("Calendar") {
            strokePath {
                moveTo(8f, 2f)
                verticalLineTo(6f)
            }
            strokePath {
                moveTo(16f, 2f)
                verticalLineTo(6f)
            }
            strokePath {
                moveTo(5f, 4f)
                horizontalLineTo(19f)
                arcTo(2f, 2f, 0f, false, true, 21f, 6f)
                verticalLineTo(20f)
                arcTo(2f, 2f, 0f, false, true, 19f, 22f)
                horizontalLineTo(5f)
                arcTo(2f, 2f, 0f, false, true, 3f, 20f)
                verticalLineTo(6f)
                arcTo(2f, 2f, 0f, false, true, 5f, 4f)
                close()
            }
            strokePath {
                moveTo(3f, 10f)
                horizontalLineTo(21f)
            }
        }
    }

    val LayoutGrid: ImageVector by lazy {
        lucideIcon("LayoutGrid") {
            strokePath {
                moveTo(4f, 3f)
                horizontalLineTo(9f)
                arcTo(1f, 1f, 0f, false, true, 10f, 4f)
                verticalLineTo(9f)
                arcTo(1f, 1f, 0f, false, true, 9f, 10f)
                horizontalLineTo(4f)
                arcTo(1f, 1f, 0f, false, true, 3f, 9f)
                verticalLineTo(4f)
                arcTo(1f, 1f, 0f, false, true, 4f, 3f)
                close()
            }
            strokePath {
                moveTo(15f, 3f)
                horizontalLineTo(20f)
                arcTo(1f, 1f, 0f, false, true, 21f, 4f)
                verticalLineTo(9f)
                arcTo(1f, 1f, 0f, false, true, 20f, 10f)
                horizontalLineTo(15f)
                arcTo(1f, 1f, 0f, false, true, 14f, 9f)
                verticalLineTo(4f)
                arcTo(1f, 1f, 0f, false, true, 15f, 3f)
                close()
            }
            strokePath {
                moveTo(15f, 14f)
                horizontalLineTo(20f)
                arcTo(1f, 1f, 0f, false, true, 21f, 15f)
                verticalLineTo(20f)
                arcTo(1f, 1f, 0f, false, true, 20f, 21f)
                horizontalLineTo(15f)
                arcTo(1f, 1f, 0f, false, true, 14f, 20f)
                verticalLineTo(15f)
                arcTo(1f, 1f, 0f, false, true, 15f, 14f)
                close()
            }
            strokePath {
                moveTo(4f, 14f)
                horizontalLineTo(9f)
                arcTo(1f, 1f, 0f, false, true, 10f, 15f)
                verticalLineTo(20f)
                arcTo(1f, 1f, 0f, false, true, 9f, 21f)
                horizontalLineTo(4f)
                arcTo(1f, 1f, 0f, false, true, 3f, 20f)
                verticalLineTo(15f)
                arcTo(1f, 1f, 0f, false, true, 4f, 14f)
                close()
            }
        }
    }

    val Bell: ImageVector by lazy {
        lucideIcon("Bell") {
            strokePath {
                moveTo(6f, 8f)
                arcTo(6f, 6f, 0f, false, true, 18f, 8f)
                curveTo(18f, 15f, 21f, 17f, 21f, 17f)
                horizontalLineTo(3f)
                reflectiveCurveTo(6f, 15f, 6f, 8f)
            }
            strokePath {
                moveTo(10.3f, 21f)
                arcTo(1.94f, 1.94f, 0f, false, false, 13.7f, 21f)
            }
        }
    }

    val Flag: ImageVector by lazy {
        lucideIcon("Flag") {
            strokePath {
                moveTo(4f, 15f)
                reflectiveCurveTo(5f, 14f, 8f, 14f)
                reflectiveCurveTo(13f, 16f, 16f, 16f)
                reflectiveCurveTo(20f, 15f, 20f, 15f)
                verticalLineTo(3f)
                reflectiveCurveTo(19f, 4f, 16f, 4f)
                reflectiveCurveTo(11f, 2f, 8f, 2f)
                reflectiveCurveTo(4f, 3f, 4f, 3f)
                close()
            }
            strokePath {
                moveTo(4f, 22f)
                verticalLineTo(15f)
            }
        }
    }

    val Folder: ImageVector by lazy {
        lucideIcon("Folder") {
            strokePath {
                moveTo(20f, 20f)
                arcTo(2f, 2f, 0f, false, false, 22f, 18f)
                verticalLineTo(8f)
                arcTo(2f, 2f, 0f, false, false, 20f, 6f)
                horizontalLineTo(12.1f)
                arcTo(2f, 2f, 0f, false, true, 10.4f, 5.1f)
                lineTo(9.6f, 3.9f)
                arcTo(2f, 2f, 0f, false, false, 7.93f, 3f)
                horizontalLineTo(4f)
                arcTo(2f, 2f, 0f, false, false, 2f, 5f)
                verticalLineTo(18f)
                arcTo(2f, 2f, 0f, false, false, 4f, 20f)
                close()
            }
        }
    }

    val Trash2: ImageVector by lazy {
        lucideIcon("Trash2") {
            strokePath {
                moveTo(3f, 6f)
                horizontalLineTo(21f)
            }
            strokePath {
                moveTo(19f, 6f)
                verticalLineTo(20f)
                curveTo(19f, 21f, 18f, 22f, 17f, 22f)
                horizontalLineTo(7f)
                curveTo(6f, 22f, 5f, 21f, 5f, 20f)
                verticalLineTo(6f)
            }
            strokePath {
                moveTo(8f, 6f)
                verticalLineTo(4f)
                curveTo(8f, 3f, 9f, 2f, 10f, 2f)
                horizontalLineTo(14f)
                curveTo(15f, 2f, 16f, 3f, 16f, 4f)
                verticalLineTo(6f)
            }
            strokePath {
                moveTo(10f, 11f)
                verticalLineTo(17f)
            }
            strokePath {
                moveTo(14f, 11f)
                verticalLineTo(17f)
            }
        }
    }

    val Filter: ImageVector by lazy {
        lucideIcon("Filter") {
            strokePath {
                moveTo(22f, 3f)
                horizontalLineTo(2f)
                lineTo(10f, 12.46f)
                verticalLineTo(19f)
                lineTo(14f, 21f)
                verticalLineTo(12.46f)
                close()
            }
        }
    }

    val ArrowDownWideNarrow: ImageVector by lazy {
        lucideIcon("ArrowDownWideNarrow") {
            strokePath {
                moveTo(3f, 16f)
                lineTo(7f, 20f)
                lineTo(11f, 16f)
            }
            strokePath {
                moveTo(7f, 20f)
                verticalLineTo(4f)
            }
            strokePath {
                moveTo(11f, 4f)
                horizontalLineTo(21f)
            }
            strokePath {
                moveTo(11f, 8f)
                horizontalLineTo(18f)
            }
            strokePath {
                moveTo(11f, 12f)
                horizontalLineTo(15f)
            }
        }
    }

    val Search: ImageVector by lazy {
        lucideIcon("Search") {
            strokePath {
                moveTo(19f, 11f)
                arcTo(8f, 8f, 0f, true, true, 3f, 11f)
                arcTo(8f, 8f, 0f, true, true, 19f, 11f)
                close()
            }
            strokePath {
                moveTo(21f, 21f)
                lineTo(16.65f, 16.65f)
            }
        }
    }

    val ArrowLeft: ImageVector by lazy {
        lucideIcon("ArrowLeft", autoMirror = true) {
            strokePath {
                moveTo(12f, 19f)
                lineTo(5f, 12f)
                lineTo(12f, 5f)
            }
            strokePath {
                moveTo(19f, 12f)
                horizontalLineTo(5f)
            }
        }
    }

    val X: ImageVector by lazy {
        lucideIcon("X") {
            strokePath {
                moveTo(18f, 6f)
                lineTo(6f, 18f)
            }
            strokePath {
                moveTo(6f, 6f)
                lineTo(18f, 18f)
            }
        }
    }

    val Plus: ImageVector by lazy {
        lucideIcon("Plus") {
            strokePath {
                moveTo(5f, 12f)
                horizontalLineTo(19f)
            }
            strokePath {
                moveTo(12f, 5f)
                verticalLineTo(19f)
            }
        }
    }

    val Check: ImageVector by lazy {
        lucideIcon("Check") {
            strokePath {
                moveTo(20f, 6f)
                lineTo(9f, 17f)
                lineTo(4f, 12f)
            }
        }
    }

    val Pencil: ImageVector by lazy {
        lucideIcon("Pencil") {
            strokePath {
                moveTo(17f, 3f)
                arcTo(2.85f, 2.83f, 0f, true, true, 21f, 7f)
                lineTo(7.5f, 20.5f)
                lineTo(2f, 22f)
                lineTo(3.5f, 16.5f)
                close()
            }
        }
    }

    val Clock: ImageVector by lazy {
        lucideIcon("Clock") {
            strokePath {
                moveTo(22f, 12f)
                arcTo(10f, 10f, 0f, true, true, 2f, 12f)
                arcTo(10f, 10f, 0f, true, true, 22f, 12f)
                close()
            }
            strokePath {
                moveTo(12f, 6f)
                verticalLineTo(12f)
                lineTo(16f, 14f)
            }
        }
    }

    val AlarmClock: ImageVector by lazy {
        lucideIcon("AlarmClock") {
            strokePath {
                moveTo(20f, 13f)
                arcTo(8f, 8f, 0f, true, true, 4f, 13f)
                arcTo(8f, 8f, 0f, true, true, 20f, 13f)
                close()
            }
            strokePath {
                moveTo(12f, 9f)
                verticalLineTo(13f)
                lineTo(14f, 15f)
            }
            strokePath {
                moveTo(5f, 3f)
                lineTo(2f, 6f)
            }
            strokePath {
                moveTo(22f, 6f)
                lineTo(19f, 3f)
            }
            strokePath {
                moveTo(6.38f, 18.7f)
                lineTo(4f, 21f)
            }
            strokePath {
                moveTo(17.64f, 18.67f)
                lineTo(20f, 21f)
            }
        }
    }

    val Sparkles: ImageVector by lazy {
        lucideIcon("Sparkles") {
            strokePath {
                moveTo(12f, 3f)
                lineTo(14.5f, 9.5f)
                lineTo(21f, 12f)
                lineTo(14.5f, 14.5f)
                lineTo(12f, 21f)
                lineTo(9.5f, 14.5f)
                lineTo(3f, 12f)
                lineTo(9.5f, 9.5f)
                close()
            }
        }
    }

    val Settings: ImageVector by lazy {
        lucideIcon("Settings") {
            strokePath {
                moveTo(15f, 12f)
                arcTo(3f, 3f, 0f, true, true, 9f, 12f)
                arcTo(3f, 3f, 0f, true, true, 15f, 12f)
                close()
            }
            strokePath {
                moveTo(19.4f, 15f)
                arcTo(1.65f, 1.65f, 0f, false, false, 19.73f, 16.82f)
                lineTo(19.79f, 16.88f)
                arcTo(2f, 2f, 0f, false, true, 16.96f, 19.71f)
                lineTo(16.9f, 19.65f)
                arcTo(1.65f, 1.65f, 0f, false, false, 15.08f, 19.32f)
                arcTo(1.65f, 1.65f, 0f, false, false, 14.08f, 20.83f)
                verticalLineTo(21f)
                arcTo(2f, 2f, 0f, false, true, 10.08f, 21f)
                verticalLineTo(20.91f)
                arcTo(1.65f, 1.65f, 0f, false, false, 9f, 19.4f)
                arcTo(1.65f, 1.65f, 0f, false, false, 7.18f, 19.73f)
                lineTo(7.12f, 19.79f)
                arcTo(2f, 2f, 0f, false, true, 4.29f, 16.96f)
                lineTo(4.35f, 16.9f)
                arcTo(1.65f, 1.65f, 0f, false, false, 4.68f, 15.08f)
                arcTo(1.65f, 1.65f, 0f, false, false, 3.17f, 14.08f)
                horizontalLineTo(3f)
                arcTo(2f, 2f, 0f, false, true, 3f, 10.08f)
                horizontalLineTo(3.09f)
                arcTo(1.65f, 1.65f, 0f, false, false, 4.6f, 9f)
                arcTo(1.65f, 1.65f, 0f, false, false, 4.27f, 7.18f)
                lineTo(4.21f, 7.12f)
                arcTo(2f, 2f, 0f, false, true, 7.04f, 4.29f)
                lineTo(7.1f, 4.35f)
                arcTo(1.65f, 1.65f, 0f, false, false, 8.92f, 4.68f)
                horizontalLineTo(9f)
                arcTo(1.65f, 1.65f, 0f, false, false, 10f, 3.17f)
                verticalLineTo(3f)
                arcTo(2f, 2f, 0f, false, true, 14f, 3f)
                verticalLineTo(3.09f)
                arcTo(1.65f, 1.65f, 0f, false, false, 15f, 4.6f)
                arcTo(1.65f, 1.65f, 0f, false, false, 16.82f, 4.27f)
                lineTo(16.88f, 4.21f)
                arcTo(2f, 2f, 0f, false, true, 19.71f, 7.04f)
                lineTo(19.65f, 7.1f)
                arcTo(1.65f, 1.65f, 0f, false, false, 19.32f, 8.92f)
                verticalLineTo(9f)
                arcTo(1.65f, 1.65f, 0f, false, false, 20.83f, 10f)
                horizontalLineTo(21f)
                arcTo(2f, 2f, 0f, false, true, 21f, 14f)
                horizontalLineTo(20.91f)
                arcTo(1.65f, 1.65f, 0f, false, false, 19.4f, 15f)
                close()
            }
        }
    }

    val Database: ImageVector by lazy {
        lucideIcon("Database") {
            strokePath {
                moveTo(21f, 5f)
                arcTo(9f, 3f, 0f, true, true, 3f, 5f)
                arcTo(9f, 3f, 0f, true, true, 21f, 5f)
                close()
            }
            strokePath {
                moveTo(3f, 5f)
                verticalLineTo(19f)
                arcTo(9f, 3f, 0f, false, false, 21f, 19f)
                verticalLineTo(5f)
            }
            strokePath {
                moveTo(3f, 12f)
                arcTo(9f, 3f, 0f, false, false, 21f, 12f)
            }
        }
    }

    val Layers: ImageVector by lazy {
        lucideIcon("Layers") {
            strokePath {
                moveTo(12f, 2f)
                lineTo(2f, 7f)
                lineTo(12f, 12f)
                lineTo(22f, 7f)
                close()
            }
            strokePath {
                moveTo(2f, 17f)
                lineTo(12f, 22f)
                lineTo(22f, 17f)
            }
            strokePath {
                moveTo(2f, 12f)
                lineTo(12f, 17f)
                lineTo(22f, 12f)
            }
        }
    }

    val BookOpen: ImageVector by lazy {
        lucideIcon("BookOpen") {
            strokePath {
                moveTo(2f, 3f)
                horizontalLineTo(8f)
                arcTo(4f, 4f, 0f, false, true, 12f, 7f)
                verticalLineTo(21f)
                arcTo(3f, 3f, 0f, false, false, 9f, 18f)
                horizontalLineTo(2f)
                close()
            }
            strokePath {
                moveTo(22f, 3f)
                horizontalLineTo(16f)
                arcTo(4f, 4f, 0f, false, false, 12f, 7f)
                verticalLineTo(21f)
                arcTo(3f, 3f, 0f, false, true, 15f, 18f)
                horizontalLineTo(22f)
                close()
            }
        }
    }

    val Share2: ImageVector by lazy {
        lucideIcon("Share2") {
            strokePath {
                moveTo(21f, 5f)
                arcTo(3f, 3f, 0f, true, true, 15f, 5f)
                arcTo(3f, 3f, 0f, true, true, 21f, 5f)
                close()
            }
            strokePath {
                moveTo(9f, 12f)
                arcTo(3f, 3f, 0f, true, true, 3f, 12f)
                arcTo(3f, 3f, 0f, true, true, 9f, 12f)
                close()
            }
            strokePath {
                moveTo(21f, 19f)
                arcTo(3f, 3f, 0f, true, true, 15f, 19f)
                arcTo(3f, 3f, 0f, true, true, 21f, 19f)
                close()
            }
            strokePath {
                moveTo(8.59f, 13.51f)
                lineTo(15.42f, 17.49f)
            }
            strokePath {
                moveTo(15.41f, 6.51f)
                lineTo(8.59f, 10.49f)
            }
        }
    }

    val Copy: ImageVector by lazy {
        lucideIcon("Copy") {
            strokePath {
                moveTo(10f, 8f)
                horizontalLineTo(20f)
                arcTo(2f, 2f, 0f, false, true, 22f, 10f)
                verticalLineTo(20f)
                arcTo(2f, 2f, 0f, false, true, 20f, 22f)
                horizontalLineTo(10f)
                arcTo(2f, 2f, 0f, false, true, 8f, 20f)
                verticalLineTo(10f)
                arcTo(2f, 2f, 0f, false, true, 10f, 8f)
                close()
            }
            strokePath {
                moveTo(4f, 16f)
                curveTo(2.9f, 16f, 2f, 15.1f, 2f, 14f)
                verticalLineTo(4f)
                curveTo(2f, 2.9f, 2.9f, 2f, 4f, 2f)
                horizontalLineTo(14f)
                curveTo(15.1f, 2f, 16f, 2.9f, 16f, 4f)
            }
        }
    }

    val RefreshCw: ImageVector by lazy {
        lucideIcon("RefreshCw") {
            strokePath {
                moveTo(3f, 12f)
                arcTo(9f, 9f, 0f, false, true, 18.36f, 5.64f)
                lineTo(21f, 8f)
            }
            strokePath {
                moveTo(21f, 3f)
                verticalLineTo(8f)
                horizontalLineTo(16f)
            }
            strokePath {
                moveTo(21f, 12f)
                arcTo(9f, 9f, 0f, false, true, 5.64f, 18.36f)
                lineTo(3f, 16f)
            }
            strokePath {
                moveTo(8f, 16f)
                horizontalLineTo(3f)
                verticalLineTo(21f)
            }
        }
    }

    val MoreVertical: ImageVector by lazy {
        lucideIcon("MoreVertical") {
            strokePath {
                moveTo(13f, 12f)
                arcTo(1f, 1f, 0f, true, true, 11f, 12f)
                arcTo(1f, 1f, 0f, true, true, 13f, 12f)
                close()
            }
            strokePath {
                moveTo(13f, 5f)
                arcTo(1f, 1f, 0f, true, true, 11f, 5f)
                arcTo(1f, 1f, 0f, true, true, 13f, 5f)
                close()
            }
            strokePath {
                moveTo(13f, 19f)
                arcTo(1f, 1f, 0f, true, true, 11f, 19f)
                arcTo(1f, 1f, 0f, true, true, 13f, 19f)
                close()
            }
        }
    }

    val Tag: ImageVector by lazy {
        lucideIcon("Tag") {
            strokePath {
                moveTo(12.586f, 2.586f)
                arcTo(2f, 2f, 0f, false, false, 11.172f, 2f)
                horizontalLineTo(4f)
                arcTo(2f, 2f, 0f, false, false, 2f, 4f)
                verticalLineTo(11.172f)
                arcTo(2f, 2f, 0f, false, false, 2.586f, 12.586f)
                lineTo(11.29f, 21.29f)
                arcTo(2.41f, 2.41f, 0f, false, false, 14.7f, 21.29f)
                lineTo(21.29f, 14.7f)
                arcTo(2.41f, 2.41f, 0f, false, false, 21.29f, 11.29f)
                close()
            }
            strokePath {
                moveTo(7.5f, 7.5f)
                horizontalLineTo(7.51f)
            }
        }
    }

    val Vibrate: ImageVector by lazy {
        lucideIcon("Vibrate") {
            strokePath {
                moveTo(2f, 8f)
                lineTo(4f, 10f)
                lineTo(2f, 12f)
                lineTo(4f, 14f)
                lineTo(2f, 16f)
            }
            strokePath {
                moveTo(22f, 8f)
                lineTo(20f, 10f)
                lineTo(22f, 12f)
                lineTo(20f, 14f)
                lineTo(22f, 16f)
            }
            strokePath {
                moveTo(9f, 5f)
                horizontalLineTo(15f)
                arcTo(1f, 1f, 0f, false, true, 16f, 6f)
                verticalLineTo(18f)
                arcTo(1f, 1f, 0f, false, true, 15f, 19f)
                horizontalLineTo(9f)
                arcTo(1f, 1f, 0f, false, true, 8f, 18f)
                verticalLineTo(6f)
                arcTo(1f, 1f, 0f, false, true, 9f, 5f)
                close()
            }
        }
    }
}
