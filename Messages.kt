package com.nebulix.app.ui.components

import android.widget.Toast
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.platform.LocalContext
import kotlinx.coroutines.flow.Flow

@Composable
fun CollectMessages(flow: Flow<String>) {
    val ctx = LocalContext.current
    LaunchedEffect(flow) { flow.collect { Toast.makeText(ctx, it, Toast.LENGTH_LONG).show() } }
}
