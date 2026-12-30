package dev.seabat.cop.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.wrapContentWidth
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import cop.sharedui.generated.resources.Res
import cop.sharedui.generated.resources.cake_24px
import dev.seabat.cop.domain.model.Report
import dev.seabat.cop.ui.util.dateTimeText

private val IMAGE_WIDTH = 112.dp

/** 一覧に出すレポートのカード */
@Composable
fun ReportCard(report: Report, onClick: () -> Unit, modifier: Modifier = Modifier) {
    Card(
        onClick = onClick,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow),
        modifier = modifier.fillMaxWidth()
    ) {
        Box(contentAlignment = Alignment.CenterStart) {
            // 感想の分だけカードが高くなるため、画像はカードの高さに合わせて伸ばす
            RecordImage(
                image = report.displayImagePath,
                emptyIcon = Res.drawable.cake_24px,
                modifier = Modifier.matchParentSize().wrapContentWidth(Alignment.Start).width(IMAGE_WIDTH)
            )
            Column(
                verticalArrangement = Arrangement.spacedBy(4.dp, Alignment.CenterVertically),
                modifier =
                    Modifier
                        .padding(start = IMAGE_WIDTH)
                        .heightIn(min = IMAGE_WIDTH)
                        .padding(horizontal = 16.dp, vertical = 12.dp)
            ) {
                Text(
                    text = dateTimeText(report.dateTime),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Text(
                    text = report.sweetsName,
                    style = MaterialTheme.typography.titleMedium,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = report.shopName,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                RatingStars(rating = report.rating)
                if (report.comment.isNotEmpty()) {
                    Text(
                        text = report.comment,
                        style = MaterialTheme.typography.bodySmall,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }
    }
}
