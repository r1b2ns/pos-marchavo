package com.possatstack.app.ui.wallet.seedphrase

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.possatstack.app.R
import com.possatstack.app.ui.components.InfoBanner
import com.possatstack.app.ui.components.MessageState
import com.possatstack.app.ui.components.PrimaryButton
import com.possatstack.app.ui.components.SecondaryButton
import com.possatstack.app.ui.theme.PosInk
import com.possatstack.app.ui.theme.PosMuted

@Composable
fun BackupQuizContent(
    quiz: BackupQuiz,
    onSolved: () -> Unit,
    onShowWords: () -> Unit,
) {
    var index by remember(quiz) { mutableIntStateOf(0) }
    var hasMistake by remember(quiz) { mutableStateOf(false) }
    val question = quiz.questions[index]

    BackHandler(onBack = onShowWords)

    Column(modifier = Modifier.fillMaxSize().padding(horizontal = 24.dp, vertical = 12.dp)) {
        Column(
            modifier = Modifier.weight(1f).verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Text(
                text = stringResource(R.string.step_of, index + 1, quiz.questions.size),
                fontSize = 13.sp,
                color = PosMuted,
            )
            Text(
                text = stringResource(R.string.backup_quiz_question, question.position),
                fontSize = 22.sp,
                lineHeight = 28.sp,
                fontWeight = FontWeight.Bold,
                color = PosInk,
            )
            question.options.forEach { option ->
                SecondaryButton(
                    label = option,
                    onClick = {
                        hasMistake = option != question.answer
                        when {
                            hasMistake -> Unit
                            index == quiz.questions.lastIndex -> onSolved()
                            else -> index++
                        }
                    },
                )
            }
            if (hasMistake) InfoBanner(text = stringResource(R.string.backup_quiz_mistake), isWarning = true)
        }
        TextButton(onClick = onShowWords, modifier = Modifier.fillMaxWidth()) {
            Text(text = stringResource(R.string.backup_quiz_show_words), fontSize = 15.sp, color = PosMuted)
        }
    }
}

@Composable
internal fun BackupDoneContent(onContinue: () -> Unit) {
    BackHandler(onBack = onContinue)
    Column(modifier = Modifier.fillMaxSize().padding(24.dp)) {
        MessageState(
            icon = Icons.Default.CheckCircle,
            title = stringResource(R.string.backup_protected_title),
            message = stringResource(R.string.backup_protected_message),
            modifier = Modifier.weight(1f),
        )
        PrimaryButton(label = stringResource(R.string.send_continue), onClick = onContinue)
    }
}
