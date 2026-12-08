package com.Wagvake1.Gusqet.presentation.game

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.width
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.Wagvake1.Gusqet.R
import com.Wagvake1.Gusqet.core.theme.TextSecondary

@Composable
fun BeadQueueStrip(
    queue: List<Int>,
    modifier: Modifier = Modifier
) {
    if (queue.isEmpty()) return
    Row(
        modifier = modifier,
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        Text(
            text = stringResource(R.string.queue_label),
            style = MaterialTheme.typography.labelSmall,
            fontSize = 9.sp,
            color = TextSecondary
        )
        Spacer(modifier = Modifier.width(2.dp))
        queue.forEachIndexed { position, color ->
            BeadCell(
                color = color,
                size = if (position == 0) 30.dp else 24.dp,
                contentDescription = if (position == 0) {
                    stringResource(R.string.cd_next_bead)
                } else {
                    null
                }
            )
        }
    }
}
