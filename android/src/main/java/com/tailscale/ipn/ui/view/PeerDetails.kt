// Copyright (c) Tailscale Inc & AUTHORS
// SPDX-License-Identifier: BSD-3-Clause

package com.tailscale.ipn.ui.view

import com.tailscale.ipn.ui.util.NamePrivacy
import com.tailscale.ipn.ui.util.DisplayAddress
import com.tailscale.ipn.ui.components.TextBadge
import com.tailscale.ipn.ui.components.SectionTitle
import com.tailscale.ipn.ui.components.IconBadge
import com.tailscale.ipn.ui.components.CardGroup
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.draw.clip
import androidx.compose.material3.FilledTonalButton
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.Spacer
import androidx.annotation.DrawableRes
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.focusable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.ListItem
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.tailscale.ipn.R
import com.tailscale.ipn.ui.components.Header
import com.tailscale.ipn.ui.dataSource.PeerDetailsDataSource
import com.tailscale.ipn.ui.model.Netmap
import com.tailscale.ipn.ui.model.Tailcfg
import com.tailscale.ipn.ui.theme.AppTheme
import com.tailscale.ipn.ui.theme.listItem
import com.tailscale.ipn.ui.theme.short
import com.tailscale.ipn.ui.util.AndroidTVUtil.isAndroidTV
import com.tailscale.ipn.ui.util.Lists
import com.tailscale.ipn.ui.viewModel.PeerDetailsViewModel
import com.tailscale.ipn.ui.viewModel.PeerDetailsViewModelFactory
import com.tailscale.ipn.ui.viewModel.PingViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PeerDetailsView(
    onNavigateBack: () -> Unit,
    nodeId: String,
    dataSource: PeerDetailsDataSource,
    pingViewModel: PingViewModel = viewModel(),
) {
  val factory =
      remember(dataSource) { PeerDetailsViewModelFactory(nodeId, pingViewModel, dataSource) }
  val peerDetailsViewModel: PeerDetailsViewModel = viewModel(factory = factory)

  val isPinging by peerDetailsViewModel.isPinging.collectAsStateWithLifecycle()
  val favorites by peerDetailsViewModel.favorites.collectAsStateWithLifecycle()
  val isWriting by peerDetailsViewModel.isWritingFavorites.collectAsStateWithLifecycle()
  val netmap by peerDetailsViewModel.netmap.collectAsStateWithLifecycle()
  val node by peerDetailsViewModel.node.collectAsStateWithLifecycle()

  val currentNetmap = netmap ?: return
  val currentNode = node ?: return

  val isPinned = favorites?.isFavoriteDevice(currentNode.StableID) == true

  PeerDetailsScreen(
      state =
          PeerDetailsUIState(
              node = currentNode,
              netmap = currentNetmap,
              isWriting = isWriting,
              isPinned = isPinned,
          ),
      startPing = { peerDetailsViewModel.startPing() },
      togglePin = { peerDetailsViewModel.togglePin() },
      onBack = onNavigateBack,
      isTv = isAndroidTV(),
  )

  if (isPinging) {
    ModalBottomSheet(
        onDismissRequest = { peerDetailsViewModel.onPingDismissal() },
        sheetState =
            rememberModalBottomSheetState(
                skipPartiallyExpanded = true,
            ),
    ) {
      PingView(model = peerDetailsViewModel.pingViewModel)
    }
  }
}

@Composable
private fun AddressRow(display: DisplayAddress, isTv: Boolean) {
  val localClipboardManager = LocalClipboardManager.current

  // Android TV doesn't have a clipboard, nor any way to use the values, so visible only.
  val modifier =
      if (isTv) {
        Modifier.focusable(false)
      } else {
        Modifier.clickable { localClipboardManager.setText(AnnotatedString(display.address)) }
      }

  ListItem(
      modifier = modifier,
      colors = MaterialTheme.colorScheme.listItem,
      leadingContent = {
        when (display.type) {
          DisplayAddress.addrType.V4 -> TextBadge("v4")
          DisplayAddress.addrType.V6 -> TextBadge("v6")
          DisplayAddress.addrType.MagicDNS -> IconBadge(R.drawable.globe)
        }
      },
      overlineContent = { Text(text = display.typeString) },
      headlineContent = { Text(text = NamePrivacy.address(display.address)) },
      trailingContent = {
        // TODO: there is some overlap with other uses of clipboard, DRY
        if (!isTv) {
          Icon(
              painter = painterResource(id = R.drawable.clipboard),
              contentDescription = stringResource(R.string.copy),
          )
        }
      },
  )
}

@Composable
private fun ValueRow(title: String, value: String) {
  ListItem(
      colors = MaterialTheme.colorScheme.listItem,
      leadingContent = { IconBadge(R.drawable.info) },
      headlineContent = { Text(text = title) },
      supportingContent = { Text(text = value) },
  )
}

