package com.rupeedukaan.app.ui.components

import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.rupeedukaan.app.model.CurrencyItem

@Composable
fun IndianCurrencyToken(
    currency: CurrencyItem,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (isPressed) 0.88f else 1f,
        animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy),
        label = "currency_bounce"
    )

    if (currency.isNote) {
        IndianBanknote(
            value = currency.value,
            modifier = modifier
                .scale(scale)
                .clickable(interactionSource = interactionSource, indication = null, onClick = onClick)
        )
    } else {
        IndianCoin(
            value = currency.value,
            modifier = modifier
                .scale(scale)
                .clickable(interactionSource = interactionSource, indication = null, onClick = onClick)
        )
    }
}

@Composable
private fun IndianCoin(value: Int, modifier: Modifier = Modifier) {
    val (diameter, gradientColors, borderColor, textColor) = when (value) {
        1 -> Quadruple(56.dp, listOf(Color(0xFFF5F5F5), Color(0xFFBDBDBD)), Color(0xFF757575), Color(0xFF212121))
        2 -> Quadruple(60.dp, listOf(Color(0xFFECEFF1), Color(0xFF90A4AE)), Color(0xFF546E7A), Color(0xFF102027))
        else -> Quadruple(66.dp, listOf(Color(0xFFFFE082), Color(0xFFFFB300)), Color(0xFFE65100), Color(0xFF3E2723))
    }

    Box(
        contentAlignment = Alignment.Center,
        modifier = modifier
            .size(diameter)
            .shadow(4.dp, CircleShape)
            .clip(CircleShape)
            .background(Brush.radialGradient(gradientColors))
            .border(2.5.dp, borderColor, CircleShape)
    ) {
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier
                .size(diameter - 10.dp)
                .border(1.dp, borderColor.copy(alpha = 0.5f), CircleShape)
        ) {
            Text(
                text = "₹$value",
                fontSize = if (value == 5) 20.sp else 18.sp,
                fontWeight = FontWeight.ExtraBold,
                color = textColor
            )
        }
    }
}

@Composable
private fun IndianBanknote(value: Int, modifier: Modifier = Modifier) {
    val (bgColors, borderColor, accentColor) = if (value == 20) {
        Triple(listOf(Color(0xFFE6EE9C), Color(0xFFC0CA33)), Color(0xFF827717), Color(0xFF33691E))
    } else {
        Triple(listOf(Color(0xFFD7CCC8), Color(0xFFA1887F)), Color(0xFF5D4037), Color(0xFF3E2723))
    }

    Box(
        modifier = modifier
            .width(104.dp)
            .height(58.dp)
            .shadow(4.dp, RoundedCornerShape(10.dp))
            .clip(RoundedCornerShape(10.dp))
            .background(Brush.horizontalGradient(bgColors))
            .border(2.dp, borderColor, RoundedCornerShape(10.dp))
            .padding(horizontal = 8.dp, vertical = 4.dp)
    ) {
        Row(
            modifier = Modifier.matchParentSize(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Text("भारतीय रिजर्व बैंक", fontSize = 6.sp, color = accentColor, fontWeight = FontWeight.Bold)
                Text("₹$value", fontSize = 22.sp, fontWeight = FontWeight.ExtraBold, color = accentColor)
            }
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .size(30.dp)
                    .clip(CircleShape)
                    .background(Color.White.copy(alpha = 0.55f))
                    .border(1.dp, borderColor, CircleShape)
            ) {
                Text("₹", fontSize = 15.sp, fontWeight = FontWeight.Bold, color = accentColor)
            }
        }
    }
}

private data class Quadruple<A, B, C, D>(val first: A, val second: B, val third: C, val fourth: D)

