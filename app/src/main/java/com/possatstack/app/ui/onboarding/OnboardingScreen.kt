package com.possatstack.app.ui.onboarding

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.isImeVisible
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.possatstack.app.R
import com.possatstack.app.ui.components.InfoBanner
import com.possatstack.app.ui.components.PrimaryButton
import com.possatstack.app.ui.components.SecondaryButton
import com.possatstack.app.ui.settings.SettingsViewModel
import com.possatstack.app.ui.theme.BitcoinOrange
import com.possatstack.app.ui.theme.PosInk
import com.possatstack.app.ui.theme.PosLine
import com.possatstack.app.ui.theme.PosMuted
import com.possatstack.app.ui.theme.PosSuccess
import com.possatstack.app.ui.theme.PosWarning
import kotlinx.coroutines.delay

private const val SETTLED_MS = 900L
private const val LATE_MS = 2_500L
private const val LONGEST_WAIT_MS = 10_000L
private const val TALL_SCREEN_DP = 640

data class SetupProgress(
    val hasWallet: Boolean = false,
    val isWorking: Boolean = false,
    val hasFailed: Boolean = false,
    val isReceiving: Boolean = false,
    val isReceivingLate: Boolean = false,
    val isInDollars: Boolean = false,
    val isBackupConfirmed: Boolean = false,
)

private enum class OnboardingStep { NAME, MONEY, BACKUP, PREPARING, READY }

