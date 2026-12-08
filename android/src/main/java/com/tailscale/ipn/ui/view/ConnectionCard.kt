// Copyright (c) Tailscale Inc & AUTHORS
// SPDX-License-Identifier: BSD-3-Clause

package com.tailscale.ipn.ui.view

import com.tailscale.ipn.ui.util.NamePrivacy
import com.tailscale.ipn.ui.theme.on
import com.tailscale.ipn.ui.theme.CardStyle
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.graphics.Brush
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Button
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.border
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

private val ConnectedGreen = Color(0xFF6FF0B5)
private val OnConnectedGreen = Color(0xFF06342A)

/** The main screen's connection area, drawn in the style chosen in settings. */
@Composable
fun ConnectionCard(
    style: CardStyle,
    state: String,
    tailnet: String?,
    isOn: Boolean,
    enabled: Boolean,
    address: String?,
    deviceName: String?,
    onlineCount: Int,
    deviceCount: Int,
    onToggle: (Boolean) -> Unit,
    healthIcon: @Composable () -> Unit,
    account: @Composable () -> Unit,
) {
  when (style) {
    CardStyle.STRIP ->
        StripCard(state, tailnet, isOn, enabled, address, onToggle, healthIcon, account)
    CardStyle.PASS ->
        PassCard(
            state,
            tailnet,
            isOn,
            enabled,
            address,
            deviceName,
            onlineCount,
            deviceCount,
            onToggle,
            healthIcon,
            account,
        )
    CardStyle.CLASSIC ->
        ClassicCard(state, tailnet, isOn, enabled, address, onToggle, healthIcon, account)
  }
}

/** Compact card: power button, state and account in one line, address underneath. */
@Composable
private fun StripCard(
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
  val primary = MaterialTheme.colorScheme.primary

  Column(
      modifier =
          Modifier.fillMaxWidth()
              .padding(horizontal = 16.dp, vertical = 8.dp)
              .clip(MaterialTheme.shapes.extraLarge)
              .background(MaterialTheme.colorScheme.surface)
              .border(1.dp, primary.copy(alpha = 0.45f), MaterialTheme.shapes.extraLarge)
  ) {
    Row(
        modifier = Modifier.padding(16.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(14.dp),
    ) {
      Box(
          modifier =
              Modifier.size(56.dp)
                  .alpha(if (enabled) 1f else 0.5f)
                  .clip(MaterialTheme.shapes.large)
                  .background(if (isOn) primary else MaterialTheme.colorScheme.outline)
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
            tint = Color.White,
            modifier = Modifier.size(28.dp),
        )
      }
      Column(modifier = Modifier.weight(1f)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
          Box(
              Modifier.size(10.dp)
                  .background(
                      if (isOn) MaterialTheme.colorScheme.on else MaterialTheme.colorScheme.outline,
                      CircleShape,
                  )
          )
          Spacer(Modifier.width(8.dp))
          Text(
              text = state,
              style = MaterialTheme.typography.titleLarge,
              fontWeight = FontWeight.Bold,
              color = MaterialTheme.colorScheme.onSurface,
          )
          healthIcon()
        }
        Text(
            text = tailnet ?: stringResource(R.string.app_name),
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
      }
      account()
    }
    address?.let {
      Row(
          modifier =
              Modifier.fillMaxWidth()
                  .background(primary.copy(alpha = 0.18f))
                  .clickable { clipboard.setText(AnnotatedString(it)) }
                  .padding(horizontal = 16.dp, vertical = 12.dp),
          verticalAlignment = Alignment.CenterVertically,
      ) {
        Text(
            text = NamePrivacy.address(it),
            color = MaterialTheme.colorScheme.onSurface,
            fontFamily = FontFamily.Monospace,
            modifier = Modifier.weight(1f),
        )
        Text(
            text = stringResource(R.string.copy),
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            style = MaterialTheme.typography.labelMedium,
        )
      }
    }
  }
}

