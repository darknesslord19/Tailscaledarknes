// Copyright (c) Tailscale Inc & AUTHORS
// SPDX-License-Identifier: BSD-3-Clause

package com.tailscale.ipn.ui.view

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.KeyboardArrowUp
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.tailscale.ipn.R
import com.tailscale.ipn.ui.Links

/** Section title with star, show/hide and clean-up controls. */
@Composable
fun DeviceSectionHeader(
    title: String,
    count: Int,
    starred: Boolean,
    collapsed: Boolean,
    onToggleStar: () -> Unit,
    onToggleCollapsed: () -> Unit,
    offlineCount: Int,
    onHideOffline: () -> Unit,
) {
  var menuOpen by remember { mutableStateOf(false) }
  val uriHandler = LocalUriHandler.current

  Row(
      modifier =
          Modifier.fillMaxWidth()
              .background(MaterialTheme.colorScheme.background)
              .clickable(onClick = onToggleCollapsed)
              .padding(start = 16.dp, end = 4.dp),
      verticalAlignment = Alignment.CenterVertically,
  ) {
    Text(
        text = "$title ($count)",
        style = MaterialTheme.typography.titleMedium,
        fontWeight = FontWeight.SemiBold,
        modifier = Modifier.weight(1f),
    )
    IconButton(onClick = onToggleStar) {
      Icon(
          Icons.Filled.Star,
          contentDescription =
              stringResource(if (starred) R.string.unstar_section else R.string.star_section),
          tint = if (starred) Color(0xFFFFC107) else MaterialTheme.colorScheme.outline,
      )
    }
    IconButton(onClick = onToggleCollapsed) {
      Icon(
          if (collapsed) Icons.Filled.KeyboardArrowDown else Icons.Filled.KeyboardArrowUp,
          contentDescription =
              stringResource(if (collapsed) R.string.show_section else R.string.hide_section),
      )
    }
    Box {
      IconButton(onClick = { menuOpen = true }) {
        Icon(Icons.Filled.MoreVert, contentDescription = stringResource(R.string.more_options))
      }
      DropdownMenu(expanded = menuOpen, onDismissRequest = { menuOpen = false }) {
        DropdownMenuItem(
            text = { Text(stringResource(R.string.hide_offline_devices, offlineCount)) },
            enabled = offlineCount > 0,
            onClick = {
              menuOpen = false
              onHideOffline()
            },
        )
        DropdownMenuItem(
            text = { Text(stringResource(R.string.delete_in_admin_console)) },
            onClick = {
              menuOpen = false
              uriHandler.openUri("${Links.ADMIN_URL}/machines")
            },
        )
      }
    }
  }
}