@Composable
fun OnboardingScreen(
    initialName: String,
    progress: SetupProgress,
    onPrepare: (name: String, keepsInDollars: Boolean) -> Unit,
    onRestore: () -> Unit,
    onBackup: () -> Unit,
    onFinish: () -> Unit,
) {
    var step by rememberSaveable { mutableStateOf(OnboardingStep.NAME) }
    var name by rememberSaveable { mutableStateOf(initialName) }
    var keepsInDollars by rememberSaveable { mutableStateOf<Boolean?>(null) }
    var wantsBackup by rememberSaveable { mutableStateOf(false) }
    val storeName = name.trim()
    val prepare = { onPrepare(storeName, keepsInDollars == true) }

    BackHandler(enabled = step == OnboardingStep.MONEY) { step = OnboardingStep.NAME }
    BackHandler(enabled = step == OnboardingStep.BACKUP) { step = OnboardingStep.MONEY }
    BackHandler(enabled = step == OnboardingStep.PREPARING) { }

    when (step) {
        OnboardingStep.NAME ->
            NameQuestion(
                name = name,
                onNameChange = { name = it.take(SettingsViewModel.MAX_NAME_LENGTH) },
                onContinue = { if (storeName.isNotEmpty()) step = OnboardingStep.MONEY },
                onRestore = onRestore,
            )
        OnboardingStep.MONEY ->
            MoneyQuestion(
                keepsInDollars = keepsInDollars,
                onChoose = { keepsInDollars = it },
                onContinue = { step = OnboardingStep.BACKUP },
                onBack = { step = OnboardingStep.NAME },
            )
        OnboardingStep.BACKUP ->
            BackupQuestion(
                onChoose = {
                    wantsBackup = it
                    step = OnboardingStep.PREPARING
                },
                onBack = { step = OnboardingStep.MONEY },
            )
        OnboardingStep.PREPARING -> {
            LaunchedEffect(Unit) { if (!progress.hasWallet && !progress.isWorking) prepare() }
            PreparingContent(
                storeName = storeName,
                keepsInDollars = keepsInDollars == true,
                progress = progress,
                onRetry = prepare,
                onReady = {
                    step = OnboardingStep.READY
                    if (wantsBackup) onBackup()
                },
            )
        }
        OnboardingStep.READY ->
            ReadyContent(
                storeName = storeName,
                keepsInDollars = keepsInDollars == true,
                progress = progress,
                onFinish = onFinish,
            )
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun NameQuestion(
    name: String,
    onNameChange: (String) -> Unit,
    onContinue: () -> Unit,
    onRestore: () -> Unit,
) {
    OnboardingPage(
        question = 1,
        title = stringResource(R.string.onboarding_name_title),
        message = stringResource(R.string.onboarding_name_message),
        art = { StorefrontArt(name.ifBlank { stringResource(R.string.your_store) }) },
        buttons = {
            PrimaryButton(
                label = stringResource(R.string.send_continue),
                onClick = onContinue,
                enabled = name.isNotBlank(),
            )
            if (!WindowInsets.isImeVisible || LocalConfiguration.current.screenHeightDp >= TALL_SCREEN_DP) {
                TextButton(onClick = onRestore, modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp)) {
                    Text(text = stringResource(R.string.onboarding_restore), fontSize = 15.sp, color = PosMuted)
                }
            }
        },
    ) {
        OutlinedTextField(
            value = name,
            onValueChange = onNameChange,
            label = { Text(stringResource(R.string.store_name)) },
            singleLine = true,
            keyboardOptions =
                KeyboardOptions(capitalization = KeyboardCapitalization.Words, imeAction = ImeAction.Next),
            keyboardActions = KeyboardActions(onNext = { onContinue() }),
            modifier = Modifier.fillMaxWidth(),
        )
    }
}

@Composable
private fun MoneyQuestion(
    keepsInDollars: Boolean?,
    onChoose: (Boolean) -> Unit,
    onContinue: () -> Unit,
    onBack: () -> Unit,
) {
    OnboardingPage(
        question = 2,
        onBack = onBack,
        title = stringResource(R.string.onboarding_money_title),
        message = stringResource(R.string.onboarding_money_message),
        buttons = {
            PrimaryButton(
                label =
                    stringResource(
                        when (keepsInDollars) {
                            null -> R.string.onboarding_money_choose
                            true -> R.string.onboarding_money_keep_dollar
                            false -> R.string.onboarding_money_keep_bitcoin
                        },
                    ),
                onClick = onContinue,
                enabled = keepsInDollars != null,
            )
        },
    ) {
        Column(modifier = Modifier.selectableGroup(), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            MoneyOption(
                title = stringResource(R.string.onboarding_dollar_title),
                message = stringResource(R.string.onboarding_dollar_message),
                isSelected = keepsInDollars == true,
                onSelect = { onChoose(true) },
                graph = { SteadyValueGraph() },
            )
            MoneyOption(
                title = stringResource(R.string.onboarding_bitcoin_title),
                message = stringResource(R.string.onboarding_bitcoin_message),
                isSelected = keepsInDollars == false,
                onSelect = { onChoose(false) },
                graph = { MovingValueGraph() },
            )
        }
        Text(
            text = stringResource(R.string.onboarding_facts_title),
            fontSize = 14.sp,
            fontWeight = FontWeight.SemiBold,
            color = PosInk,
        )
        listOf(
            R.string.onboarding_fact_companies,
            R.string.onboarding_fact_cost,
            R.string.dollar_intro_real,
        ).forEach { Fact(stringResource(it)) }
    }
}

@Composable
private fun MoneyOption(
    title: String,
    message: String,
    isSelected: Boolean,
    onSelect: () -> Unit,
    graph: @Composable () -> Unit,
) {
    val shape = RoundedCornerShape(16.dp)
    Surface(
        color = if (isSelected) BitcoinOrange.copy(alpha = 0.06f) else Color.White,
        contentColor = PosInk,
        shape = shape,
        border = BorderStroke(if (isSelected) 2.dp else 1.dp, if (isSelected) BitcoinOrange else PosLine),
        modifier =
            Modifier.fillMaxWidth().clip(shape)
                .selectable(selected = isSelected, role = Role.RadioButton, onClick = onSelect),
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            RadioButton(selected = isSelected, onClick = null)
            Column(modifier = Modifier.weight(1f)) {
                Text(text = title, fontSize = 17.sp, fontWeight = FontWeight.SemiBold)
                Text(text = message, fontSize = 14.sp, lineHeight = 19.sp, color = PosMuted)
            }
            graph()
        }
    }
}

@Composable
private fun Fact(text: String) {
    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
        Icon(
            imageVector = Icons.Default.Info,
            contentDescription = null,
            tint = PosMuted,
            modifier = Modifier.padding(top = 1.dp).size(18.dp),
        )
        Text(text = text, fontSize = 14.sp, lineHeight = 20.sp, color = PosMuted)
    }
}

@Composable
private fun BackupQuestion(
    onChoose: (Boolean) -> Unit,
    onBack: () -> Unit,
) {
    OnboardingPage(
        question = 3,
        onBack = onBack,
        title = stringResource(R.string.onboarding_backup_title),
        message = stringResource(R.string.onboarding_backup_message),
        art = { RecoveryArt() },
        buttons = {
            PrimaryButton(label = stringResource(R.string.backup_write_now), onClick = { onChoose(true) })
            SecondaryButton(
                label = stringResource(R.string.onboarding_backup_later),
                onClick = { onChoose(false) },
                modifier = Modifier.padding(top = 12.dp),
            )
        },
    ) {
        InfoBanner(text = stringResource(R.string.onboarding_backup_hint))
    }
}

