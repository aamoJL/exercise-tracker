package com.aamo.utility.components.containers

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color

@Composable
fun LoadingScreen(
  loading: Boolean,
  modifier: Modifier = Modifier,
  indicatorAlignment: Alignment = Alignment.Center,
  content: @Composable () -> Unit = {}
) {
  if (loading) {
    Box(
      contentAlignment = indicatorAlignment,
      modifier = modifier
        .fillMaxSize()
        .background(color = Color.Transparent)
    ) {
      CircularProgressIndicator()
    }
  }
  else {
    content()
  }
}

@Composable
fun <T> LoadingScreen(
  model: T?,
  modifier: Modifier = Modifier,
  indicatorAlignment: Alignment = Alignment.Center,
  content: @Composable (T) -> Unit = {}
) {
  if (model == null) {
    Box(
      contentAlignment = indicatorAlignment,
      modifier = modifier
        .fillMaxSize()
        .background(color = Color.Transparent)
    ) {
      CircularProgressIndicator()
    }
  }
  else {
    content(model)
  }
}