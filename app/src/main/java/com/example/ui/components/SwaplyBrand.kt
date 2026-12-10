package com.example.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.SwapHoriz
import androidx.compose.material.icons.filled.Verified
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.R
import com.example.data.model.ExchangeStatus
import com.example.data.seed.SampleMarketplaceData
import com.example.ui.theme.AccentOrangeSoft
import com.example.ui.theme.ErrorContainer
import com.example.ui.theme.ErrorRed
import com.example.ui.theme.SuccessContainer
import com.example.ui.theme.SuccessGreen

/**
 * Custom SWAPLY wordmark with two interlocking exchange arrows emblem.
 */
@Composable
fun SwaplyWordmark(
    modifier: Modifier = Modifier,
    darkBackground: Boolean = false,
    showTagline: Boolean = false
) {
    val primaryTint = if (darkBackground) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.primary
    val accentTint = MaterialTheme.colorScheme.tertiary
    val subTint = if (darkBackground) MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.78f) else MaterialTheme.colorScheme.onSurfaceVariant

    Row(
        modifier = modifier,
        verticalAlignment = Alignment.CenterVertically
    ) {
        SwaplyEmblem(
            size = 34.dp,
            primaryColor = if (darkBackground) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.primary,
            accentColor = accentTint
        )
        Spacer(modifier = Modifier.width(10.dp))
        Column {
            Text(
                text = "SWAPLY",
                style = MaterialTheme.typography.titleLarge.copy(
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 1.2.dp.value.let { androidx.compose.ui.unit.TextUnit.Unspecified }
                ),
                color = primaryTint
            )
            if (showTagline) {
                Text(
                    text = stringResource(R.string.tagline),
                    style = MaterialTheme.typography.labelSmall,
                    color = subTint
                )
            }
        }
    }
}

@Composable
fun SwaplyEmblem(
    size: Dp = 32.dp,
    primaryColor: Color = MaterialTheme.colorScheme.primary,
    accentColor: Color = MaterialTheme.colorScheme.tertiary
) {
    Canvas(modifier = Modifier.size(size)) {
        val stroke = this.size.minDimension * 0.14f
        val pad = stroke * 0.9f
        val arcSize = Size(this.size.width - pad * 2f, this.size.height - pad * 2f)
        val topLeft = Offset(pad, pad)

        // Upper-left cream/green interlocking arc
        drawArc(
            color = primaryColor,
            startAngle = 155f,
            sweepAngle = 155f,
            useCenter = false,
            topLeft = topLeft,
            size = arcSize,
            style = Stroke(width = stroke, cap = StrokeCap.Round)
        )
        // Lower-right accent orange interlocking arc
        drawArc(
            color = accentColor,
            startAngle = -25f,
            sweepAngle = 155f,
            useCenter = false,
            topLeft = topLeft,
            size = arcSize,
            style = Stroke(width = stroke, cap = StrokeCap.Round)
        )

        // Arrowhead 1 (top-right)
        val r = arcSize.width / 2f
        val cx = this.size.width / 2f
        val cy = this.size.height / 2f
        val tip1 = Offset(cx + r * 0.72f, cy - r * 0.62f)
        drawLine(primaryColor, tip1, Offset(tip1.x - stroke * 1.4f, tip1.y - stroke * 0.15f), strokeWidth = stroke * 0.85f, cap = StrokeCap.Round)
        drawLine(primaryColor, tip1, Offset(tip1.x - stroke * 0.25f, tip1.y - stroke * 1.35f), strokeWidth = stroke * 0.85f, cap = StrokeCap.Round)

        // Arrowhead 2 (bottom-left)
        val tip2 = Offset(cx - r * 0.72f, cy + r * 0.62f)
        drawLine(accentColor, tip2, Offset(tip2.x + stroke * 1.4f, tip2.y + stroke * 0.15f), strokeWidth = stroke * 0.85f, cap = StrokeCap.Round)
        drawLine(accentColor, tip2, Offset(tip2.x + stroke * 0.25f, tip2.y + stroke * 1.35f), strokeWidth = stroke * 0.85f, cap = StrokeCap.Round)
    }
}

@Composable
fun SwaplyListingImage(
    imageKey: String,
    photoUris: List<String>,
    contentDescription: String,
    modifier: Modifier = Modifier
) {
    val firstUri = photoUris.firstOrNull { it.isNotBlank() }
    if (firstUri != null) {
        AsyncImage(
            model = firstUri,
            contentDescription = contentDescription,
            modifier = modifier,
            contentScale = ContentScale.Crop,
            error = painterResource(id = SampleMarketplaceData.drawableForKey(imageKey))
        )
    } else {
        androidx.compose.foundation.Image(
            painter = painterResource(id = SampleMarketplaceData.drawableForKey(imageKey)),
            contentDescription = contentDescription,
            modifier = modifier,
            contentScale = ContentScale.Crop
        )
    }
}