/** Name, connection state and the two main actions for the device. */
@Composable
private fun DeviceCard(state: PeerDetailsUIState, startPing: () -> Unit, togglePin: () -> Unit) {
  val isAndroid = state.node.Hostinfo.OS.equals("android", ignoreCase = true)
  val statusColor = state.node.connectedColor(state.netmap)

  Column(
      modifier =
          Modifier.fillMaxWidth()
              .padding(horizontal = 16.dp, vertical = 8.dp)
              .clip(MaterialTheme.shapes.extraLarge)
              .background(MaterialTheme.colorScheme.surface)
              .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.14f))
              .padding(16.dp),
      verticalArrangement = Arrangement.spacedBy(16.dp),
  ) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(14.dp),
    ) {
      Box(
          modifier =
              Modifier.size(64.dp)
                  .clip(MaterialTheme.shapes.large)
                  .background(MaterialTheme.colorScheme.primary),
          contentAlignment = Alignment.Center,
      ) {
        Icon(
            painter =
                painterResource(if (isAndroid) R.drawable.android else R.drawable.computer),
            contentDescription = null,
            tint = MaterialTheme.colorScheme.onPrimary,
            modifier = Modifier.size(32.dp),
        )
      }
      Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
        Text(
            text = NamePrivacy.device(state.node.displayName),
            style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onSurface,
        )
        Row(
            modifier =
                Modifier.clip(CircleShape)
                    .background(statusColor.copy(alpha = 0.18f))
                    .padding(horizontal = 12.dp, vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
          Box(Modifier.size(8.dp).background(statusColor, CircleShape))
          Text(
              text = stringResource(id = state.node.connectedStrRes(state.netmap)),
              style = MaterialTheme.typography.labelLarge,
              color = MaterialTheme.colorScheme.onSurface,
          )
        }
      }
    }
    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
      ActionButton(
          icon = R.drawable.sensors_24,
          label = stringResource(R.string.ping),
          modifier = Modifier.weight(1f),
          onClick = startPing,
      )
      ActionButton(
          icon = if (state.isPinned) R.drawable.unpin_24 else R.drawable.pin_24,
          label = stringResource(if (state.isPinned) R.string.unpin_short else R.string.pin_short),
          modifier = Modifier.weight(1f),
          enabled = !state.isWriting,
          onClick = togglePin,
      )
    }
  }
}

@Composable
private fun ActionButton(
    @DrawableRes icon: Int,
    label: String,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    onClick: () -> Unit,
) {
  FilledTonalButton(
      onClick = onClick,
      enabled = enabled,
      modifier = modifier.heightIn(min = 48.dp),
      shape = MaterialTheme.shapes.large,
  ) {
    Icon(painterResource(icon), contentDescription = null, modifier = Modifier.size(20.dp))
    Spacer(Modifier.width(8.dp))
    Text(label, fontWeight = FontWeight.Bold)
  }
}

private data class PeerDetailsUIState(
    val node: Tailcfg.Node,
    val netmap: Netmap.NetworkMap,
    val isWriting: Boolean,
    val isPinned: Boolean,
)

@Composable
private fun PeerDetailsScreen(
    state: PeerDetailsUIState,
    startPing: () -> Unit,
    togglePin: () -> Unit,
    onBack: () -> Unit,
    isTv: Boolean,
) {
  Scaffold(
      topBar = {
        if (!isTv) {
          Header(
              titleRes = R.string.device_details_title,
              onBack = onBack,
              isTv = false,
              actions = { PrivacyButton() },
          )
        } else Header(
            title = {
              Column {
                Text(
                    text = NamePrivacy.device(state.node.displayName),
                    style = MaterialTheme.typography.titleMedium.short,
                    color = MaterialTheme.colorScheme.onSurface,
                )
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                  Box(
                      modifier =
                          Modifier.size(8.dp)
                              .background(
                                  color = state.node.connectedColor(state.netmap),
                                  shape = RoundedCornerShape(percent = 50),
                              )
                  )

                  Text(
                      text = stringResource(id = state.node.connectedStrRes(state.netmap)),
                      style = MaterialTheme.typography.bodyMedium.short,
                      color = MaterialTheme.colorScheme.onSurfaceVariant,
                  )
                }
              }
            },
            isTv = isTv,
            actions = {
              IconButton(onClick = startPing) {
                Icon(
                    painter = painterResource(R.drawable.sensors_24),
                    contentDescription = "Ping device",
                )
              }

              IconButton(enabled = !state.isWriting, onClick = togglePin) {
                Icon(
                    painterResource(if (state.isPinned) R.drawable.unpin_24 else R.drawable.pin_24),
                    contentDescription =
                        stringResource(
                            if (state.isPinned) R.string.unpin_device else R.string.pin_device
                        ),
                )
              }
            },
            onBack = onBack,
        )
      },
  ) { innerPadding ->
    LazyColumn(
        modifier = Modifier.padding(innerPadding),
    ) {
      if (!isTv) {
        item(key = "device") { DeviceCard(state, startPing, togglePin) }
      }

      item(key = "tailscaleAddresses") {
        SectionTitle(stringResource(R.string.tailscale_addresses))
        CardGroup {
          state.node.displayAddresses.forEachIndexed { index, display ->
            if (index > 0) Lists.ItemDivider()
            AddressRow(display = display, isTv = isTv)
          }
        }
      }

      item(key = "info") {
        SectionTitle(stringResource(R.string.section_details))
        CardGroup {
          state.node.info.forEachIndexed { index, info ->
            if (index > 0) Lists.ItemDivider()
            ValueRow(title = stringResource(id = info.titleRes), value = info.value.getString())
          }
        }
        Spacer(Modifier.height(16.dp))
      }
    }
  }
}

@Preview(showSystemUi = true)
@Composable
private fun PeerDetailsPreview() {
  AppTheme {
    PeerDetailsScreen(
        state =
            PeerDetailsUIState(
                node =
                    Tailcfg.Node(
                        ComputedName = "My node",
                        Addresses = listOf("100.100.100.100", "::1"),
                        Hostinfo = Tailcfg.Hostinfo(OS = "Android"),
                        Name = "node.taiilscale.ts.net",
                    ),
                netmap =
                    Netmap.NetworkMap(
                        SelfNode = Tailcfg.Node(),
                        Domain = "tailscale.com",
                        TKAEnabled = false,
                        UserProfiles = emptyMap(),
                    ),
                isWriting = false,
                isPinned = true,
            ),
        startPing = {},
        togglePin = {},
        onBack = {},
        isTv = false,
    )
  }
}
