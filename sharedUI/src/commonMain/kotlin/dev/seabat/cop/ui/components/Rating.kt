package dev.seabat.cop.ui.components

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
import cop.sharedui.generated.resources.rating_clear_hint
import cop.sharedui.generated.resources.rating_none
import cop.sharedui.generated.resources.rating_value
import cop.sharedui.generated.resources.star_24px
import cop.sharedui.generated.resources.star_border_24px
import dev.seabat.cop.ui.theme.CopTheme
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

/** 評価の入力。選んでいる星をもう一度押すと未評価に戻る */
@Composable
fun RatingInput(rating: Int?, onRatingChange: (Int?) -> Unit, modifier: Modifier = Modifier) {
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
                                onRatingChange(if (value == rating) null else value)
                            }.semantics { contentDescription = description },
                    contentAlignment = Alignment.Center
                ) {
                    Star(isFilled = value <= (rating ?: 0), modifier = Modifier.size(32.dp))
                }
            }
        }
        if (rating != null) {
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
            RatingInput(rating = 3, onRatingChange = {})
        }
    }
}
