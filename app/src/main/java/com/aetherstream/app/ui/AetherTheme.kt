package com.aetherstream.app.ui
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties

import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.height

import android.app.UiModeManager
import android.content.Context
import android.content.pm.PackageManager
import android.content.res.Configuration
import android.graphics.Bitmap
import android.graphics.Color as AndroidColor
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.focusable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Backspace
import androidx.compose.material.icons.automirrored.rounded.Send
import androidx.compose.material.icons.rounded.Videocam
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.composed
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.draw.shadow
import androidx.compose.foundation.focusGroup
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.google.zxing.BarcodeFormat
import com.google.zxing.qrcode.QRCodeWriter

@Volatile
var isTvRuntime: Boolean = false

object Palette {
    val Bg = Color(0xFF070B14)
    val NavBar = Color(0xB8111829)
    val Card = Color(0x8A162036)
    val CardElevated = Color(0xB31E2A45)
    val GlassFill = Color(0x7A162038)
    val GlassStrong = Color(0xB810182B)
    val Border = Color(0x36FFFFFF)
    val PillWhite = Color(0xFFEAEFF8)
    val PillDarkText = Color(0xFF0C111E)
    val Accent = Color(0xFF2F9BFF)
    val AccentGlow = Color(0xFF0E2954)
    val Green = Color(0xFF22C55E)
    val Yellow = Color(0xFFFACC15)
    val Purple = Color(0xFFA855F7)
    val Red = Color(0xFFEF4444)
    val Teal = Color(0xFF14B8A6)
    val Danger = Color(0xFFF87171)
    val Text = Color(0xFFF1F5F9)
    val Muted = Color(0xFF94A3B8)
}

fun Modifier.glassSurface(
    shape: Shape = RoundedCornerShape(18.dp),
    tint: Color = Palette.GlassFill,
    borderWidth: Dp = 0.85.dp,
): Modifier = if (isTvRuntime) {
    this
        .clip(shape)
        .background(Color(0xFF141B2D))
        .border(width = borderWidth, color = Color(0x26FFFFFF), shape = shape)
} else {
    this
        .clip(shape)
        .background(tint)
        .background(
            Brush.verticalGradient(
                listOf(Color(0x24FFFFFF), Color(0x0BFFFFFF), Color(0x04FFFFFF)),
            ),
        )
        .border(
            width = borderWidth,
            brush = Brush.linearGradient(
                listOf(Color(0x4DFFFFFF), Color(0x16FFFFFF), Color(0x28FFFFFF)),
            ),
            shape = shape,
        )
}

fun Modifier.glassFloatingBar(
    shape: Shape = RoundedCornerShape(32.dp),
): Modifier = this
    .shadow(
        elevation = 20.dp,
        shape = shape,
        ambientColor = Color(0xCC000000),
        spotColor = Color(0xEE000000),
    )
    .clip(shape)
    .background(Palette.GlassStrong)
    .background(
        Brush.verticalGradient(
            listOf(Color(0x33FFFFFF), Color(0x12FFFFFF), Color(0x08FFFFFF)),
        ),
    )
    .border(
        width = 1.dp,
        brush = Brush.linearGradient(
            listOf(Color(0x5CFFFFFF), Color(0x1AFFFFFF), Color(0x38FFFFFF)),
        ),
        shape = shape,
    )

@Composable
fun AetherGlassBackground(
    modifier: Modifier = Modifier,
    content: @Composable BoxScope.() -> Unit,
) {
    if (isTvRuntime) {
        Box(modifier = modifier.background(Color(0xFF0A0D14))) {
            content()
        }
        return
    }
    Box(modifier = modifier.background(Palette.Bg)) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.radialGradient(
                        colors = listOf(Color(0x4D1E4B9E), Color.Transparent),
                        center = Offset(920f, 180f),
                        radius = 950f,
                    ),
                ),
        )
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.radialGradient(
                        colors = listOf(Color(0x42352078), Color.Transparent),
                        center = Offset(140f, 1850f),
                        radius = 1050f,
                    ),
                ),
        )
        content()
    }
}

fun Context.isTvDevice(): Boolean {
    val ui = getSystemService(Context.UI_MODE_SERVICE) as? UiModeManager
    if (ui?.currentModeType == Configuration.UI_MODE_TYPE_TELEVISION) return true
    return packageManager.hasSystemFeature(PackageManager.FEATURE_LEANBACK)
}

