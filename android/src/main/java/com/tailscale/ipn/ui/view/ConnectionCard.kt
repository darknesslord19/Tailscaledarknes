// Copyright (c) Tailscale Inc & AUTHORS
// SPDX-License-Identifier: BSD-3-Clause

package com.tailscale.ipn.ui.view

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.tailscale.ipn.R
import com.tailscale.ipn.ui.theme.heroContainer

/** The main screen's connection card: state, power button and this device's address. */
@Composable
fun ConnectionCard(
    state: String,
    tailnet: String?,
    isOn: Boolean,
    enabled: Boolean,
    address: String?,
    onToggle: (Boolean) -> Unit,
    healthIcon: @Composable () -> Unit,
    account: @Composable () -> Unit,
) {
  val clipboard = LocalClipboardManager.current
  val powerLabel = stringResource(if (isOn) R.string.disconnect else R.string.connect)

  Column(
      modifier =
          Modifier.fillMaxWidth()
              .padding(horizontal = 16.dp, vertical = 8.dp)
              .clip(MaterialTheme.shapes.extraLarge)
              .background(MaterialTheme.colorScheme.heroContainer)
              .padding(20.dp)
  ) {
    Row(verticalAlignment = Alignment.CenterVertically) {
      Text(
          text = tailnet ?: stringResource(R.string.app_name),
          color = Color.White.copy(alpha = 0.75f),
          style = MaterialTheme.typography.bodyMedium,
          maxLines = 1,
          overflow = TextOverflow.Ellipsis,
          modifier = Modifier.weight(1f),
      )
      account()
    }
    Spacer(Modifier.size(12.dp))
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
      Row(modifier = Modifier.weight(1f), verticalAlignment = Alignment.CenterVertically) {
        Text(
            text = state,
            color = Color.White,
            style = MaterialTheme.typography.headlineSmall,
            fontWeight = FontWeight.Bold,
        )
        healthIcon()
      }
      Box(
          modifier =
              Modifier.size(72.dp)
                  .alpha(if (enabled) 1f else 0.5f)
                  .clip(CircleShape)
                  .background(if (isOn) Color(0xFF6FF0B5) else Color.White.copy(alpha = 0.18f))
                  .toggleable(
                      value = isOn,
                      enabled = enabled,
                      role = Role.Switch,
                      onValueChange = onToggle,
                  )
                  .semantics { contentDescription = powerLabel },
          contentAlignment = Alignment.Center,
      ) {
        Icon(
            painter = painterResource(R.drawable.power),
            contentDescription = null,
            tint = if (isOn) Color(0xFF06342A) else Color.White,
            modifier = Modifier.size(32.dp),
        )
      }
    }
    address?.let {
      Spacer(Modifier.size(16.dp))
      Row(
          modifier =
              Modifier.fillMaxWidth()
                  .clip(MaterialTheme.shapes.medium)
                  .background(Color.White.copy(alpha = 0.10f))
                  .clickable { clipboard.setText(AnnotatedString(it)) }
                  .padding(horizontal = 16.dp, vertical = 12.dp),
          verticalAlignment = Alignment.CenterVertically,
      ) {
        Text(
            text = it,
            color = Color.White,
            fontFamily = FontFamily.Monospace,
            modifier = Modifier.weight(1f),
        )
        Text(
            text = stringResource(R.string.copy),
            color = Color.White.copy(alpha = 0.75f),
            style = MaterialTheme.typography.labelMedium,
        )
      }
    }
  }
}
