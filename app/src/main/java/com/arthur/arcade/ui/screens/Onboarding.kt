package com.arthur.arcade.ui.screens

import android.Manifest
import android.content.Context
import android.content.Intent
import android.net.VpnService
import android.provider.Settings
import android.widget.Toast
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearOutSlowInEasing
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.Orientation
import androidx.compose.foundation.gestures.draggable
import androidx.compose.foundation.gestures.rememberDraggableState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.requiredSize
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.PagerState
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.style.ExperimentalFoundationStyleApi
import androidx.compose.foundation.style.graphicsLayer
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.Done
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.rounded.Adb
import androidx.compose.material.icons.rounded.Bedtime
import androidx.compose.material.icons.rounded.DoNotDisturbOn
import androidx.compose.material.icons.rounded.Gamepad
import androidx.compose.material.icons.rounded.NotInterested
import androidx.compose.material.icons.rounded.Notifications
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material.icons.rounded.NotificationsOff
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material.icons.rounded.SportsEsports
import androidx.compose.material.icons.rounded.Terminal
import androidx.compose.material.icons.rounded.VpnKey
import androidx.compose.material.icons.rounded.WifiOff
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import coil3.compose.AsyncImage
import com.arthur.arcade.MainActivity
import com.arthur.arcade.R
import com.arthur.arcade.firewall.PermissionManager
import com.arthur.arcade.ui.components.REQUEST_CODE
import com.arthur.arcade.ui.components.RoundedStarShape
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import rikka.shizuku.Shizuku
import androidx.compose.runtime.collectAsState
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.arthur.arcade.firewall.ShizukuManager

