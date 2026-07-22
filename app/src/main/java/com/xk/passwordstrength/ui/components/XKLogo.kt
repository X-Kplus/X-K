package com.xk.passwordstrength.ui.components

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import com.xk.passwordstrength.R

/**
 * The X-K brand logo displayed in the specified [size]. Used on splash, home header,
 * settings, and about screens.
 */
@Composable
fun XKLogo(
    modifier: Modifier = Modifier,
    size: androidx.compose.ui.unit.Dp = 48.dp
) {
    Image(
        painter = painterResource(id = R.drawable.ic_xk_logo),
        contentDescription = null,
        modifier = modifier.size(size)
    )
}
