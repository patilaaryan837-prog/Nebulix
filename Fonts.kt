package com.nebulix.app.ui.theme

import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily

/** Uses res/font/<name>.ttf if you added it, otherwise the fallback system font. */
@Composable
fun brandFont(name: String, fallback: FontFamily): FontFamily {
    val ctx = LocalContext.current
    return remember(name) {
        val id = ctx.resources.getIdentifier(name, "font", ctx.packageName)
        if (id != 0) FontFamily(Font(id)) else fallback
    }
}