@Composable
fun Onboarding(context: Context, modifier: Modifier = Modifier, onContinue: () -> Unit) {
	val shizuku = remember { Shizuku.pingBinder() }
	val pagerState = rememberPagerState(pageCount = {
		if (shizuku) 3 else 4
	})
	val coroutineScope = rememberCoroutineScope()

	var hasSwipedDemo by remember { mutableStateOf(false) }

	val dndGranted by PermissionManager.dndEnabled.collectAsStateWithLifecycle()
	val vpnGranted by PermissionManager.vpnGranted.collectAsStateWithLifecycle()
	val notificationsGranted by PermissionManager.notificationsEnabled.collectAsStateWithLifecycle()
	val shizukuRunning = ShizukuManager.isShizukuRunning

	val continueEnabled = when (pagerState.currentPage) {
		0 -> hasSwipedDemo
		1 -> dndGranted
		2 -> if (shizuku) shizukuRunning else vpnGranted
		3 -> notificationsGranted
		else -> true
	}
	fun next() {
		val nextPage = (pagerState.currentPage + 1)
		if (nextPage < pagerState.pageCount) {
			coroutineScope.launch {
				pagerState.animateScrollToPage(nextPage)
			}
		} else {
			onContinue()
		}
	}

	Column(Modifier.fillMaxSize()){
		HorizontalPager(
			state = pagerState,
			userScrollEnabled = continueEnabled,
			modifier = Modifier
				.fillMaxWidth()
				.weight(1f)
		) { pageIndex ->

			when (pageIndex) {
				0 -> {
					Box {
						Column(
							modifier = modifier
								.fillMaxSize()
								.padding(16.dp),
							horizontalAlignment = Alignment.CenterHorizontally
						) {
							Text(
								text = "Welcome",
								style = MaterialTheme.typography.displayMedium,
								fontWeight = FontWeight.Black
							)

							Spacer(modifier = Modifier.height(12.dp))

							Text(
								"Arcade lets you choose what happens when you launch a game, like turning on DND, " +
										"and blocking a game's internet access. To configure this for each game, access its " +
										"settings by sliding the game card to the right. Try it here:",
								textAlign = TextAlign.Center
							)

							Spacer(modifier = Modifier.height(24.dp))


							val posThreshold = 0.5f
							val velThreshold = 1500f

							val rotation = remember { Animatable(0f) }
							var rowWidthPx by remember { mutableFloatStateOf(1f) }
							val offsetAnim = remember { Animatable(0f) }
							val scope = rememberCoroutineScope()

							val fraction = (offsetAnim.value / rowWidthPx).coerceIn(0f, 1f)
							val density = LocalDensity.current.density
							val cornerDp = (rowWidthPx / 2f / density).coerceAtMost(75f)

							LaunchedEffect(offsetAnim.value > 0f) {
								if (offsetAnim.value > 0f) {
									rotation.snapTo(0f)
									rotation.animateTo(
										360f,
										animationSpec = tween(
											durationMillis = 400,
											easing = FastOutSlowInEasing
										)
									)
								}
							}

							Box(
								modifier = Modifier
									.fillMaxWidth()
									.onSizeChanged { rowWidthPx = it.width.toFloat() }
									.draggable(
										orientation = Orientation.Horizontal,
										state = rememberDraggableState { delta ->
											scope.launch {
												offsetAnim.snapTo(
													(offsetAnim.value + delta).coerceAtLeast(
														0f
													)
												)
											}
										},
										onDragStopped = { velocity ->
											scope.launch {
												val shouldOpen =
													fraction >= posThreshold || velocity >= velThreshold

												if (shouldOpen) {
													val remaining =
														rowWidthPx - offsetAnim.value
													val durationToEnd =
														(remaining / (velocity.coerceAtLeast(
															800f
														) * 0.8f) * 1000).toInt()
															.coerceIn(80, 220)

													offsetAnim.animateTo(
														rowWidthPx,
														tween(
															durationToEnd,
															easing = LinearOutSlowInEasing
														)
													)

													hasSwipedDemo = true

													offsetAnim.animateTo(
														0f,
														tween(220, easing = FastOutSlowInEasing)
													)
												} else {
													offsetAnim.animateTo(0f, tween(180))
												}
											}
										}
									)
							) {
								Box(
									Modifier
										.matchParentSize()
										.padding(vertical = 2.dp),
									contentAlignment = Alignment.CenterStart
								) {
									Box(
										Modifier
											.fillMaxHeight()
											.fillMaxWidth(fraction.coerceAtLeast(0f))
											.clip(RoundedCornerShape(cornerDp.coerceAtLeast(4f).dp))
											.background(MaterialTheme.colorScheme.tertiaryContainer)
									)
									Icon(
										imageVector = Icons.Default.Settings,
										contentDescription = "Settings",
										modifier = Modifier
											.offset {
												IntOffset(
													((offsetAnim.value / 2f).coerceAtLeast(35f * density) - 12f * density).toInt(),
													0
												)
											}
											.rotate(rotation.value)
											.requiredSize(24.dp),
										tint = MaterialTheme.colorScheme.onTertiaryContainer
									)
								}

								Card(
									modifier = Modifier
										.fillMaxWidth()
										.offset { IntOffset(offsetAnim.value.toInt(), 0) }
										.clickable {
											Toast.makeText(
												context,
												"Tapping the card opens the game. Slide right to open settings.",
												Toast.LENGTH_SHORT
											).show()
										},
									shape = RoundedCornerShape(4.dp),
									colors = CardDefaults.cardColors(
										containerColor = MaterialTheme.colorScheme.secondaryContainer,
										contentColor = MaterialTheme.colorScheme.onSecondaryContainer
									)
								) {
									Row(
										modifier = Modifier
											.fillMaxWidth()
											.padding(16.dp),
										verticalAlignment = Alignment.CenterVertically
									) {
										AsyncImage(
											model = R.mipmap.ic_launcher_round,
											contentDescription = null,
											modifier = Modifier
												.size(56.dp)
												.clip(RoundedCornerShape(16.dp))
										)
										Spacer(modifier = Modifier.width(16.dp))
										Text(
											text = "Game",
											style = MaterialTheme.typography.titleMedium,
											modifier = Modifier.weight(1f)
										)
									}
								}
							}
						}
					}
				}
				1 -> {
					Column(
						modifier = modifier
							.fillMaxSize()
							.padding(16.dp),
						horizontalAlignment = Alignment.CenterHorizontally
					) {
						Text(
							text = "Do Not Disturb",
							style = MaterialTheme.typography.displayMedium,
							fontWeight = FontWeight.Black
						)

						Spacer(modifier = Modifier.height(12.dp))

						Text(
							"For Arcade to automatically enable Do Not Disturb, " +
									"you need to grant permission to access notification " +
									"settings.",
							textAlign = TextAlign.Center
						)

						Spacer(modifier = Modifier.height(64.dp))

						PermissionIconCollage(listOf(
							Icons.Rounded.DoNotDisturbOn,
							Icons.Rounded.NotificationsOff,
							Icons.Rounded.SportsEsports,
							Icons.Rounded.Bedtime,
							Icons.Rounded.PlayArrow
						))

						Spacer(modifier = Modifier.weight(1f))

						PermissionButtonGroup(
							granted = PermissionManager.dndEnabled.collectAsState().value,
							onGrantClick = {
								val intent = Intent(Settings.ACTION_NOTIFICATION_POLICY_ACCESS_SETTINGS)
								if (context is MainActivity) {
									context.dndPermissionLauncher.launch(intent)
								}
								next()
							},
							onDismissClick = {
								next()
							},
							"Grant DND access"
						)
					}
				}
				2 -> {
					if (shizuku) {
						Column(
							modifier = modifier
								.fillMaxSize()
								.padding(16.dp),
							horizontalAlignment = Alignment.CenterHorizontally
						) {

							Text(
								text = "Shizuku",
								style = MaterialTheme.typography.displayMedium,
								fontWeight = FontWeight.Black
							)

							Spacer(modifier = Modifier.height(12.dp))

							Text(
								"Arcade supports a Shizuku powered firewall for the best performance.",
								textAlign = TextAlign.Center
							)

							Spacer(modifier = Modifier.height(64.dp))

							PermissionIconCollage(listOf(
								Icons.Rounded.Adb,
								Icons.Rounded.WifiOff,
								Icons.Rounded.Terminal,
								Icons.Rounded.Gamepad,
								Icons.Rounded.Shield
							))

							Spacer(modifier = Modifier.weight(1f))

							PermissionButtonGroup(
								granted = ShizukuManager.isShizukuRunning,
								onGrantClick = {
									if (context is MainActivity) {
										Shizuku.requestPermission(REQUEST_CODE)
									}
								},
								onDismissClick = {
									next()
								},
								"Enable Shizuku"
							)
						}
					} else {
						Column(
							modifier = modifier
								.fillMaxSize()
								.padding(16.dp),
							horizontalAlignment = Alignment.CenterHorizontally
						) {

							Text(
								text = "VPN",
								style = MaterialTheme.typography.displayMedium,
								fontWeight = FontWeight.Black
							)

							Spacer(modifier = Modifier.height(12.dp))

							Text(
								"For Arcade to block internet access per game, you need to " +
									"grant it VPN permission. However, if you want to have " +
									"minimal overhead it is recommended that you use Shizuku " +
									"instead. You can always come back and set it up later in " +
									"Settings.",
								textAlign = TextAlign.Center
							)

							Spacer(modifier = Modifier.height(64.dp))

							PermissionIconCollage(listOf(
								Icons.Rounded.VpnKey,
								Icons.Rounded.WifiOff,
								Icons.Rounded.NotInterested,
								Icons.Rounded.Gamepad,
								Icons.Rounded.Shield
							))

							Spacer(modifier = Modifier.weight(1f))

							PermissionButtonGroup(
								granted = PermissionManager.vpnGranted.collectAsState().value,
								onGrantClick = {
									if (context is MainActivity) {
										val intent = VpnService.prepare(context)
										if (intent != null) {
											context.vpnPermissionLauncher.launch(intent)
										}
									}
									next()
								},
								onDismissClick = {
									next()
								},
								"Enable VPN"
							)
						}
					}
				}
				3 -> {
					Column(
						modifier = modifier
							.fillMaxSize()
							.padding(16.dp),
						horizontalAlignment = Alignment.CenterHorizontally
					) {
						Text(
							text = "Notifications",
							style = MaterialTheme.typography.displayMedium,
							fontWeight = FontWeight.Black
						)

						Spacer(modifier = Modifier.height(12.dp))

						Text(
							"Arcade uses notifications to allow you to manually turn off the " +
									"Arcade VPN.",
							textAlign = TextAlign.Center
						)

						Spacer(modifier = Modifier.height(64.dp))

						PermissionIconCollage(listOf(
							Icons.Rounded.Notifications,
							Icons.Rounded.VpnKey,
							Icons.Rounded.PlayArrow,
							Icons.Rounded.NotificationsActive,
							Icons.Rounded.Pause
						))

						Spacer(modifier = Modifier.weight(1f))

						PermissionButtonGroup(
							granted = PermissionManager.notificationsEnabled.collectAsState().value,
							onGrantClick = {
								if (context is MainActivity) {
									context.notificationPermissionLauncher
										.launch(Manifest.permission.POST_NOTIFICATIONS)
								}
								next()
							},
							onDismissClick = {
								next()
							},
							"Enable Notifications"
						)
					}
				}
			}
		}
		Row(
			horizontalArrangement = Arrangement.SpaceBetween,
			verticalAlignment = Alignment.CenterVertically,
			modifier = Modifier
				.fillMaxWidth()
				.padding(start = 32.dp)
		){
			OnboardingPagerIndicator(pagerState)
			FloatingActionButton(
				onClick = {
					if (continueEnabled) {
						next()
					}
				},
				containerColor = if (continueEnabled) {
					MaterialTheme.colorScheme.primaryContainer
				} else {
					MaterialTheme.colorScheme.surfaceContainerHigh
				},
				contentColor = if (continueEnabled) {
					MaterialTheme.colorScheme.onPrimaryContainer
				} else {
					MaterialTheme.colorScheme.onSurface.copy(alpha = 0.38f)
				},
				modifier = Modifier
					.navigationBarsPadding()
					.padding(32.dp)
			) {
				Icon(
					imageVector = Icons.AutoMirrored.Filled.ArrowForward,
					contentDescription = "Next",
				)
			}
		}

	}
}

