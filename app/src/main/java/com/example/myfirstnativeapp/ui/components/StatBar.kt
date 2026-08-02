package com.example.myfirstnativeapp.ui.components

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.myfirstnativeapp.model.Stat
import com.example.myfirstnativeapp.model.StatKind
import com.example.myfirstnativeapp.ui.theme.MyFirstNativeAppTheme

/**
 * One labelled stat bar: "Attack   84  ▓▓▓▓▓░░░░░", filling on first appearance.
 */
@Composable
fun StatBar(
    stat: Stat,
    color: Color,
    modifier: Modifier = Modifier,
) {
    // Flutter's TweenAnimationBuilder animates from `begin` to `end` on first
    // build, for free. animateFloatAsState does NOT — it snaps to whatever the
    // target is the first time, then animates only on later changes.
    //
    // So to get an entry animation you have to give it a change to react to:
    // start at 0, then flip to the real value once, right after the first
    // composition. LaunchedEffect(Unit) is that "once" — ≈ initState.
    var started by remember { mutableStateOf(false) }
    LaunchedEffect(Unit) { started = true }

    val fraction by animateFloatAsState(
        targetValue = if (started) stat.fraction else 0f,
        animationSpec = tween(durationMillis = 600),
        // Required for the animation inspector in Android Studio to name it.
        label = "stat-${stat.kind.name}",
    )

    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = modifier.fillMaxWidth(),
    ) {
        Text(
            text = stat.kind.label,
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.width(LABEL_WIDTH),
        )
        Text(
            text = stat.value.toString(),
            style = MaterialTheme.typography.labelLarge,
            textAlign = TextAlign.End,
            modifier = Modifier.width(VALUE_WIDTH),
        )

        // The track. clip() before background() so the colour is clipped to the
        // rounded shape — the other order paints a rectangle and then clips
        // nothing, because background has already drawn.
        Box(
            modifier = Modifier
                .padding(start = 12.dp)
                .weight(1f) // ≈ Expanded in a Flutter Row — but a modifier, not a widget
                .height(BAR_HEIGHT)
                .clip(CircleShape)
                .background(color.copy(alpha = TRACK_ALPHA)),
        ) {
            // The fill. fillMaxWidth takes a fraction — no manual width maths.
            Box(
                modifier = Modifier
                    .fillMaxWidth(fraction)
                    .fillMaxHeight()
                    .clip(CircleShape)
                    .background(color),
            )
        }
    }
}

private val LABEL_WIDTH = 64.dp
private val VALUE_WIDTH = 36.dp
private val BAR_HEIGHT = 8.dp
private const val TRACK_ALPHA = 0.20f

@Preview(showBackground = true, widthDp = 320)
@Composable
private fun StatBarPreview() {
    MyFirstNativeAppTheme {
        StatBar(stat = Stat(StatKind.ATTACK, 84), color = Color(0xFFEE8130))
    }
}