/** Network identity card with a large address and a wide connect button below. */
@Composable
private fun PassCard(
    state: String,
    tailnet: String?,
    isOn: Boolean,
    enabled: Boolean,
    address: String?,
    deviceName: String?,
    onlineCount: Int,
    deviceCount: Int,
    onToggle: (Boolean) -> Unit,
    healthIcon: @Composable () -> Unit,
    account: @Composable () -> Unit,
) {
  val clipboard = LocalClipboardManager.current
  val primary = MaterialTheme.colorScheme.primary
  val start = if (isOn) primary else Color(0xFF55575F)
  val soft = Color.White.copy(alpha = 0.75f)

  Column(modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 8.dp)) {
    Column(
        modifier =
            Modifier.fillMaxWidth()
                .clip(MaterialTheme.shapes.extraLarge)
                .background(
                    Brush.linearGradient(listOf(start, lerp(start, Color(0xFF0B0E14), 0.65f)))
                )
                .padding(20.dp)
    ) {
      Row(verticalAlignment = Alignment.CenterVertically) {
        Row(
            modifier =
                Modifier.clip(CircleShape)
                    .background(Color.Black.copy(alpha = 0.3f))
                    .padding(horizontal = 12.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
          Box(Modifier.size(8.dp).background(if (isOn) ConnectedGreen else soft, CircleShape))
          Spacer(Modifier.width(8.dp))
          Text(text = state, color = Color.White, style = MaterialTheme.typography.labelLarge)
        }
        healthIcon()
        Spacer(Modifier.weight(1f))
        account()
      }
      address?.let {
        Spacer(Modifier.size(16.dp))
        Column(
            modifier = Modifier.fillMaxWidth().clickable { clipboard.setText(AnnotatedString(it)) }
        ) {
          Text(
              text = stringResource(R.string.this_device_address),
              color = soft,
              style = MaterialTheme.typography.bodySmall,
          )
          Text(
              text = NamePrivacy.address(it),
              color = Color.White,
              fontFamily = FontFamily.Monospace,
              fontWeight = FontWeight.Bold,
              style = MaterialTheme.typography.headlineMedium,
          )
          Text(
              text = stringResource(R.string.copy),
              color = soft,
              style = MaterialTheme.typography.labelMedium,
          )
        }
      }
      Spacer(Modifier.size(16.dp))
      Row(verticalAlignment = Alignment.Bottom) {
        Column(modifier = Modifier.weight(1f)) {
          deviceName?.let {
            Text(text = it, color = Color.White, fontWeight = FontWeight.Bold, maxLines = 1)
          }
          Text(
              text = tailnet ?: stringResource(R.string.app_name),
              color = soft,
              style = MaterialTheme.typography.bodySmall,
              maxLines = 1,
              overflow = TextOverflow.Ellipsis,
          )
        }
        if (address != null) {
          Text(
              text = stringResource(R.string.devices_online_count, onlineCount, deviceCount),
              color = soft,
              style = MaterialTheme.typography.bodySmall,
          )
        }
      }
    }
    Spacer(Modifier.size(8.dp))
    Button(
        onClick = { onToggle(!isOn) },
        enabled = enabled,
        modifier = Modifier.fillMaxWidth().heightIn(min = 52.dp),
        shape = MaterialTheme.shapes.large,
        colors =
            ButtonDefaults.buttonColors(
                containerColor = if (isOn) MaterialTheme.colorScheme.surface else ConnectedGreen,
                contentColor =
                    if (isOn) MaterialTheme.colorScheme.onSurface else OnConnectedGreen,
            ),
    ) {
      Icon(
          painter = painterResource(R.drawable.power),
          contentDescription = null,
          modifier = Modifier.size(20.dp),
      )
      Spacer(Modifier.width(8.dp))
      Text(
          text = stringResource(if (isOn) R.string.disconnect else R.string.connect),
          fontWeight = FontWeight.Bold,
      )
    }
  }
}

/** The large colored card with a round power button. */
@Composable
private fun ClassicCard(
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
                  .background(if (isOn) ConnectedGreen else Color.White.copy(alpha = 0.18f))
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
            tint = if (isOn) OnConnectedGreen else Color.White,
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
            text = NamePrivacy.address(it),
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
