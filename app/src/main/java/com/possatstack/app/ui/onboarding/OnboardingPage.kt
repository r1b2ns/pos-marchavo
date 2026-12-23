package com.possatstack.app.ui.onboarding

import android.animation.ValueAnimator
import android.app.ActivityManager
import android.content.Context
import android.content.res.Configuration
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.possatstack.app.R
import com.possatstack.app.ui.theme.BitcoinOrange
import com.possatstack.app.ui.theme.PosInk
import com.possatstack.app.ui.theme.PosLine
import com.possatstack.app.ui.theme.PosMuted
import com.possatstack.app.ui.theme.PosNeutralContainer
import kotlinx.coroutines.launch

internal const val QUESTION_COUNT = 3
private const val ARRIVAL_MS = 450
private const val TWO_COLUMN_WIDTH_DP = 600
private val ART_MIN_HEIGHT = 460.dp
private val ART_MIN_HEIGHT_WITH_LIST = 540.dp
private val CUE_MIN_HEIGHT = 160.dp
private val PAGE_MAX_WIDTH = 560.dp

@Composable
internal fun OnboardingPage(
    title: String,
    message: String,
    buttons: @Composable ColumnScope.() -> Unit,
    art: (@Composable () -> Unit)? = null,
    question: Int? = null,
    onBack: (() -> Unit)? = null,
    content: @Composable ColumnScope.() -> Unit,
) {
    val configuration = LocalConfiguration.current
    val hasTwoColumns =
        configuration.orientation == Configuration.ORIENTATION_LANDSCAPE &&
            configuration.screenWidthDp >= TWO_COLUMN_WIDTH_DP

    Column(modifier = Modifier.fillMaxSize().background(Color.White).imePadding()) {
        if (question != null) QuestionHeader(question, onBack)
        BoxWithConstraints(modifier = Modifier.weight(1f).fillMaxWidth(), contentAlignment = Alignment.TopCenter) {
            val artMinHeight = if (question != null) ART_MIN_HEIGHT else ART_MIN_HEIGHT_WITH_LIST
            val visibleArt = art.takeIf { hasTwoColumns || maxHeight >= artMinHeight * configuration.fontScale }
            if (hasTwoColumns) {
                Row(modifier = Modifier.fillMaxSize().padding(horizontal = 32.dp, vertical = 12.dp)) {
                    ScrollArea(modifier = Modifier.weight(1f).fillMaxHeight()) { Heading(title, message, visibleArt) }
                    Column(modifier = Modifier.weight(1f).fillMaxHeight().padding(start = 32.dp)) {
                        ScrollArea(modifier = Modifier.weight(1f), content = content)
                        Column(modifier = Modifier.padding(top = 12.dp), content = buttons)
                    }
                }
            } else {
                Column(
                    modifier =
                        Modifier.widthIn(max = PAGE_MAX_WIDTH).fillMaxSize().padding(horizontal = 24.dp)
                            .padding(bottom = 12.dp),
                ) {
                    ScrollArea(modifier = Modifier.weight(1f)) {
                        Heading(title, message, visibleArt)
                        content()
                    }
                    Column(modifier = Modifier.padding(top = 12.dp), content = buttons)
                }
            }
        }
    }
}

@Composable
private fun QuestionHeader(
    question: Int,
    onBack: (() -> Unit)?,
) {
    Row(
        modifier = Modifier.fillMaxWidth().height(56.dp).padding(end = 24.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        if (onBack != null) {
            IconButton(onClick = onBack) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                    contentDescription = stringResource(R.string.back),
                    tint = PosInk,
                )
            }
        } else {
            Box(Modifier.size(width = 16.dp, height = 1.dp))
        }
        repeat(QUESTION_COUNT) { index ->
            Box(
                Modifier.weight(1f).height(4.dp).clip(RoundedCornerShape(2.dp))
                    .background(if (index < question) BitcoinOrange else PosLine),
            )
        }
        Text(
            text = stringResource(R.string.step_of, question, QUESTION_COUNT),
            fontSize = 13.sp,
            color = PosMuted,
            maxLines = 1,
        )
    }
}

@Composable
private fun Heading(
    title: String,
    message: String,
    art: (@Composable () -> Unit)?,
) {
    if (art != null) {
        Box(
            modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp).arriving(),
            contentAlignment = Alignment.Center,
        ) { art() }
    }
    Text(text = title, fontSize = 24.sp, lineHeight = 30.sp, fontWeight = FontWeight.Bold, color = PosInk)
    if (message.isNotEmpty()) Text(text = message, fontSize = 15.sp, lineHeight = 22.sp, color = PosMuted)
}

@Composable
private fun ScrollArea(
    modifier: Modifier = Modifier,
    content: @Composable ColumnScope.() -> Unit,
) {
    val scroll = rememberScrollState()
    val scope = rememberCoroutineScope()
    BoxWithConstraints(modifier = modifier) {
        val hasRoomForCue = maxHeight >= CUE_MIN_HEIGHT
        Column(
            modifier = Modifier.fillMaxSize().verticalScroll(scroll),
            verticalArrangement = Arrangement.spacedBy(12.dp),
            content = content,
        )
        if (scroll.canScrollForward && hasRoomForCue) {
            Box(
                modifier =
                    Modifier
                        .align(Alignment.BottomCenter)
                        .fillMaxWidth()
                        .background(Brush.verticalGradient(0f to Color.White.copy(alpha = 0f), 0.4f to Color.White))
                        .padding(top = 24.dp),
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    text = stringResource(R.string.read_more),
                    fontSize = 14.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = PosInk,
                    modifier =
                        Modifier
                            .clip(RoundedCornerShape(24.dp))
                            .background(PosNeutralContainer)
                            .clickable { scope.launch { scroll.animateScrollTo(scroll.maxValue) } }
                            .padding(horizontal = 20.dp, vertical = 13.dp),
                )
            }
        }
    }
}

@Composable
internal fun Modifier.arriving(): Modifier {
    val context = LocalContext.current
    val progress = remember { Animatable(if (canAnimate(context)) 0f else 1f) }
    LaunchedEffect(progress) { progress.animateTo(1f, tween(ARRIVAL_MS)) }
    return graphicsLayer {
        alpha = progress.value
        translationY = (1f - progress.value) * 24.dp.toPx()
    }
}

private fun canAnimate(context: Context): Boolean {
    val isLowRam = context.getSystemService(ActivityManager::class.java)?.isLowRamDevice ?: false
    return ValueAnimator.areAnimatorsEnabled() && !isLowRam
}