fun Modifier.tvFocusRing(
    shape: Shape = RoundedCornerShape(16.dp),
    scaleOnFocus: Float = 1.05f,
): Modifier = composed {
    var focused by remember { mutableStateOf(false) }
    val scale by animateFloatAsState(
        targetValue = if (focused) scaleOnFocus else 1f,
        animationSpec = tween(durationMillis = 90, easing = FastOutSlowInEasing),
        label = "tvScale",
    )
    this
        .graphicsLayer {
            scaleX = scale
            scaleY = scale
        }
        .onFocusChanged { focused = it.hasFocus }
        .then(if (focused) Modifier.border(2.dp, Palette.PillWhite, shape) else Modifier)
}

@Composable
fun VideoGlowPlaceholder(modifier: Modifier = Modifier) {
    Box(
        modifier = if (isTvRuntime) {
            modifier.background(Color(0xFF0D172B))
        } else {
            modifier.background(
                Brush.radialGradient(
                    colors = listOf(Color(0xFF16428A), Color(0xFF0B1C3D), Color(0xFF091224)),
                ),
            )
        },
        contentAlignment = Alignment.Center,
    ) {
        Icon(
            imageVector = Icons.Rounded.Videocam,
            contentDescription = null,
            tint = Color(0xFF2196F3),
            modifier = Modifier.size(56.dp),
        )
    }
}

@Composable
fun ChannelGlowPlaceholder(modifier: Modifier = Modifier) {
    Box(
        modifier = if (isTvRuntime) {
            modifier.background(Color(0xFF0D172B))
        } else {
            modifier.background(
                Brush.radialGradient(
                    colors = listOf(Color(0xFF143C7E), Color(0xFF0B1A38), Color(0xFF091224)),
                ),
            )
        },
        contentAlignment = Alignment.Center,
    ) {
        Icon(
            imageVector = Icons.AutoMirrored.Rounded.Send,
            contentDescription = null,
            tint = Color(0xFF29B6F6),
            modifier = Modifier.size(52.dp),
        )
    }
}

@Composable
fun BadgePill(text: String, color: Color = Palette.Accent) {
    Box(
        modifier = Modifier
            .glassSurface(RoundedCornerShape(8.dp), tint = color.copy(alpha = 0.2f), borderWidth = 0.6.dp)
            .padding(horizontal = 7.dp, vertical = 2.dp),
    ) {
        Text(text, color = color, fontSize = 10.sp, fontWeight = FontWeight.SemiBold, maxLines = 1)
    }
}

@Composable
fun ThumbnailProgressBar(
    positionSec: Double,
    durationSec: Double,
    modifier: Modifier = Modifier,
) {
    if (durationSec <= 0.0 || positionSec <= 0.0) return
    val frac = (positionSec / durationSec).toFloat().coerceIn(0.02f, 1f)
    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(3.5.dp)
            .background(Color(0x80000000)),
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth(frac)
                .fillMaxHeight()
                .background(Palette.Accent),
        )
    }
}

