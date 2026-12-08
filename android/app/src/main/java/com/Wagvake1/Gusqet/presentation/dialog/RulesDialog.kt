package com.Wagvake1.Gusqet.presentation.dialog

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.Wagvake1.Gusqet.R
import com.Wagvake1.Gusqet.core.theme.AccentSecondary
import com.Wagvake1.Gusqet.core.theme.SurfaceElevated
import com.Wagvake1.Gusqet.core.theme.TextPrimary
import com.Wagvake1.Gusqet.core.theme.TextSecondary

@Composable
fun RulesDialog(onClose: () -> Unit) {
    AlertDialog(
        onDismissRequest = onClose,
        shape = RoundedCornerShape(22.dp),
        containerColor = SurfaceElevated,
        titleContentColor = TextPrimary,
        textContentColor = TextSecondary,
        title = {
            Text(
                text = stringResource(R.string.rules_title),
                style = MaterialTheme.typography.titleMedium,
                color = TextPrimary
            )
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(
                    text = stringResource(R.string.rules_step_one),
                    style = MaterialTheme.typography.bodyMedium,
                    color = TextSecondary
                )
                Text(
                    text = stringResource(R.string.rules_step_two),
                    style = MaterialTheme.typography.bodyMedium,
                    color = TextSecondary
                )
                Text(
                    text = stringResource(R.string.rules_step_three),
                    style = MaterialTheme.typography.bodyMedium,
                    color = TextSecondary
                )
                Text(
                    text = stringResource(R.string.rules_step_four),
                    style = MaterialTheme.typography.bodyMedium,
                    color = TextSecondary
                )
                Text(
                    text = stringResource(R.string.rules_legend),
                    style = MaterialTheme.typography.labelSmall,
                    color = AccentSecondary
                )
            }
        },
        confirmButton = {
            TextButton(onClick = onClose) {
                Text(
                    text = stringResource(R.string.close),
                    style = MaterialTheme.typography.labelSmall,
                    color = AccentSecondary
                )
            }
        }
    )
}
