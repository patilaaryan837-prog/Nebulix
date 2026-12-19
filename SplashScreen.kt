package com.nebulix.app.ui.splash

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.Shadow
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.nebulix.app.ui.theme.ElectricPurple
import com.nebulix.app.ui.theme.NeonCyan
import com.nebulix.app.ui.theme.brandFont
import kotlin.math.cos
import kotlin.math.min
import kotlin.math.sin
import kotlin.random.Random

private const val TOTAL = 6.0f
private val PINK = Color(0xFFFF3DF2)

/** 6-second cinematic intro drawn natively (no video file, tiny and fast). */
@Composable
fun SplashScreen(onFinished: () -> Unit) {
    var t by remember { mutableFloatStateOf(0f) }
    val stars = remember { List(120) { floatArrayOf(Random.nextFloat(), Random.nextFloat(), 0.6f + Random.nextFloat() * 1.8f, Random.nextFloat() * 6.28f) } }
    val parts = remember { List(110) { floatArrayOf(Random.nextFloat() * 6.2832f, 0.45f + Random.nextFloat() * 0.55f, 1.5f + Random.nextFloat() * 3f, if (Random.nextBoolean()) 1f else 0f) } }
    LaunchedEffect(Unit) {
        val start = withFrameNanos { it }
        while (t < TOTAL) withFrameNanos { n -> t = (n - start) / 1_000_000_000f }
        onFinished()
    }

    val ctx = LocalContext.current
    val logoRes = remember { ctx.resources.getIdentifier("nebulix_logo", "drawable", ctx.packageName) }
    val titleFont = brandFont("orbitron_bold", FontFamily.SansSerif)
    val scriptFont = brandFont("brand_script", FontFamily.Cursive)

    fun ramp(from: Float, len: Float) = ((t - from) / len).coerceIn(0f, 1f)
    val logoP = ramp(3.0f, 1.0f).let { 1f - (1f - it) * (1f - it) * (1f - it) }
    val textA = ramp(3.7f, 0.8f)
    val tagA = ramp(4.4f, 0.7f)
    val credA = ramp(4.8f, 0.6f) * (1f - ramp(5.6f, 0.4f))
    val outFade = 1f - ramp(5.7f, 0.3f)

    BoxWithConstraints(Modifier.fillMaxSize().background(Color.Black)) {
        val ringDp = min(maxWidth.value, maxHeight.value) * 0.30f
        Canvas(Modifier.fillMaxSize()) {
            val cx = size.width / 2f; val cy = size.height / 2f
            val r = min(size.width, size.height) * 0.30f
            val far = maxOf(size.width, size.height)
            // twinkling stars
            stars.forEach { s ->
                val a = (0.35f + 0.65f * (0.5f + 0.5f * sin(t * 2f + s[3]))) * outFade
                drawCircle(Color.White.copy(alpha = a * 0.8f), s[2], Offset(s[0] * size.width, s[1] * size.height))
            }
            // particles flying to the centre
            val k = (t / 2.4f).coerceIn(0f, 1f); val e = 1f - (1f - k) * (1f - k) * (1f - k)
            val fade = (t / 1.2f).coerceIn(0f, 1f) * outFade
            parts.forEach { p ->
                val rad = far * p[1] * (1f - e) + r * e
                val a = p[0] + t * 0.6f * e
                val c = if (p[3] > 0.5f) NeonCyan else ElectricPurple
                val pos = Offset(cx + cos(a) * rad, cy + sin(a) * rad)
                drawCircle(c.copy(alpha = 0.18f * fade), p[2] * 3f, pos)
                drawCircle(c.copy(alpha = fade), p[2], pos)
            }
            drawPortal(t, cx, cy, r, outFade)
        }
        if (logoRes != 0) {
            Image(
                painter = painterResource(logoRes), contentDescription = "NEBULIX logo",
                modifier = Modifier.align(Alignment.Center).size((ringDp * 1.3f).dp)
                    .graphicsLayer { alpha = logoP * outFade; scaleX = 0.6f + 0.4f * logoP; scaleY = 0.6f + 0.4f * logoP }
            )
        } else {
            Canvas(
                Modifier.align(Alignment.Center).size((ringDp * 1.3f).dp)
                    .graphicsLayer { alpha = logoP * outFade; scaleX = 0.6f + 0.4f * logoP; scaleY = 0.6f + 0.4f * logoP }
            ) { drawEmblem(t) }
        }
        Text(
            "NEBULIX",
            modifier = Modifier.align(Alignment.Center).offset(y = (ringDp + 54f).dp).graphicsLayer { alpha = textA * outFade },
            style = TextStyle(
                brush = Brush.horizontalGradient(listOf(NeonCyan, Color.White, ElectricPurple)),
                fontFamily = titleFont, fontWeight = FontWeight.Black, fontSize = 34.sp, letterSpacing = 10.sp,
                shadow = Shadow(NeonCyan.copy(alpha = 0.6f), Offset.Zero, 24f)
            )
        )
        Text(
            "YOUR SCREEN. YOUR UNIVERSE.",
            modifier = Modifier.align(Alignment.Center).offset(y = (ringDp + 100f).dp).graphicsLayer { alpha = tagA * outFade },
            color = Color(0xFF9AA0B8), fontSize = 12.sp, letterSpacing = 3.sp
        )
        Text(
            "Made by Aaryan Patil",
            modifier = Modifier.align(Alignment.BottomCenter).navigationBarsPadding().padding(bottom = 40.dp)
                .graphicsLayer { alpha = credA },
            style = TextStyle(
                brush = Brush.horizontalGradient(listOf(NeonCyan, PINK, ElectricPurple)),
                fontFamily = scriptFont, fontSize = 24.sp, letterSpacing = 1.sp,
                shadow = Shadow(ElectricPurple.copy(alpha = 0.7f), Offset.Zero, 18f)
            )
        )
    }
}

