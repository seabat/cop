package dev.seabat.cop.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.Orientation
import androidx.compose.foundation.gestures.draggable
import androidx.compose.foundation.gestures.rememberDraggableState
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.shape.GenericShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import dev.seabat.cop.ui.media.CaptureRange
import dev.seabat.cop.ui.theme.CopTheme
import kotlin.math.roundToInt

private const val DIM_ALPHA = 0.6f
private val EDGE_WIDTH = 2.dp
private val HANDLE_WIDTH = 40.dp
private val HANDLE_LINE_HEIGHT = 4.dp
private val HANDLE_LINE_GAP = 6.dp
private val HANDLE_MIN_SPACE = 32.dp

/**
 * ページの上に重ねて、[range] の外を暗くする。暗い部分を上下にドラッグすると、範囲を動かせる
 *
 * Android は画面に出ている内容をそのまま写すため、範囲の中には何も描かない。範囲の中の操作は、下のページに届く
 *
 * @param onMove 動かした量を、ページの高さに対する割合で渡す。下が正
 */
@Composable
fun CaptureRangeOverlay(range: CaptureRange, onMove: (Float) -> Unit, modifier: Modifier = Modifier) {
    var height by remember { mutableIntStateOf(0) }
    val dragState = rememberDraggableState { delta -> if (height > 0) onMove(delta / height) }
    val dimColor = MaterialTheme.colorScheme.scrim.copy(alpha = DIM_ALPHA)
    val edgeColor = MaterialTheme.colorScheme.primary
    // 暗くした上に描くため、ライトとダークのどちらでも明るい色にする
    val handleColor = Color.White

    Box(
        modifier =
            modifier
                .fillMaxSize()
                .onSizeChanged { height = it.height }
                // 描く所と触れる所の両方を、範囲の外だけにする。部品を上下に分けると、ドラッグ中に部品そのものが動き、
                // 指の移動量を正しく測れない
                .clip(outsideOf(range))
                .background(dimColor)
                .drawBehind {
                    val pageHeight = size.height.roundToInt()
                    val top = range.topPx(pageHeight).toFloat()
                    val bottom = range.bottomPx(pageHeight).toFloat()
                    val edge = EDGE_WIDTH.toPx()
                    drawRect(edgeColor, topLeft = Offset(0f, top - edge), size = Size(size.width, edge))
                    drawRect(edgeColor, topLeft = Offset(0f, bottom), size = Size(size.width, edge))
                    drawHandle(handleColor, from = 0f, to = top)
                    drawHandle(handleColor, from = bottom, to = size.height)
                }.draggable(state = dragState, orientation = Orientation.Vertical)
    )
}

private fun outsideOf(range: CaptureRange): Shape =
    GenericShape { size, _ ->
        val pageHeight = size.height.roundToInt()
        addRect(Rect(0f, 0f, size.width, range.topPx(pageHeight).toFloat()))
        addRect(Rect(0f, range.bottomPx(pageHeight).toFloat(), size.width, size.height))
    }

/** 動かせることを示す2本の線。[from] から [to] までの真ん中に描き、狭くて入らなければ描かない */
private fun DrawScope.drawHandle(color: Color, from: Float, to: Float) {
    if (to - from < HANDLE_MIN_SPACE.toPx()) return
    val lineSize = Size(HANDLE_WIDTH.toPx(), HANDLE_LINE_HEIGHT.toPx())
    val left = (size.width - lineSize.width) / 2
    val center = (from + to) / 2
    val gap = HANDLE_LINE_GAP.toPx()
    listOf(center - gap / 2 - lineSize.height, center + gap / 2).forEach { y ->
        drawRoundRect(color, topLeft = Offset(left, y), size = lineSize, cornerRadius = CornerRadius(lineSize.height / 2))
    }
}

@Preview
@Composable
private fun CaptureRangeOverlayPreview() {
    CopTheme {
        Box(modifier = Modifier.background(MaterialTheme.colorScheme.background)) {
            CaptureRangeOverlay(range = CaptureRange.Half.movedBy(0.25f), onMove = {})
        }
    }
}
