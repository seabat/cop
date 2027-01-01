package dev.seabat.cop.ui.components

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutLinearInEasing
import androidx.compose.animation.core.LinearOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Stable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import dev.seabat.cop.ui.media.CaptureRange
import dev.seabat.cop.ui.theme.CopTheme
import dev.seabat.cop.ui.util.isReduceMotionEnabled
import kotlin.math.roundToInt

private const val CLOSE_MILLIS = 120
private const val CLOSED_MILLIS = 40
private const val OPEN_MILLIS = 140
private val EDGE_WIDTH = 2.dp

/** [ShutterOverlay] の動き */
@Stable
class ShutterState(
    initialClosedFraction: Float = 0f
) {
    private val animation = Animatable(initialClosedFraction)

    /** 閉じている割合。0なら開いていて、1なら閉じきっている */
    val closedFraction: Float get() = animation.value

    /** 閉じてから開く。端末の設定で画面の動きを減らしていれば、何もしない */
    suspend fun play() {
        if (isReduceMotionEnabled()) return
        animation.animateTo(1f, tween(CLOSE_MILLIS, easing = FastOutLinearInEasing))
        animation.animateTo(0f, tween(OPEN_MILLIS, delayMillis = CLOSED_MILLIS, easing = LinearOutSlowInEasing))
    }
}

/** ページの上に重ねて、[range] の中を上下から閉じるシャッター。開いている間は何も描かず、下のページの操作も妨げない */
@Composable
fun ShutterOverlay(state: ShutterState, range: CaptureRange, modifier: Modifier = Modifier) {
    val shutterColor = MaterialTheme.colorScheme.scrim
    // 黒いページでも、閉じる動きが見えるようにする
    val edgeColor = MaterialTheme.colorScheme.outline

    Canvas(modifier = modifier.fillMaxSize()) {
        val closedFraction = state.closedFraction
        if (closedFraction <= 0f) return@Canvas
        val pageHeight = size.height.roundToInt()
        val top = range.topPx(pageHeight).toFloat()
        val bottom = range.bottomPx(pageHeight).toFloat()
        val shutterSize = Size(size.width, (bottom - top) / 2 * closedFraction)
        val edge = EDGE_WIDTH.toPx().coerceAtMost(shutterSize.height)
        drawRect(shutterColor, topLeft = Offset(0f, top), size = shutterSize)
        drawRect(shutterColor, topLeft = Offset(0f, bottom - shutterSize.height), size = shutterSize)
        drawRect(edgeColor, topLeft = Offset(0f, top + shutterSize.height - edge), size = Size(size.width, edge))
        drawRect(edgeColor, topLeft = Offset(0f, bottom - shutterSize.height), size = Size(size.width, edge))
    }
}

@Preview
@Composable
private fun ShutterOverlayPreview() {
    CopTheme {
        Box(modifier = Modifier.background(MaterialTheme.colorScheme.background)) {
            ShutterOverlay(state = ShutterState(initialClosedFraction = 0.6f), range = CaptureRange.Full)
        }
    }
}
