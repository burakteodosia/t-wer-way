package com.cogqisi0.camnik.core.ui

import androidx.compose.foundation.Image
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource

@Composable
fun SectionSprite(
    blueprintId: Int,
    modifier: Modifier = Modifier,
    description: String? = null
) {
    Image(
        painter = painterResource(blueprintDrawable(blueprintId)),
        contentDescription = description,
        contentScale = ContentScale.Fit,
        modifier = modifier
    )
}
