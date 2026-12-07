package com.arthur.arcade.ui.components

import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.animateIntAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import kotlinx.coroutines.delay
import kotlin.time.Duration.Companion.milliseconds

class ExpressiveButtonState (
	val animatedWeight: Float,
	val cornerPercent: Int,
	val interactionSource: MutableInteractionSource,
	private val pulse: () -> Unit
){
	fun expressiveOnClick(onClick: () -> Unit): () -> Unit = {
		pulse()
		onClick()
	}
}

@Composable
fun rememberExpressiveButtonState(
	baseWeight: Float = 1f,
	pressedWeightRatio: Float = 1.25f,
	restCornerPercent: Int = 50,
	pressedCornerPercent: Int = 20,
): ExpressiveButtonState {
	val interactionSource = remember { MutableInteractionSource() }
	val isPressed by interactionSource.collectIsPressedAsState()

	var pulseTrigger by remember { mutableIntStateOf(0) }
	var isPressedAnim by remember { mutableStateOf(false) }

	LaunchedEffect(isPressed, pulseTrigger) {
		if (isPressed || pulseTrigger > 0) {
			isPressedAnim = true
			if (!isPressed) {
				delay(150.milliseconds)
				isPressedAnim = false
			}
		} else {
			isPressedAnim = false
		}
	}

	val cornerPercent by animateIntAsState(
		targetValue = if (isPressedAnim) pressedCornerPercent else restCornerPercent,
		animationSpec = spring(
			dampingRatio = Spring.DampingRatioLowBouncy,
			stiffness = Spring.StiffnessMedium
		),
		label = "cornerPercent"
	)

	val animatedWeight by animateFloatAsState(
		targetValue = if (isPressedAnim) baseWeight * pressedWeightRatio else baseWeight,
		animationSpec = spring(
			dampingRatio = Spring.DampingRatioLowBouncy,
			stiffness = Spring.StiffnessMediumLow
		),
		label = "animatedWeight"
	)

	return remember(animatedWeight, cornerPercent, interactionSource) {
		ExpressiveButtonState(
			animatedWeight = animatedWeight,
			cornerPercent = cornerPercent,
			interactionSource = interactionSource,
			pulse = { pulseTrigger++ }
		)
	}
}