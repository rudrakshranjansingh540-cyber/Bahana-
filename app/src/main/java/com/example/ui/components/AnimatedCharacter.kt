package com.example.ui.components

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.model.BahanaPersonality
import com.example.model.DramaLevel
import com.example.ui.theme.BollywoodPink
import com.example.ui.theme.DramaticAmber
import com.example.ui.theme.ElectricPurple
import com.example.ui.theme.HonestTeal
import com.example.ui.theme.MahaCrimson
import com.example.ui.theme.MarigoldYellow
import com.example.ui.theme.MasalaOrange
import com.example.ui.theme.SafeMint

@Composable
fun ReactiveCharacterBanner(
    situationTitle: String,
    dramaLevel: DramaLevel,
    personality: BahanaPersonality,
    isHonestMode: Boolean,
    modifier: Modifier = Modifier
) {
    val reactionLine = remember(situationTitle, dramaLevel, personality, isHonestMode) {
        buildReactionLine(
            situationTitle = situationTitle,
            dramaLevel = dramaLevel,
            personality = personality,
            isHonestMode = isHonestMode
        )
    }

    val borderBrush = remember(dramaLevel, isHonestMode) {
        if (isHonestMode) {
            Brush.linearGradient(listOf(HonestTeal, SafeMint))
        } else {
            when (dramaLevel) {
                DramaLevel.SAFE -> Brush.linearGradient(listOf(SafeMint, ElectricPurple))
                DramaLevel.DRAMATIC -> Brush.linearGradient(listOf(MasalaOrange, MarigoldYellow))
                DramaLevel.MAHA_DRAMA -> Brush.linearGradient(listOf(MahaCrimson, BollywoodPink, ElectricPurple))
            }
        }
    }

    Surface(
        modifier = modifier
            .fillMaxWidth()
            .border(1.5.dp, borderBrush, RoundedCornerShape(24.dp)),
        shape = RoundedCornerShape(24.dp),
        color = MaterialTheme.colorScheme.surface
    ) {
        Row(
            modifier = Modifier.padding(14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            ReactiveMascotCanvas(
                dramaLevel = dramaLevel,
                personality = personality,
                isHonestMode = isHonestMode,
                animate = false,
                modifier = Modifier.size(72.dp)
            )
            Spacer(modifier = Modifier.width(12.dp))
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(50))
                        .background(
                            if (isHonestMode) HonestTeal.copy(alpha = 0.15f)
                            else ElectricPurple.copy(alpha = 0.12f)
                        )
                        .padding(horizontal = 8.dp, vertical = 3.dp)
                ) {
                    Text(
                        text = if (isHonestMode) "😇 Sant Chintu Mode" else "${personality.emoji} Chintu Reacts",
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold,
                        color = if (isHonestMode) HonestTeal else MaterialTheme.colorScheme.primary
                    )
                }
                AnimatedContent(
                    targetState = reactionLine,
                    transitionSpec = { fadeIn(tween(180)) togetherWith fadeOut(tween(120)) },
                    label = "reaction_text"
                ) { line ->
                    Text(
                        text = line,
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.Medium,
                        color = MaterialTheme.colorScheme.onSurface,
                        maxLines = 3,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }
    }
}

@Composable
fun ReactiveMascotCanvas(
    dramaLevel: DramaLevel,
    personality: BahanaPersonality,
    isHonestMode: Boolean,
    animate: Boolean = true,
    modifier: Modifier = Modifier
) {
    val bobY: Float
    val haloAngle: Float
    if (animate) {
        val infinite = rememberInfiniteTransition(label = "mascot_anim")
        val animBob by infinite.animateFloat(
            initialValue = -3f,
            targetValue = 3f,
            animationSpec = infiniteRepeatable(
                animation = tween(1200, easing = FastOutSlowInEasing),
                repeatMode = RepeatMode.Reverse
            ),
            label = "bob"
        )
        val animHalo by infinite.animateFloat(
            initialValue = 0f,
            targetValue = 360f,
            animationSpec = infiniteRepeatable(
                animation = tween(5200, easing = FastOutSlowInEasing)
            ),
            label = "spin"
        )
        bobY = animBob
        haloAngle = animHalo
    } else {
        bobY = 0f
        haloAngle = 25f
    }

    val auraColor = when {
        isHonestMode -> HonestTeal
        dramaLevel == DramaLevel.SAFE -> SafeMint
        dramaLevel == DramaLevel.DRAMATIC -> DramaticAmber
        else -> MahaCrimson
    }

    Box(
        modifier = modifier.drawWithCache {
            val w = size.width
            val h = size.height
            val baseCenter = Offset(w / 2f, h / 2f)
            val radius = w * 0.34f
            val auraBrush = Brush.radialGradient(
                colors = listOf(auraColor.copy(alpha = 0.24f), Color.Transparent),
                center = baseCenter,
                radius = w * 0.5f
            )
            val faceBrush = Brush.verticalGradient(
                colors = listOf(Color(0xFFFFD166), Color(0xFFFF9F1C))
            )
            val outlineStroke = Stroke(width = 3f)
            val arcStroke = Stroke(width = 3.5f, cap = StrokeCap.Round)
            val hairStroke = Stroke(width = 4.5f, cap = StrokeCap.Round)
            val smileStroke = Stroke(width = 4f, cap = StrokeCap.Round)
            val haloStroke = Stroke(width = 4f)

            val hairPath = Path()
            val dropPath = Path()
            val mouthPath = Path()

            onDrawBehind {
                val center = Offset(baseCenter.x, baseCenter.y + bobY)

                drawCircle(
                    brush = auraBrush,
                    radius = w * 0.5f,
                    center = center
                )

                if (!isHonestMode && dramaLevel == DramaLevel.MAHA_DRAMA) {
                    rotate(haloAngle, pivot = center) {
                        val ringTopLeft = Offset(center.x - radius * 1.25f, center.y - radius * 1.25f)
                        val ringSize = Size(radius * 2.5f, radius * 2.5f)
                        drawArc(
                            color = BollywoodPink,
                            startAngle = 0f,
                            sweepAngle = 110f,
                            useCenter = false,
                            topLeft = ringTopLeft,
                            size = ringSize,
                            style = arcStroke
                        )
                        drawArc(
                            color = MarigoldYellow,
                            startAngle = 180f,
                            sweepAngle = 110f,
                            useCenter = false,
                            topLeft = ringTopLeft,
                            size = ringSize,
                            style = arcStroke
                        )
                    }
                }

                if (isHonestMode) {
                    drawOval(
                        color = MarigoldYellow,
                        topLeft = Offset(center.x - radius * 0.6f, center.y - radius * 1.32f),
                        size = Size(radius * 1.2f, radius * 0.34f),
                        style = haloStroke
                    )
                }

                drawCircle(brush = faceBrush, radius = radius, center = center)
                drawCircle(color = Color(0xFF2E1065), radius = radius, center = center, style = outlineStroke)

                hairPath.reset()
                hairPath.moveTo(center.x - radius * 0.25f, center.y - radius * 0.92f)
                hairPath.quadraticTo(
                    center.x,
                    center.y - radius * 1.28f,
                    center.x + radius * 0.25f,
                    center.y - radius * 0.92f
                )
                drawPath(hairPath, color = Color(0xFF2E1065), style = hairStroke)

                val eyeY = center.y - radius * 0.14f
                val leftEye = Offset(center.x - radius * 0.34f, eyeY)
                val rightEye = Offset(center.x + radius * 0.34f, eyeY)

                if (personality == BahanaPersonality.OVERCONFIDENT_CEO && !isHonestMode) {
                    drawRoundRect(
                        color = Color(0xFF1E1033),
                        topLeft = Offset(center.x - radius * 0.68f, eyeY - radius * 0.18f),
                        size = Size(radius * 0.58f, radius * 0.36f),
                        cornerRadius = CornerRadius(6f, 6f)
                    )
                    drawRoundRect(
                        color = Color(0xFF1E1033),
                        topLeft = Offset(center.x + radius * 0.1f, eyeY - radius * 0.18f),
                        size = Size(radius * 0.58f, radius * 0.36f),
                        cornerRadius = CornerRadius(6f, 6f)
                    )
                    drawLine(
                        color = Color(0xFF1E1033),
                        start = Offset(center.x - radius * 0.1f, eyeY),
                        end = Offset(center.x + radius * 0.1f, eyeY),
                        strokeWidth = 3f
                    )
                } else {
                    val eyeSize = when {
                        isHonestMode -> radius * 0.15f
                        dramaLevel == DramaLevel.MAHA_DRAMA -> radius * 0.24f
                        dramaLevel == DramaLevel.DRAMATIC -> radius * 0.2f
                        else -> radius * 0.16f
                    }
                    drawCircle(Color.White, radius = eyeSize, center = leftEye)
                    drawCircle(Color.White, radius = eyeSize, center = rightEye)
                    drawCircle(Color(0xFF1E1033), radius = eyeSize * 0.55f, center = leftEye)
                    drawCircle(Color(0xFF1E1033), radius = eyeSize * 0.55f, center = rightEye)
                }

                if (!isHonestMode && dramaLevel != DramaLevel.SAFE) {
                    val dropX = center.x + radius * 0.78f
                    val dropY = center.y - radius * 0.35f
                    dropPath.reset()
                    dropPath.moveTo(dropX, dropY - 7f)
                    dropPath.quadraticTo(dropX + 6f, dropY + 3f, dropX, dropY + 7f)
                    dropPath.quadraticTo(dropX - 6f, dropY + 3f, dropX, dropY - 7f)
                    drawPath(dropPath, color = Color(0xFF38BDF8))
                }

                when {
                    isHonestMode || dramaLevel == DramaLevel.SAFE -> {
                        mouthPath.reset()
                        mouthPath.moveTo(center.x - radius * 0.32f, center.y + radius * 0.25f)
                        mouthPath.quadraticTo(
                            center.x,
                            center.y + radius * 0.55f,
                            center.x + radius * 0.32f,
                            center.y + radius * 0.25f
                        )
                        drawPath(mouthPath, color = Color(0xFF2E1065), style = smileStroke)
                    }
                    dramaLevel == DramaLevel.DRAMATIC -> {
                        drawOval(
                            color = Color(0xFF2E1065),
                            topLeft = Offset(center.x - radius * 0.22f, center.y + radius * 0.2f),
                            size = Size(radius * 0.44f, radius * 0.28f)
                        )
                    }
                    else -> {
                        drawOval(
                            color = Color(0xFF9F1239),
                            topLeft = Offset(center.x - radius * 0.28f, center.y + radius * 0.16f),
                            size = Size(radius * 0.56f, radius * 0.42f)
                        )
                    }
                }
            }
        }
    )
}

private fun buildReactionLine(
    situationTitle: String,
    dramaLevel: DramaLevel,
    personality: BahanaPersonality,
    isHonestMode: Boolean
): String {
    if (isHonestMode) {
        return "Seedha sach bolna hai, par itni comedy ke saath ki samne wala hass ke maaf kar de! 😇"
    }
    val lower = situationTitle.lowercase()
    val situationComment = when {
        lower.contains("test") || lower.contains("exam") || lower.contains("result") ->
            "Arre marks ka kya hai, comeback story ready ho rahi hai!"
        lower.contains("mummy") || lower.contains("papa") || lower.contains("ghar") ->
            "Alert! Ghar pe CBI interrogation ki taiyaari hai — solid script chahiye!"
        lower.contains("phone") || lower.contains("gaming") ->
            "History aur screen-time dono khatre mein hain, alibi load kar raha hoon!"
        lower.contains("birthday") || lower.contains("reply") || lower.contains("call") ->
            "Dost naaraz lag raha hai, full emotional + witty cover-up banate hain!"
        else ->
            "Situation tight hai boss, par apna cinematic bahana full ready hai!"
    }
    val dramaQuip = when (dramaLevel) {
        DramaLevel.SAFE -> "Believable & clean rakhunga."
        DramaLevel.DRAMATIC -> "Thoda Bollywood tadka lagayenge!"
        DramaLevel.MAHA_DRAMA -> "NASA, multiverse aur courts sab bula raha hoon!"
    }
    return "$situationComment (${personality.label}: $dramaQuip)"
}
