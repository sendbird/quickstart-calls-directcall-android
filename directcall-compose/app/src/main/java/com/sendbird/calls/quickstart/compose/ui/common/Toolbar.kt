package com.sendbird.calls.quickstart.compose.ui.common

import androidx.annotation.DrawableRes
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.zIndex
import com.sendbird.calls.quickstart.compose.ui.theme.TextPrimary

/**
 * The white toolbar of the sample screens (an AppCompat `Toolbar` with a 3dp elevation in directcall-kotlin).
 * Shows [title], or [content] instead of a title, and an optional navigation icon such as a close button.
 */
@Composable
fun SampleToolbar(
    modifier: Modifier = Modifier,
    title: String? = null,
    @DrawableRes navigationIcon: Int? = null,
    navigationContentDescription: String? = null,
    onNavigationClick: () -> Unit = {},
    content: @Composable RowScope.() -> Unit = {},
) {
    Box(
        modifier
            .zIndex(1f) // Draw the shadow over the content below.
            .shadow(3.dp)
            .background(Color.White)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(56.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            if (navigationIcon != null) {
                Box(
                    modifier = Modifier
                        .size(56.dp)
                        .clickable(onClick = onNavigationClick),
                    contentAlignment = Alignment.Center,
                ) {
                    Image(painterResource(navigationIcon), contentDescription = navigationContentDescription)
                }
            }
            if (title != null) {
                Text(
                    text = title,
                    color = TextPrimary,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold,
                    // 16dp from the edge, or 72dp with a navigation icon, as in an AppCompat Toolbar.
                    modifier = Modifier.padding(start = 16.dp),
                )
            }
            content()
        }
    }
}
