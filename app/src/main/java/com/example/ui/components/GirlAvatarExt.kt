package com.example.ui.components

import androidx.annotation.DrawableRes
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Face
import androidx.compose.material.icons.rounded.GraphicEq
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.R
import com.example.model.GirlVoiceProfile
import com.example.model.VoiceGender
import com.example.ui.theme.CyanPulse
import com.example.ui.theme.ElectricViolet
import com.example.ui.theme.ObsidianBase
import com.example.ui.theme.RoseGold

@DrawableRes
fun GirlVoiceProfile.drawableResIdOrNull(): Int? = when (this) {
    GirlVoiceProfile.ANAYA -> R.drawable.img_girl_anaya
    GirlVoiceProfile.KAVYA -> R.drawable.img_girl_kavya
    GirlVoiceProfile.JAVERIA -> R.drawable.img_girl_javeria
    GirlVoiceProfile.ZOYA -> R.drawable.img_girl_zoya
    GirlVoiceProfile.MAHIRA -> R.drawable.img_girl_mahira
    GirlVoiceProfile.ZAIN -> R.drawable.img_boy_zain
    GirlVoiceProfile.AARAV -> R.drawable.img_boy_aarav
    GirlVoiceProfile.HAMZA -> R.drawable.img_boy_hamza
    GirlVoiceProfile.KABIR -> R.drawable.img_boy_kabir
    GirlVoiceProfile.DANYAL -> R.drawable.img_boy_danyal
    else -> null
}

@DrawableRes
fun GirlVoiceProfile.drawableResId(): Int = drawableResIdOrNull() ?: R.drawable.img_girl_anaya

/**
 * Renders either the character's bundled 3D studio portrait or a dynamic 3D holographic
 * monogram emblem for expanded Girls & Boys characters without extra bitmap drawables.
 */
@Composable
fun CharacterPortraitVisual(
    profile: GirlVoiceProfile,
    modifier: Modifier = Modifier,
    compact: Boolean = false
) {
    val resId = profile.drawableResIdOrNull()
    if (resId != null) {
        AsyncImage(
            model = resId,
            contentDescription = "${profile.displayName} 3D designer portrait",
            contentScale = ContentScale.Crop,
            modifier = modifier
        )
    } else {
        val accent = Color(profile.accentHex)
        val secondary = if (profile.gender == VoiceGender.MALE) CyanPulse else RoseGold
        Box(
            contentAlignment = Alignment.Center,
            modifier = modifier.background(
                Brush.linearGradient(
                    colors = listOf(
                        ObsidianBase,
                        accent.copy(alpha = 0.28f),
                        ElectricViolet.copy(alpha = 0.34f),
                        ObsidianBase
                    )
                )
            )
        ) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                val c = Offset(size.width / 2f, size.height / 2f)
                val r = size.minDimension * 0.42f
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(accent.copy(alpha = 0.52f), Color.Transparent),
                        center = c,
                        radius = r * 1.3f
                    ),
                    radius = r * 1.3f,
                    center = c
                )
                drawCircle(
                    brush = Brush.sweepGradient(listOf(accent, secondary, ElectricViolet, accent)),
                    radius = r,
                    center = c,
                    style = Stroke(width = if (compact) 1.5.dp.toPx() else 2.5.dp.toPx())
                )
            }

            if (compact) {
                Text(
                    text = profile.displayName.take(2).uppercase(),
                    style = MaterialTheme.typography.titleMedium.copy(
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 15.sp
                    ),
                    color = Color.White
                )
            } else {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center,
                    modifier = Modifier.padding(8.dp)
                ) {
                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier
                            .size(56.dp)
                            .clip(CircleShape)
                            .background(accent.copy(alpha = 0.22f))
                    ) {
                        Icon(
                            imageVector = if (profile.gender == VoiceGender.MALE) {
                                Icons.Rounded.GraphicEq
                            } else {
                                Icons.Rounded.Face
                            },
                            contentDescription = null,
                            tint = accent,
                            modifier = Modifier.size(30.dp)
                        )
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = profile.displayName.uppercase(),
                        style = MaterialTheme.typography.titleMedium.copy(
                            fontWeight = FontWeight.ExtraBold,
                            letterSpacing = 1.4.sp
                        ),
                        color = Color.White
                    )
                    Text(
                        text = profile.urduName,
                        style = MaterialTheme.typography.labelMedium,
                        color = accent
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Surface(
                        color = secondary.copy(alpha = 0.22f),
                        shape = CircleShape
                    ) {
                        Text(
                            text = if (profile.gender == VoiceGender.MALE) "BOY VOICE HD" else "GIRL VOICE HD",
                            style = MaterialTheme.typography.labelSmall,
                            color = secondary,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                        )
                    }
                }
            }
        }
    }
}