@Composable
fun MemberAvatar(
    name: String,
    photoUri: String = "",
    size: Dp = 44.dp,
    verified: Boolean = false
) {
    val initial = name.trim().firstOrNull()?.uppercaseChar()?.toString() ?: "S"
    Box(modifier = Modifier.size(size)) {
        if (photoUri.isNotBlank()) {
            AsyncImage(
                model = photoUri,
                contentDescription = "$name profile picture",
                modifier = Modifier
                    .fillMaxSize()
                    .clip(CircleShape)
                    .border(1.5.dp, MaterialTheme.colorScheme.outlineVariant, CircleShape),
                contentScale = ContentScale.Crop
            )
        } else {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .clip(CircleShape)
                    .background(MaterialTheme.colorScheme.primaryContainer)
                    .border(1.5.dp, MaterialTheme.colorScheme.secondary, CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = initial,
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onPrimaryContainer,
                    fontWeight = FontWeight.Bold
                )
            }
        }
        if (verified) {
            Icon(
                imageVector = Icons.Filled.Verified,
                contentDescription = "Verified account",
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .size((size.value * 0.36f).dp)
                    .clip(CircleShape)
                    .background(MaterialTheme.colorScheme.surface)
                    .padding(1.dp)
            )
        }
    }
}

@Composable
fun ExchangeStatusBadge(status: ExchangeStatus, modifier: Modifier = Modifier) {
    val (bg, fg) = when (status) {
        ExchangeStatus.PENDING -> AccentOrangeSoft to MaterialTheme.colorScheme.onTertiaryContainer
        ExchangeStatus.ACCEPTED -> SuccessContainer to SuccessGreen
        ExchangeStatus.COUNTER_OFFER_RECEIVED -> MaterialTheme.colorScheme.secondaryContainer to MaterialTheme.colorScheme.onSecondaryContainer
        ExchangeStatus.CONFIRMED -> MaterialTheme.colorScheme.primaryContainer to MaterialTheme.colorScheme.onPrimaryContainer
        ExchangeStatus.COMPLETED -> SuccessContainer to SuccessGreen
        ExchangeStatus.CANCELLED -> ErrorContainer to ErrorRed
    }
    Surface(
        modifier = modifier,
        color = bg,
        shape = RoundedCornerShape(999.dp)
    ) {
        Text(
            text = status.label,
            style = MaterialTheme.typography.labelSmall,
            color = fg,
            fontWeight = FontWeight.SemiBold,
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
        )
    }
}

@Composable
fun SafetyReminderBanner(
    modifier: Modifier = Modifier,
    compact: Boolean = false
) {
    Surface(
        modifier = modifier.fillMaxWidth(),
        color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.55f),
        shape = MaterialTheme.shapes.medium
    ) {
        Row(
            modifier = Modifier.padding(if (compact) 12.dp else 14.dp),
            verticalAlignment = Alignment.Top,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Icon(
                imageVector = Icons.Filled.Shield,
                contentDescription = "Trust and safety tip",
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(20.dp)
            )
            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(
                    text = "Safe, Money-Free Exchange",
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.onPrimaryContainer
                )
                Text(
                    text = stringResource(R.string.safety_reminder),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.9f),
                    maxLines = if (compact) 2 else 4,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

@Composable
fun ZeroMoneyPill(modifier: Modifier = Modifier) {
    Surface(
        modifier = modifier,
        color = MaterialTheme.colorScheme.tertiaryContainer,
        shape = RoundedCornerShape(999.dp)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(5.dp)
        ) {
            Icon(
                imageVector = Icons.Filled.SwapHoriz,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onTertiaryContainer,
                modifier = Modifier.size(15.dp)
            )
            Text(
                text = "100% Barter • Zero Money",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onTertiaryContainer,
                fontWeight = FontWeight.SemiBold
            )
        }
    }
}

@Composable
fun RatingSummaryRow(
    ratingAvg: Double,
    reviewCount: Long,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier,
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        Icon(
            imageVector = Icons.Filled.Star,
            contentDescription = "Rating",
            tint = MaterialTheme.colorScheme.tertiary,
            modifier = Modifier.size(16.dp)
        )
        Text(
            text = String.format(java.util.Locale.ENGLISH, "%.1f", ratingAvg),
            style = MaterialTheme.typography.labelMedium,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onSurface
        )
        Text(
            text = "($reviewCount reviews)",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

@Composable
fun VerifiedEmailBadge(modifier: Modifier = Modifier) {
    Surface(
        modifier = modifier,
        color = SuccessContainer,
        shape = RoundedCornerShape(999.dp)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Icon(
                imageVector = Icons.Filled.CheckCircle,
                contentDescription = "Verified email",
                tint = SuccessGreen,
                modifier = Modifier.size(13.dp)
            )
            Text(
                text = "Verified Email",
                style = MaterialTheme.typography.labelSmall,
                color = SuccessGreen,
                fontWeight = FontWeight.SemiBold
            )
        }
    }
}