@Composable
fun OnboardingPagerIndicator(
	pagerState: PagerState,
) {
	Row(
		horizontalArrangement = Arrangement.spacedBy(8.dp),
		verticalAlignment = Alignment.CenterVertically
	) {
		repeat(pagerState.pageCount) { iteration ->
			val isSelected = pagerState.currentPage == iteration

			val width by animateDpAsState(
				targetValue = if (isSelected) 24.dp else 8.dp,
				label = "IndicatorWidth"
			)
			val color by animateColorAsState(
				targetValue = if (isSelected) Color.White else Color.White.copy(alpha = 0.5f),
				label = "IndicatorColor"
			)

			Box(
				modifier = Modifier
					.height(8.dp)
					.width(width)
					.clip(CircleShape)
					.background(color)
			)
		}
	}
}

@Composable
fun PermissionButtonGroup(
	granted: Boolean,
	onGrantClick: () -> Unit,
	onDismissClick: () -> Unit,
	grantText: String
) {
	Column(
		horizontalAlignment = Alignment.CenterHorizontally
	){
		if (!granted) {
			TextButton(
				onClick = onDismissClick,
			) {
				Text("Skip for now", style = MaterialTheme.typography.titleMedium)
			}

			Button(
				onClick = onGrantClick,
			) {
				Text(grantText, style = MaterialTheme.typography.titleMedium)
			}
		} else {
			Button(
				enabled = false,
				onClick = {}
			) {
				Row {
					Icon(
						imageVector = Icons.Default.Done,
						contentDescription = "Done"
					)
					Text("Permission Granted", style = MaterialTheme.typography.titleMedium)
				}
			}
		}
	}
}

