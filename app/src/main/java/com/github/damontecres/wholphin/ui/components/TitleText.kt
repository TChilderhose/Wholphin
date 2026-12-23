package com.github.damontecres.wholphin.ui.components

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.heightIn
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.sp
import androidx.tv.material3.MaterialTheme
import androidx.tv.material3.Text
import com.github.damontecres.wholphin.data.model.BaseItem

@Composable
fun TitleText(
    title: String?,
    modifier: Modifier = Modifier,
    maxHeight: Dp = HeaderUtils.logoHeight,
    style: TextStyle = MaterialTheme.typography.headlineSmall.copy(fontSize = 25.sp),
) {
    Text(
        text = title ?: "",
        color = MaterialTheme.colorScheme.onSurface,
        style = style,
        fontWeight = FontWeight.Bold,
        maxLines = 2,
        overflow = TextOverflow.Ellipsis,
        modifier = modifier.heightIn(max = maxHeight),
    )
}

@Composable
fun TitleText(
    item: BaseItem?,
    modifier: Modifier = Modifier,
) = TitleText(item?.title, modifier)

@Composable
fun CenteredTitleText(
    item: BaseItem?,
    modifier: Modifier = Modifier,
) {
    Box(contentAlignment = Alignment.Center, modifier = modifier) {
        TitleText(item?.title)
    }
}
