package com.arthur.arcade.ui.screens

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.EaseInQuart
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.style.ExperimentalFoundationStyleApi
import androidx.compose.foundation.style.graphicsLayer
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import com.arthur.arcade.R
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.launch

@OptIn(ExperimentalFoundationStyleApi::class)
@Composable
fun SplashScreen(isDataReady: Boolean, onAnimationFinished: () -> Unit) {
	val scale = remember { Animatable(1f) }
	val alpha = remember { Animatable(1f) }

	val isDark = isSystemInDarkTheme()

	val splashIconRes = if (isDark) {
		R.drawable.ic_splash_night
	} else {
		R.drawable.ic_splash
	}

	val backgroundColor = if (isDark) {
		Color.Black
	} else {
		Color.White
	}

	LaunchedEffect(isDataReady) {
		if(isDataReady){
			coroutineScope{
				launch{
					scale.animateTo(
						targetValue = 60f,
						animationSpec = tween(durationMillis = 600, easing = EaseInQuart)
					)
				}
				launch{
					alpha.animateTo(
						targetValue = 0f,
						animationSpec = tween(durationMillis = 400, delayMillis = 200)
					)
				}
			}
			onAnimationFinished()
		}
	}

	Box(
		modifier = Modifier
			.fillMaxSize()
			.background(backgroundColor.copy(alpha = alpha.value)),
		contentAlignment = Alignment.Center
	) {
		Image(
			painter = painterResource(id = splashIconRes),
			contentDescription = "Arcade Splash",
			modifier = Modifier
				.size(288.dp)
				.graphicsLayer {
					scaleX = scale.value
					scaleY = scale.value
					transformOrigin = TransformOrigin(0.48f, 0.42f)
				}
		)
	}
}