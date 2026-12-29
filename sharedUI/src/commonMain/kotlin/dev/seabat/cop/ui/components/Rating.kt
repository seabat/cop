package dev.seabat.cop.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import cop.sharedui.generated.resources.Res
import cop.sharedui.generated.resources.rating_average
import cop.sharedui.generated.resources.rating_clear_hint
import cop.sharedui.generated.resources.rating_none
import cop.sharedui.generated.resources.rating_value
import cop.sharedui.generated.resources.star_24px
import cop.sharedui.generated.resources.star_border_24px
import dev.seabat.cop.ui.theme.CopTheme
import dev.seabat.cop.ui.util.formatRating
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource

private const val MAX_RATING = 5

/** 評価の表示。未評価なら「評価なし」と出す */
@Composable
fun RatingStars(rating: Int?, modifier: Modifier = Modifier) {
    if (rating == null) {
        Text(
            text = stringResource(Res.string.rating_none),
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = modifier
        )
        return
    }
    val description = stringResource(Res.string.rating_value, rating)
    Row(modifier = modifier.clearAndSetSemantics { contentDescription = description }) {
        for (value in 1..MAX_RATING) {
            Star(isFilled = value <= rating, modifier = Modifier.size(18.dp))
        }
    }
}

/** レポートの評価の平均の表示。レポートがなければ「評価なし」と出す */
@Composable
fun AverageRating(rating: Double?, modifier: Modifier = Modifier) {
    if (rating == null) {
        RatingStars(rating = null, modifier = modifier)
        return
    }
    val value = formatRating(rating)
    val description = stringResource(Res.string.rating_average, value)
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(4.dp),
        modifier = modifier.clearAndSetSemantics { contentDescription = description }
    ) {
        Star(isFilled = true, modifier = Modifier.size(18.dp))
        Text(text = value, style = MaterialTheme.typography.bodyMedium)
    }
}

/**
 * 評価の入力
 *
 * @param isClearable 選んでいる星をもう一度押すと、未評価に戻せるか。評価が必須なら false にする
 */
@Composable
fun RatingInput(
    rating: Int?,
    onRatingChange: (Int?) -> Unit,
    modifier: Modifier = Modifier,
    isClearable: Boolean = true
) {
    Column(modifier = modifier) {
        Row(modifier = Modifier.selectableGroup()) {
            for (value in 1..MAX_RATING) {
                val description = stringResource(Res.string.rating_value, value)
                Box(
                    modifier =
                        Modifier
                            .size(48.dp)
                            .clip(CircleShape)
                            .selectable(selected = value == rating, role = Role.RadioButton) {
                                onRatingChange(if (isClearable && value == rating) null else value)
                            }.semantics { contentDescription = description },
                    contentAlignment = Alignment.Center
                ) {
                    Star(isFilled = value <= (rating ?: 0), modifier = Modifier.size(32.dp))
                }
            }
        }
        if (isClearable && rating != null) {
            Text(
                text = stringResource(Res.string.rating_clear_hint),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
private fun Star(isFilled: Boolean, modifier: Modifier = Modifier) {
    Icon(
        painter = painterResource(if (isFilled) Res.drawable.star_24px else Res.drawable.star_border_24px),
        contentDescription = null,
        tint = if (isFilled) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outline,
        modifier = modifier
    )
}

@Preview
@Composable
private fun RatingPreview() {
    CopTheme {
        Column {
            RatingStars(rating = 4)
            AverageRating(rating = 4.25)
            RatingInput(rating = 3, onRatingChange = {})
        }
    }
}