@Composable
fun PinKeypadDialog(
    title: String,
    errorText: String? = null,
    onPinComplete: (String) -> Unit,
    onDismiss: (() -> Unit)? = null,
) {
    var pin by remember { mutableStateOf("") }
    val firstKeyFocus = remember { FocusRequester() }
    var entered by remember { mutableStateOf(false) }

    val cardScale by animateFloatAsState(
        targetValue = if (entered) 1f else 0.92f,
        animationSpec = tween(durationMillis = 190, easing = FastOutSlowInEasing),
        label = "pinCardScale",
    )
    val cardAlpha by animateFloatAsState(
        targetValue = if (entered) 1f else 0f,
        animationSpec = tween(durationMillis = 170, easing = FastOutSlowInEasing),
        label = "pinCardAlpha",
    )

    LaunchedEffect(Unit) {
        entered = true
        androidx.compose.runtime.withFrameNanos { }
        kotlinx.coroutines.delay(50)
        runCatching { firstKeyFocus.requestFocus() }
        kotlinx.coroutines.delay(120)
        runCatching { firstKeyFocus.requestFocus() }
    }

    Dialog(
        onDismissRequest = { onDismiss?.invoke() },
        properties = DialogProperties(
            usePlatformDefaultWidth = false,
            dismissOnBackPress = onDismiss != null,
            dismissOnClickOutside = false,
        ),
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Color(0xCC04070E))
                .padding(24.dp),
            contentAlignment = Alignment.Center,
        ) {
            Column(
                modifier = Modifier
                    .widthIn(max = 330.dp)
                    .fillMaxWidth()
                    .graphicsLayer {
                        scaleX = cardScale
                        scaleY = cardScale
                        alpha = cardAlpha
                    }
                    .glassFloatingBar(RoundedCornerShape(28.dp))
                    .padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(18.dp),
            ) {
                Text(title, color = Palette.Text, fontSize = 20.sp, fontWeight = FontWeight.SemiBold)

                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    repeat(6) { idx ->
                        val filled = idx < pin.length
                        val dotScale by animateFloatAsState(
                            targetValue = if (filled) 1.25f else 1f,
                            animationSpec = tween(durationMillis = 140, easing = FastOutSlowInEasing),
                            label = "pinDotScale_$idx",
                        )
                        val dotColor by animateColorAsState(
                            targetValue = if (filled) Palette.PillWhite else Color(0x55FFFFFF),
                            animationSpec = tween(durationMillis = 140),
                            label = "pinDotColor_$idx",
                        )
                        Box(
                            modifier = Modifier
                                .size(11.dp)
                                .graphicsLayer {
                                    scaleX = dotScale
                                    scaleY = dotScale
                                }
                                .clip(CircleShape)
                                .background(dotColor),
                        )
                    }
                }

                if (!errorText.isNullOrBlank()) {
                    Text(errorText, color = Palette.Danger, fontSize = 12.sp)
                }

                val rows = listOf(
                    listOf("1", "2", "3"),
                    listOf("4", "5", "6"),
                    listOf("7", "8", "9"),
                    listOf("", "0", "DEL"),
                )
                Column(
                    modifier = Modifier.focusGroup(),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    rows.forEach { row ->
                        Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                            row.forEach { key ->
                                if (key.isEmpty()) {
                                    Spacer(Modifier.size(60.dp))
                                } else {
                                    Box(
                                        modifier = Modifier
                                            .size(60.dp)
                                            .tvFocusRing(CircleShape, 1.08f)
                                            .glassSurface(CircleShape, tint = Color(0x33FFFFFF))
                                            .then(if (key == "1") Modifier.focusRequester(firstKeyFocus) else Modifier)
                                            .clickable {
                                                if (key == "DEL") {
                                                    if (pin.isNotEmpty()) pin = pin.dropLast(1)
                                                } else if (pin.length < 6) {
                                                    pin += key
                                                    if (pin.length == 6) {
                                                        val completed = pin
                                                        pin = ""
                                                        onPinComplete(completed)
                                                    }
                                                }
                                            },
                                        contentAlignment = Alignment.Center,
                                    ) {
                                        if (key == "DEL") {
                                            Icon(Icons.AutoMirrored.Rounded.Backspace, contentDescription = "Delete", tint = Palette.Text, modifier = Modifier.size(22.dp))
                                        } else {
                                            Text(key, color = Palette.Text, fontSize = 20.sp, fontWeight = FontWeight.Medium)
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                if (onDismiss != null) {
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                        TextButton(
                            onClick = onDismiss,
                            modifier = Modifier.tvFocusRing(RoundedCornerShape(12.dp), 1.05f),
                        ) { Text("Cancel", color = Palette.Muted) }
                    }
                }
            }
        }
    }
}

fun makeQrBitmap(data: String, sizePx: Int = 512): ImageBitmap? {
    if (data.isBlank()) return null
    return runCatching {
        val m = QRCodeWriter().encode(data, BarcodeFormat.QR_CODE, sizePx, sizePx)
        val bmp = Bitmap.createBitmap(sizePx, sizePx, Bitmap.Config.ARGB_8888)
        for (x in 0 until sizePx) {
            for (y in 0 until sizePx) {
                bmp.setPixel(x, y, if (m.get(x, y)) AndroidColor.BLACK else AndroidColor.WHITE)
            }
        }
        bmp.asImageBitmap()
    }.getOrNull()
}
