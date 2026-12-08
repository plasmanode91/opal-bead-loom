package com.Wagvake1.Gusqet.presentation.game

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.Wagvake1.Gusqet.R
import com.Wagvake1.Gusqet.core.config.GameConfig
import com.Wagvake1.Gusqet.core.theme.AccentPrimary
import com.Wagvake1.Gusqet.core.theme.AccentSecondary
import com.Wagvake1.Gusqet.core.theme.SurfaceRaised
import com.Wagvake1.Gusqet.core.theme.TextPrimary
import com.Wagvake1.Gusqet.core.theme.TextSecondary

@Composable
fun SlotChipRow(
    selected: Int,
    usable: Set<Int>,
    enabled: Boolean,
    onSelect: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        for (slot in 0 until GameConfig.LANES) {
            SlotChip(
                slot = slot,
                active = slot == selected,
                usable = usable.contains(slot),
                enabled = enabled,
                onSelect = onSelect,
                modifier = Modifier.weight(1f)
            )
        }
    }
}

@Composable
private fun SlotChip(
    slot: Int,
    active: Boolean,
    usable: Boolean,
    enabled: Boolean,
    onSelect: (Int) -> Unit,
    modifier: Modifier
) {
    val label = stringResource(R.string.slot_number, slot + 1)
    val description = stringResource(R.string.cd_slot, slot + 1)
    val activeState = stringResource(
        if (active) R.string.state_selected else R.string.state_not_selected
    )
    val scale by animateFloatAsState(
        targetValue = if (active) 1.04f else 1f,
        animationSpec = spring(dampingRatio = 0.55f, stiffness = 380f)
    )
    Box(
        modifier = modifier
            .height(48.dp)
            .scale(scale)
            .background(
                color = if (active) {
                    AccentPrimary.copy(alpha = 0.26f)
                } else {
                    SurfaceRaised.copy(alpha = 0.82f)
                },
                shape = RoundedCornerShape(14.dp)
            )
            .border(
                width = 1.dp,
                color = if (active) AccentPrimary else Color.White.copy(alpha = 0.10f),
                shape = RoundedCornerShape(14.dp)
            )
            .semantics {
                contentDescription = description
                stateDescription = activeState
            }
            .clickable(enabled = enabled) { onSelect(slot) },
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
            fontSize = 15.sp,
            color = if (active) TextPrimary else TextSecondary
        )
        if (usable) {
            Box(
                modifier = Modifier
                    .size(5.dp)
                    .offset(y = 14.dp)
                    .background(color = AccentSecondary, shape = CircleShape)
            )
        }
    }
}
