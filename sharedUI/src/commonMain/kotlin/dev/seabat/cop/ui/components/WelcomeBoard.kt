package dev.seabat.cop.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import dev.seabat.cop.ui.theme.CopTheme
import dev.seabat.cop.ui.theme.boardChalk
import dev.seabat.cop.ui.theme.boardSurface
import dev.seabat.cop.ui.theme.boardWoodBottom
import dev.seabat.cop.ui.theme.boardWoodLeft
import dev.seabat.cop.ui.theme.boardWoodLeg
import dev.seabat.cop.ui.theme.boardWoodRight
import dev.seabat.cop.ui.theme.boardWoodTop

private val FRAME_WIDTH = 10.dp
private val LEG_HEIGHT = 18.dp
private val LEG_WIDTH = 12.dp

/**
 * 店先に立てる、木枠の黒板のウェルカムボード。[content] を黒板に貼ったように見せる
 *
 * 枠は [content] の大きさに合わせて描くため、縦幅の違う画像も入れられる
 *
 * @param title 黒板の上に書く飾りの文字。筆記体で表示するため、英字にする
 */
@Composable
fun WelcomeBoard(title: String, modifier: Modifier = Modifier, content: @Composable () -> Unit) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(8.dp),
        modifier =
            modifier
                .fillMaxWidth()
                .drawBehind {
                    drawLegs()
                    drawBoard()
                }.padding(bottom = LEG_HEIGHT)
                .padding(FRAME_WIDTH)
                .padding(start = 10.dp, top = 8.dp, end = 10.dp, bottom = 14.dp)
    ) {
        Text(
            text = title,
            style = MaterialTheme.typography.headlineSmall,
            fontFamily = FontFamily.Cursive,
            color = boardChalk,
            // 飾りの文字なので、読み上げない
            modifier = Modifier.clearAndSetSemantics {}
        )
        content()
    }
}

/** 下に開いた2本の脚。上の端は枠に隠れる */
private fun DrawScope.drawLegs() {
    val legWidth = LEG_WIDTH.toPx()
    val top = size.height - LEG_HEIGHT.toPx()
    val spread = 6.dp.toPx()
    val inset = 28.dp.toPx()
    drawPolygon(
        boardWoodLeg,
        listOf(
            Offset(inset, top),
            Offset(inset + legWidth, top),
            Offset(inset + legWidth - spread, size.height),
            Offset(inset - spread, size.height)
        )
    )
    drawPolygon(
        boardWoodLeg,
        listOf(
            Offset(size.width - inset - legWidth, top),
            Offset(size.width - inset, top),
            Offset(size.width - inset + spread, size.height),
            Offset(size.width - inset - legWidth + spread, size.height)
        )
    )
}

/** 木枠と黒板の面。枠は、光が左上から当たったように、辺ごとに明るさを変える */
private fun DrawScope.drawBoard() {
    val frame = FRAME_WIDTH.toPx()
    val right = size.width
    val bottom = size.height - LEG_HEIGHT.toPx()
    val outer = listOf(Offset.Zero, Offset(right, 0f), Offset(right, bottom), Offset(0f, bottom))
    val inner =
        listOf(
            Offset(frame, frame),
            Offset(right - frame, frame),
            Offset(right - frame, bottom - frame),
            Offset(frame, bottom - frame)
        )
    listOf(boardWoodTop, boardWoodRight, boardWoodBottom, boardWoodLeft).forEachIndexed { index, color ->
        val next = (index + 1) % outer.size
        drawPolygon(color, listOf(outer[index], outer[next], inner[next], inner[index]))
    }

    val surfaceSize = Size(right - frame * 2, bottom - frame * 2)
    drawRect(color = boardSurface, topLeft = inner.first(), size = surfaceSize)
    // チョークを消した跡
    drawRect(
        brush =
            Brush.linearGradient(
                0f to boardChalk.copy(alpha = 0.10f),
                0.35f to Color.Transparent,
                0.7f to boardChalk.copy(alpha = 0.06f),
                1f to Color.Transparent,
                start = inner[0],
                end = inner[2]
            ),
        topLeft = inner.first(),
        size = surfaceSize
    )
    // チョークで引いた縁の線
    val lineInset = 4.dp.toPx()
    drawRect(
        color = boardChalk.copy(alpha = 0.45f),
        topLeft = inner.first() + Offset(lineInset, lineInset),
        size = Size(surfaceSize.width - lineInset * 2, surfaceSize.height - lineInset * 2),
        style = Stroke(width = 1.dp.toPx())
    )
}

private fun DrawScope.drawPolygon(color: Color, points: List<Offset>) {
    val path =
        Path().apply {
            moveTo(points.first().x, points.first().y)
            points.drop(1).forEach { lineTo(it.x, it.y) }
            close()
        }
    drawPath(path, color)
}

@Preview
@Composable
private fun WelcomeBoardPreview() {
    CopTheme {
        WelcomeBoard(title = "Reservation") {
            Box(modifier = Modifier.fillMaxWidth().aspectRatio(0.66f).background(MaterialTheme.colorScheme.surface))
        }
    }
}

/** 縦幅を狭くして撮った画像 */
@Preview
@Composable
private fun WelcomeBoardShortPreview() {
    CopTheme {
        WelcomeBoard(title = "Reservation") {
            Box(modifier = Modifier.fillMaxWidth().aspectRatio(1.32f).background(MaterialTheme.colorScheme.surface))
        }
    }
}
