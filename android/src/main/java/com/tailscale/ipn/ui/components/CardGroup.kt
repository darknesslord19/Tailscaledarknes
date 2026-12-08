// Copyright (c) Tailscale Inc & AUTHORS
// SPDX-License-Identifier: BSD-3-Clause

package com.tailscale.ipn.ui.components

import androidx.compose.ui.res.painterResource
import androidx.compose.ui.Alignment
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.Box
import androidx.annotation.DrawableRes
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.tailscale.ipn.R

/** A rounded card holding a group of list rows. */
@Composable
fun CardGroup(content: @Composable ColumnScope.() -> Unit) {
  Column(
      modifier =
          Modifier.fillMaxWidth()
              .padding(horizontal = 16.dp)
              .clip(MaterialTheme.shapes.large)
              .background(MaterialTheme.colorScheme.surface),
      content = content,
  )
}

@Composable
fun SectionTitle(text: String) {
  Text(
      text = text,
      style = MaterialTheme.typography.titleSmall,
      fontWeight = FontWeight.Bold,
      color = MaterialTheme.colorScheme.onSurfaceVariant,
      modifier = Modifier.padding(start = 20.dp, end = 20.dp, top = 20.dp, bottom = 8.dp),
  )
}

@Composable
fun BottomBar(isHome: Boolean, onHome: () -> Unit, onSettings: () -> Unit) {
  NavigationBar(containerColor = MaterialTheme.colorScheme.surface) {
    NavigationBarItem(
        selected = isHome,
        onClick = { if (!isHome) onHome() },
        icon = { Icon(Icons.Outlined.Home, contentDescription = null) },
        label = { Text(stringResource(R.string.nav_home)) },
    )
    NavigationBarItem(
        selected = !isHome,
        onClick = { if (isHome) onSettings() },
        icon = { Icon(Icons.Outlined.Settings, contentDescription = null) },
        label = { Text(stringResource(R.string.settings_title)) },
    )
  }
}

/** Tinted square that leads a card row, holding an icon. */
@Composable
fun IconBadge(@DrawableRes icon: Int) {
  Badge { Icon(painterResource(icon), contentDescription = null, modifier = Modifier.size(22.dp)) }
}

/** Tinted square that leads a card row, holding a very short label. */
@Composable
fun TextBadge(text: String) {
  Badge { Text(text, fontWeight = FontWeight.Bold) }
}

@Composable
private fun Badge(content: @Composable () -> Unit) {
  Box(
      modifier =
          Modifier.size(42.dp)
              .clip(MaterialTheme.shapes.medium)
              .background(MaterialTheme.colorScheme.primaryContainer),
      contentAlignment = Alignment.Center,
  ) {
    content()
  }
}
