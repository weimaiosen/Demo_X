package com.example.demo_3.features.splash.presentation

import androidx.compose.animation.core.*
import androidx.compose.foundation.layout.*
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.demo_3.features.bmi.presentation.components.BmiGauge
import kotlinx.coroutines.delay

@Composable
fun SplashScreen(
    onNextScreen: () -> Unit
) {
    var startAnimation by remember { mutableStateOf(false) }
    
    // Pointer Angle logic
    // 0-1000ms: rotate to yellow area (approx 270 degrees)
    // 1000-2000ms: return to green area (approx 225 degrees)
    val pointerAngle = remember { Animatable(180f) }
    
    val alphaAnim by animateFloatAsState(
        targetValue = if (startAnimation) 1f else 0f,
        animationSpec = tween(1000),
        label = "Alpha"
    )
    
    val yOffsetAnim by animateDpAsState(
        targetValue = if (startAnimation) 0.dp else 50.dp,
        animationSpec = tween(1000),
        label = "YOffset"
    )

    LaunchedEffect(Unit) {
        startAnimation = true
        
        // 0-1000ms: Fast rotate to yellow zone with CubicBezier(0.25, 0, 0.1, 0.1)
        pointerAngle.animateTo(
            targetValue = 300f, 
            animationSpec = tween(
                durationMillis = 1000,
                easing = CubicBezierEasing(0.25f, 0f, 0.1f, 0.1f)
            )
        )
        
        // 1000-2000ms: Slow return to green zone
        pointerAngle.animateTo(
            targetValue = 225f,
            animationSpec = tween(
                durationMillis = 1000,
                easing = LinearOutSlowInEasing
            )
        )
        
        delay(1000) // Total 3000ms
        onNextScreen()
    }

    Box(
        modifier = Modifier.fillMaxSize(),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier
                .graphicsLayer {
                    alpha = alphaAnim
                    translationY = yOffsetAnim.toPx()
                }
        ) {
            Box(modifier = Modifier.size(300.dp, 150.dp)) {
                BmiGauge(
                    bmi = 0f, // Not used when forcedAngle is provided
                    forcedAngle = pointerAngle.value,
                    modifier = Modifier.fillMaxSize()
                )
            }

            Spacer(modifier = Modifier.height(24.dp))

            Text(
                text = "BMI Calculator",
                style = MaterialTheme.typography.headlineLarge.copy(
                    fontWeight = FontWeight.Bold,
                    fontSize = 32.sp
                ),
                color = MaterialTheme.colorScheme.primary
            )
        }
    }
}
