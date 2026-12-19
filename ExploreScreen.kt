package com.nebulix.app.ui.explore

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.nebulix.app.domain.model.Categories
import com.nebulix.app.domain.model.WallCategory
import com.nebulix.app.ui.components.GradientTitle
import com.nebulix.app.ui.components.categoryBrush
import com.nebulix.app.ui.components.glowBorder

@Composable
fun ExploreScreen(onCategory: (WallCategory) -> Unit) {
    Column(Modifier.fillMaxSize().statusBarsPadding()) {
        GradientTitle("EXPLORE", Modifier.padding(16.dp))
        LazyVerticalGrid(
            columns = GridCells.Fixed(2),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, bottom = 24.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
            modifier = Modifier.fillMaxSize()
        ) {
            itemsIndexed(Categories.all) { i, cat ->
                val shape = RoundedCornerShape(20.dp)
                Box(
                    Modifier.aspectRatio(1.6f).clip(shape).background(categoryBrush(i)).glowBorder(shape)
                        .clickable { onCategory(cat) },
                    contentAlignment = Alignment.Center
                ) {
                    Text(cat.name, color = Color.White, fontWeight = FontWeight.Bold, textAlign = TextAlign.Center, modifier = Modifier.padding(8.dp))
                }
            }
        }
    }
}