// Thanks to PixelPlayerOSS for this code
data class IconConfig(
	val size: Dp,
	val color: Color,
	val align: Alignment,
	val rot: Float,
	val shape: Shape,
	val offsetX: Dp,
	val offsetY: Dp
)

@OptIn(ExperimentalFoundationStyleApi::class)
@Composable
fun PermissionIconCollage(
	icons: List<ImageVector>,
	modifier: Modifier = Modifier,
	height: Dp = 200.dp,
	padding: Dp = 0.dp,
) {
	val iconsToShow = remember(icons) {
		(icons.take(5) + List(5 - icons.size.coerceAtMost(5)) { null })
	}

	BoxWithConstraints(
		modifier = modifier
			.fillMaxWidth()
			.height(height)
			.padding(padding)
	) {
		val boxMaxHeight = maxHeight
		val iconNrColor = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.8f)
		val iconNrSdColor = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f)
		val iconHighlightColor = MaterialTheme.colorScheme.primary
		val iconTrdColor = MaterialTheme.colorScheme.tertiary
		val iconSndColor = MaterialTheme.colorScheme.secondary

		val iconConfigs by produceState(initialValue = emptyList(), iconsToShow, boxMaxHeight) {
			value = withContext(Dispatchers.Default) {
				val min = minOf(200.dp, height)
				listOf(
					IconConfig(size = min * 0.8f, color = iconSndColor, align = Alignment.Center, rot = -15f, shape = RoundedCornerShape(20.dp), offsetX = 0.dp, offsetY = 0.dp),
					IconConfig(size = min * 0.4f, color = iconNrColor, align = Alignment.TopStart, rot = 15f, shape = CircleShape, offsetX = (300.dp * 0.05f), offsetY = (boxMaxHeight * 0.05f)),
					IconConfig(size = min * 0.4f, color = iconHighlightColor, align = Alignment.BottomEnd, rot = 5f, shape = CircleShape, offsetX = -(300.dp * 0.05f), offsetY = -(boxMaxHeight * 0.05f)),
					IconConfig(size = min * 0.5f, color = iconNrSdColor, align = Alignment.TopEnd, rot = -20f, shape = RoundedCornerShape(20.dp), offsetX = -(300.dp * 0.1f), offsetY = (boxMaxHeight * 0.1f)),
					IconConfig(size = min * 0.35f, color = iconTrdColor, align = Alignment.BottomStart, rot = 10f, shape = RoundedStarShape(
						sides = 8,
						curve = 0.1
					), offsetX = (300.dp * 0.1f), offsetY = -(boxMaxHeight * 0.1f))
				)
			}
		}

		if (iconConfigs.isNotEmpty()) {
			iconsToShow.forEachIndexed { index, iconVector ->
				if (iconVector != null) {
					val config = iconConfigs[index]
					Icon(
						imageVector = iconVector,
						contentDescription = null,
						tint = config.color,
						modifier = Modifier
							.size(config.size)
							.align(config.align)
							.offset(config.offsetX, config.offsetY)
							.graphicsLayer { rotationZ = config.rot }
							.background(
								color = MaterialTheme.colorScheme.surfaceContainerHigh,
								shape = config.shape
							)
							.clip(config.shape)
							.padding(16.dp)
					)
				}
			}
		}
	}
}