// Copyright (c) Tailscale Inc & AUTHORS
// SPDX-License-Identifier: BSD-3-Clause

package com.tailscale.ipn.ui.components

import com.tailscale.ipn.ui.util.NamePrivacy
import androidx.compose.material3.RadioButton
import androidx.compose.material3.ListItemDefaults
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Check
import androidx.compose.material3.Icon
import androidx.compose.material3.ListItem
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import com.tailscale.ipn.R
import com.tailscale.ipn.ui.model.ExitNode
import com.tailscale.ipn.ui.theme.disabledListItem
import com.tailscale.ipn.ui.theme.listItem
import kotlin.text.ifEmpty

@Composable
fun ListItemExitNode(
    node: ExitNode,
    forcedExitNodeId: String?,
    isRunningExitNode: Boolean,
    setExitNode: (ExitNode) -> Unit,
    radio: Boolean = false,
    subtitle: String? = null,
    leadingContent: (@Composable () -> Unit)? = null,
) {
  val online by node.online.collectAsState()
  val enabled = online && !isRunningExitNode && forcedExitNodeId == null

  Box {
    ListItem(
        modifier = Modifier.clickable(enabled = enabled) { setExitNode(node) },
        colors =
            when {
              radio && node.selected ->
                  ListItemDefaults.colors(
                      containerColor = MaterialTheme.colorScheme.primaryContainer
                  )
              online && !isRunningExitNode -> MaterialTheme.colorScheme.listItem
              else -> MaterialTheme.colorScheme.disabledListItem
            },
        leadingContent = leadingContent,
        headlineContent = {
          // The "None" entry has no id and Mullvad servers are not the user's devices.
          val label =
              if (node.id == null || node.mullvad) node.label else NamePrivacy.device(node.label)
          Text(node.city.ifEmpty { label }, style = MaterialTheme.typography.bodyMedium)
        },
        supportingContent = {
          val text = if (!online) stringResource(R.string.offline) else subtitle
          text?.let { Text(it, style = MaterialTheme.typography.bodySmall) }
        },
        trailingContent = {
          Row {
            if (radio) {
              RadioButton(selected = node.selected, onClick = null, enabled = enabled)
            } else if (node.selected) {
              Icon(Icons.Outlined.Check, null)
            }
          }
        },
    )
  }
}
