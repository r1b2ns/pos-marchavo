package com.possatstack.app.ui.onboarding

import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.possatstack.app.R
import com.possatstack.app.ui.components.PrimaryButton
import com.possatstack.app.ui.components.SecondaryButton

@Composable
fun ProtectMoneyScreen(
    onBackup: () -> Unit,
    onLater: () -> Unit,
) {
    OnboardingPage(
        title = stringResource(R.string.protect_title),
        message = stringResource(R.string.protect_message),
        art = { RecoveryArt() },
        buttons = {
            PrimaryButton(label = stringResource(R.string.backup_write_now), onClick = onBackup)
            SecondaryButton(
                label = stringResource(R.string.protect_later),
                onClick = onLater,
                modifier = Modifier.padding(top = 12.dp),
            )
        },
        content = {},
    )
}
