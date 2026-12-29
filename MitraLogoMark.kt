package com.example.ui.components

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.R

/**
 * Crisp Mitra (मित्र) brand logo mark matching the attached screenshots:
 * handshake inside a navy blue house roof with golden 4-pane window on pure white.
 */
@Composable
fun MitraLogoMark(
    modifier: Modifier = Modifier,
    size: Dp = 44.dp,
    badgeColor: Color = Color.Transparent,
    roofColor: Color = MaterialTheme.colorScheme.primary,
    handshakeColor: Color = MaterialTheme.colorScheme.tertiary
) {
    // Keep unused color parameters for binary/source compatibility with callers
    val _compat = roofColor to handshakeColor
    Box(
        modifier = modifier
            .size(size)
            .clip(RoundedCornerShape(size * 0.22f))
            .background(badgeColor),
        contentAlignment = Alignment.Center
    ) {
        Image(
            painter = painterResource(id = R.drawable.img_mitra_logo),
            contentDescription = "Mitra logo: handshake inside a house roof",
            contentScale = ContentScale.Fit,
            modifier = Modifier.fillMaxSize()
        )
    }
}