@Composable
private fun PreparingContent(
    storeName: String,
    keepsInDollars: Boolean,
    progress: SetupProgress,
    onRetry: () -> Unit,
    onReady: () -> Unit,
) {
    val isSettled = progress.isReceiving && (!keepsInDollars || progress.isInDollars)

    LaunchedEffect(progress.hasWallet, progress.isReceivingLate, isSettled) {
        if (!progress.hasWallet) return@LaunchedEffect
        delay(
            when {
                isSettled -> SETTLED_MS
                progress.isReceivingLate -> LATE_MS
                else -> LONGEST_WAIT_MS
            },
        )
        onReady()
    }

    OnboardingPage(
        title = stringResource(R.string.onboarding_preparing_title, storeName),
        message = "",
        art = { StorefrontArt(storeName) },
        buttons = {
            if (progress.hasFailed) {
                PrimaryButton(label = stringResource(R.string.try_again), onClick = onRetry)
            }
        },
    ) {
        if (progress.hasFailed) {
            InfoBanner(text = stringResource(R.string.create_wallet_failed), isWarning = true)
            return@OnboardingPage
        }
        SetupRow(
            text = stringResource(R.string.onboarding_preparing_wallet),
            status = if (progress.hasWallet) SetupStatus.DONE else SetupStatus.WORKING,
        )
        SetupRow(
            text = stringResource(R.string.onboarding_preparing_receive),
            status = progress.connectionStatus(progress.isReceiving),
        )
        if (keepsInDollars) {
            SetupRow(
                text = stringResource(R.string.onboarding_preparing_dollar),
                status = progress.connectionStatus(progress.isInDollars),
            )
        }
    }
}

private fun SetupProgress.connectionStatus(isDone: Boolean): SetupStatus =
    when {
        isDone -> SetupStatus.DONE
        hasWallet && isReceivingLate -> SetupStatus.LATER
        else -> SetupStatus.WORKING
    }

private enum class SetupStatus { WORKING, DONE, LATER, MISSING }

@Composable
private fun SetupRow(
    text: String,
    status: SetupStatus,
) {
    Row(
        modifier = Modifier.fillMaxWidth().padding(vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        when (status) {
            SetupStatus.WORKING ->
                CircularProgressIndicator(
                    color = BitcoinOrange,
                    strokeWidth = 2.dp,
                    modifier = Modifier.padding(2.dp).size(20.dp),
                )
            SetupStatus.DONE -> StatusIcon(Icons.Default.CheckCircle, PosSuccess)
            SetupStatus.LATER -> StatusIcon(Icons.Default.Schedule, PosMuted)
            SetupStatus.MISSING -> StatusIcon(Icons.Default.Info, PosWarning)
        }
        Column {
            Text(text = text, fontSize = 16.sp, lineHeight = 22.sp, color = PosInk)
            if (status == SetupStatus.LATER) {
                Text(text = stringResource(R.string.onboarding_when_online), fontSize = 14.sp, color = PosMuted)
            }
        }
    }
}

@Composable
private fun StatusIcon(
    icon: ImageVector,
    tint: Color,
) = Icon(imageVector = icon, contentDescription = null, tint = tint, modifier = Modifier.size(24.dp))

@Composable
private fun ReadyContent(
    storeName: String,
    keepsInDollars: Boolean,
    progress: SetupProgress,
    onFinish: () -> Unit,
) {
    OnboardingPage(
        title = stringResource(R.string.onboarding_ready_title, storeName),
        message = "",
        art = { StorefrontArt(storeName) },
        buttons = {
            PrimaryButton(label = stringResource(R.string.onboarding_first_charge), onClick = onFinish)
        },
    ) {
        SetupRow(
            text = stringResource(R.string.onboarding_ready_receive),
            status = if (progress.isReceiving) SetupStatus.DONE else SetupStatus.LATER,
        )
        SetupRow(
            text =
                stringResource(
                    if (keepsInDollars) R.string.onboarding_ready_dollar else R.string.onboarding_ready_bitcoin,
                ),
            status = if (!keepsInDollars || progress.isInDollars) SetupStatus.DONE else SetupStatus.LATER,
        )
        SetupRow(
            text =
                stringResource(
                    if (progress.isBackupConfirmed) {
                        R.string.onboarding_ready_backup
                    } else {
                        R.string.onboarding_ready_no_backup
                    },
                ),
            status = if (progress.isBackupConfirmed) SetupStatus.DONE else SetupStatus.MISSING,
        )
    }
}