private fun DrawScope.drawPortal(t: Float, cx: Float, cy: Float, r: Float, outFade: Float) {
    val q = ((t - 1.2f) / 2f).coerceIn(0f, 1f) * outFade
    if (q <= 0f) return
    drawCircle(
        Brush.radialGradient(listOf(Color.White.copy(alpha = 0.35f * q), ElectricPurple.copy(alpha = 0.25f * q), Color.Transparent), Offset(cx, cy), r * 1.2f),
        r * 1.2f, Offset(cx, cy)
    )
    for (arm in 0 until 3) {
        for (i in 0 until 70) {
            val u = i / 70f
            val ang = arm * 2.0944f + u * 5.5f + t * 0.9f
            val rad = r * 1.15f * u * q
            drawCircle(lerp(NeonCyan, ElectricPurple, u).copy(alpha = (1f - u * 0.6f) * q), 1.5f + (1f - u) * 3f, Offset(cx + cos(ang) * rad, cy + sin(ang) * rad * 0.9f))
        }
    }
    if (t > 1.6f) {
        val p = ((t - 1.6f) / 1.4f).coerceIn(0f, 1f)
        val tl = Offset(cx - r, cy - r); val sz = Size(r * 2, r * 2)
        drawArc(NeonCyan.copy(alpha = 0.25f * outFade), -90f, 360f * p, false, tl, sz, style = Stroke(18f))
        drawArc(NeonCyan.copy(alpha = outFade), -90f, 360f * p, false, tl, sz, style = Stroke(6f))
        val r2 = r * 0.86f
        drawArc(ElectricPurple.copy(alpha = outFade), 90f, 360f * p, false, Offset(cx - r2, cy - r2), Size(r2 * 2, r2 * 2), style = Stroke(4f))
    }
}

/** Built-in futuristic emblem: glowing hexagon with an "N" and an orbiting spark. Used if you add no logo.png. */
private fun DrawScope.drawEmblem(t: Float) {
    val s = size.minDimension; val c = center; val r = s * 0.42f
    fun hex(rad: Float) = Path().apply {
        for (i in 0 until 6) {
            val a = Math.toRadians((-90.0 + 60.0 * i)).toFloat()
            val x = c.x + cos(a) * rad; val y = c.y + sin(a) * rad
            if (i == 0) moveTo(x, y) else lineTo(x, y)
        }
        close()
    }
    val grad = Brush.linearGradient(listOf(NeonCyan, ElectricPurple), Offset(0f, 0f), Offset(s, s))
    drawPath(hex(r), NeonCyan.copy(alpha = 0.22f), style = Stroke(s * 0.09f, join = StrokeJoin.Round))
    drawPath(hex(r), grad, style = Stroke(s * 0.03f, join = StrokeJoin.Round))
    drawPath(hex(r * 0.78f), ElectricPurple.copy(alpha = 0.7f), style = Stroke(s * 0.012f, join = StrokeJoin.Round))
    val n = Path().apply {
        moveTo(c.x - r * 0.36f, c.y + r * 0.38f); lineTo(c.x - r * 0.36f, c.y - r * 0.38f)
        lineTo(c.x + r * 0.36f, c.y + r * 0.38f); lineTo(c.x + r * 0.36f, c.y - r * 0.38f)
    }
    drawPath(n, NeonCyan.copy(alpha = 0.3f), style = Stroke(s * 0.12f, cap = StrokeCap.Round, join = StrokeJoin.Round))
    drawPath(n, grad, style = Stroke(s * 0.06f, cap = StrokeCap.Round, join = StrokeJoin.Round))
    val a = t * 1.6f
    val orbit = Offset(c.x + cos(a) * r * 1.12f, c.y + sin(a) * r * 1.12f)
    drawCircle(Color.White.copy(alpha = 0.3f), s * 0.05f, orbit)
    drawCircle(Color.White, s * 0.02f, orbit)
}
