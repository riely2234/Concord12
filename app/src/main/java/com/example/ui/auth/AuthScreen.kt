package com.example.ui.auth

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.credentials.CredentialManager
import coil.compose.AsyncImage
import com.example.R
import com.example.data.attemptAutoSignIn
import com.example.data.onGoogleSignInClicked
import com.example.ui.theme.DiscordIndigoDeep
import com.example.ui.theme.DiscordIndigoMid
import com.example.ui.theme.DiscordIndigoTop
import com.example.ui.theme.StatusDnd

@Composable
fun AuthScreen(onAuthSuccess: () -> Unit) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val credentialManager = remember(context) { CredentialManager.create(context) }
    var isLoading by remember { mutableStateOf(false) }
    var errorMessage by remember { mutableStateOf<String?>(null) }

    LaunchedEffect(Unit) {
        attemptAutoSignIn(
            context = context,
            credentialManager = credentialManager,
            onAuthSuccess = onAuthSuccess,
            onUnauthenticated = { /* Ready for interactive sign-in */ },
            scope = scope,
        )
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colorStops = arrayOf(
                        0.0f to DiscordIndigoTop,
                        0.48f to DiscordIndigoMid,
                        1.0f to DiscordIndigoDeep,
                    )
                )
            ),
        contentAlignment = Alignment.Center,
    ) {
        // Subtle Discord-style geometric starfield & soft ambient dots
        Canvas(modifier = Modifier.fillMaxSize()) {
            val w = size.width
            val h = size.height
            val dots = listOf(
                Triple(0.11f, 0.14f, 2.2f),
                Triple(0.86f, 0.11f, 2.6f),
                Triple(0.24f, 0.24f, 1.5f),
                Triple(0.76f, 0.21f, 1.8f),
                Triple(0.08f, 0.42f, 1.8f),
                Triple(0.92f, 0.39f, 2.0f),
                Triple(0.15f, 0.68f, 2.1f),
                Triple(0.88f, 0.64f, 1.6f),
                Triple(0.32f, 0.78f, 1.4f),
                Triple(0.72f, 0.76f, 1.9f),
            )
            dots.forEach { (fx, fy, r) ->
                drawCircle(
                    color = Color.White.copy(alpha = 0.22f),
                    radius = r.dp.toPx(),
                    center = Offset(w * fx, h * fy),
                )
            }

            fun drawSparkle(cx: Float, cy: Float, arm: Float, alpha: Float) {
                val inner = arm * 0.28f
                val path = Path().apply {
                    moveTo(cx, cy - arm)
                    lineTo(cx + inner, cy - inner)
                    lineTo(cx + arm, cy)
                    lineTo(cx + inner, cy + inner)
                    lineTo(cx, cy + arm)
                    lineTo(cx - inner, cy + inner)
                    lineTo(cx - arm, cy)
                    lineTo(cx - inner, cy - inner)
                    close()
                }
                drawPath(path, color = Color.White.copy(alpha = alpha))
            }

            drawSparkle(w * 0.18f, h * 0.19f, 7.dp.toPx(), 0.26f)
            drawSparkle(w * 0.82f, h * 0.17f, 6.dp.toPx(), 0.24f)
            drawSparkle(w * 0.90f, h * 0.56f, 5.dp.toPx(), 0.18f)
            drawSparkle(w * 0.10f, h * 0.60f, 5.dp.toPx(), 0.16f)
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
                .widthIn(max = 500.dp)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 24.dp, vertical = 20.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.SpaceBetween,
        ) {
            // Top Brand Wordmark
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.padding(top = 18.dp),
            ) {
                val logoPreview = if (LocalInspectionMode.current) painterResource(R.drawable.ic_concord_logo) else null
                AsyncImage(
                    model = R.drawable.ic_concord_logo,
                    contentDescription = "Concord logo",
                    placeholder = logoPreview,
                    error = logoPreview,
                    modifier = Modifier
                        .size(40.dp)
                        .clip(RoundedCornerShape(12.dp)),
                    contentScale = ContentScale.Crop,
                )
                Spacer(Modifier.width(10.dp))
                Text(
                    text = "CONCORD",
                    color = Color.White,
                    fontSize = 24.sp,
                    fontWeight = FontWeight.Black,
                    letterSpacing = 1.6.sp,
                )
            }

            // Center Authentic Photograph + Welcome Copy
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 24.dp),
            ) {
                val heroPreview = if (LocalInspectionMode.current) painterResource(R.drawable.img_auth_hero) else null
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .aspectRatio(16f / 10f)
                        .shadow(20.dp, RoundedCornerShape(18.dp), ambientColor = Color.Black, spotColor = Color.Black)
                        .clip(RoundedCornerShape(18.dp))
                        .border(1.dp, Color.White.copy(alpha = 0.18f), RoundedCornerShape(18.dp)),
                ) {
                    AsyncImage(
                        model = R.drawable.img_auth_hero,
                        contentDescription = "Late-night voice and chat desk by a rainy window",
                        placeholder = heroPreview,
                        error = heroPreview,
                        modifier = Modifier.fillMaxSize(),
                        contentScale = ContentScale.Crop,
                    )
                    // Subtle bottom film vignette for grounding
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(
                                Brush.verticalGradient(
                                    colorStops = arrayOf(
                                        0.0f to Color.Transparent,
                                        0.68f to Color.Transparent,
                                        1.0f to Color.Black.copy(alpha = 0.35f),
                                    )
                                )
                            )
                    )
                }

                Spacer(Modifier.height(32.dp))

                Text(
                    text = stringResource(R.string.auth_headline),
                    color = Color.White,
                    fontSize = 30.sp,
                    lineHeight = 36.sp,
                    fontWeight = FontWeight.ExtraBold,
                    textAlign = TextAlign.Center,
                )
                Spacer(Modifier.height(10.dp))
                Text(
                    text = stringResource(R.string.auth_subtitle),
                    style = MaterialTheme.typography.bodyLarge,
                    color = Color.White.copy(alpha = 0.80f),
                    textAlign = TextAlign.Center,
                    modifier = Modifier.padding(horizontal = 8.dp),
                )
            }

            // Bottom Action Area — Authentic Discord Mobile White Pill CTA
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 14.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                if (errorMessage != null) {
                    Surface(
                        color = StatusDnd.copy(alpha = 0.22f),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(bottom = 12.dp)
                            .border(1.dp, StatusDnd.copy(alpha = 0.55f), RoundedCornerShape(12.dp)),
                    ) {
                        Text(
                            text = errorMessage ?: "",
                            color = Color(0xFFFFD6D7),
                            style = MaterialTheme.typography.bodySmall,
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                            textAlign = TextAlign.Center,
                        )
                    }
                }

                Button(
                    onClick = {
                        errorMessage = null
                        isLoading = true
                        onGoogleSignInClicked(
                            context = context,
                            credentialManager = credentialManager,
                            onAuthSuccess = {
                                isLoading = false
                                onAuthSuccess()
                            },
                            onAuthError = { msg ->
                                isLoading = false
                                errorMessage = msg
                            },
                            scope = scope,
                            onAuthCancelled = {
                                isLoading = false
                            },
                        )
                    },
                    enabled = !isLoading,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Color.White,
                        contentColor = Color(0xFF141517),
                        disabledContainerColor = Color.White.copy(alpha = 0.72f),
                        disabledContentColor = Color(0xFF141517),
                    ),
                    shape = RoundedCornerShape(28.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(52.dp)
                        .testTag("google_sign_in_button"),
                ) {
                    if (isLoading) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(22.dp),
                            color = Color(0xFF141517),
                            strokeWidth = 2.4.dp,
                        )
                    } else {
                        Text(
                            text = stringResource(R.string.sign_in_with_google),
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                        )
                    }
                }

                Spacer(Modifier.height(12.dp))

                Text(
                    text = "Synced securely in real time with Firebase & Google Sign-In",
                    style = MaterialTheme.typography.bodySmall,
                    color = Color.White.copy(alpha = 0.62f),
                    textAlign = TextAlign.Center,
                )
            }
        }
    }
}
