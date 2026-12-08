// Copyright (c) Tailscale Inc & AUTHORS
// SPDX-License-Identifier: BSD-3-Clause
package com.tailscale.ipn.ui.view

import com.tailscale.ipn.ui.util.NamePrivacy
import com.tailscale.ipn.ui.util.NameMode
import com.tailscale.ipn.ui.util.DeviceListStore
import androidx.compose.ui.platform.LocalContext
import androidx.compose.material3.AssistChip
import com.tailscale.ipn.ui.theme.AppearanceStore
import com.tailscale.ipn.ui.components.BottomBar
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.material3.FilterChip
import androidx.compose.foundation.layout.consumeWindowInsets
import android.os.Build
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.focusable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.ArrowDropDown
import androidx.compose.material.icons.outlined.Clear
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material3.Button
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.ListItem
import androidx.compose.material3.ListItemDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.repeatOnLifecycle
import com.tailscale.ipn.App
import com.tailscale.ipn.R
import com.tailscale.ipn.mdm.MDMSettings
import com.tailscale.ipn.mdm.ShowHide
import com.tailscale.ipn.ui.Links
import com.tailscale.ipn.ui.model.Ipn
import com.tailscale.ipn.ui.model.IpnLocal
import com.tailscale.ipn.ui.model.Netmap
import com.tailscale.ipn.ui.model.Permissions
import com.tailscale.ipn.ui.model.Tailcfg
import com.tailscale.ipn.ui.theme.customErrorContainer
import com.tailscale.ipn.ui.theme.disabled
import com.tailscale.ipn.ui.theme.errorButton
import com.tailscale.ipn.ui.theme.errorListItem
import com.tailscale.ipn.ui.theme.exitNodeToggleButton
import com.tailscale.ipn.ui.theme.listItem
import com.tailscale.ipn.ui.theme.minTextSize
import com.tailscale.ipn.ui.theme.primaryListItem
import com.tailscale.ipn.ui.theme.searchBarColors
import com.tailscale.ipn.ui.theme.secondaryButton
import com.tailscale.ipn.ui.theme.short
import com.tailscale.ipn.ui.theme.surfaceContainerListItem
import com.tailscale.ipn.ui.theme.warningButton
import com.tailscale.ipn.ui.theme.warningListItem
import com.tailscale.ipn.ui.util.AndroidTVUtil.isAndroidTV
import com.tailscale.ipn.ui.util.AutoResizingText
import com.tailscale.ipn.ui.util.Lists
import com.tailscale.ipn.ui.util.LoadingIndicator
import com.tailscale.ipn.ui.util.PeerSet
import com.tailscale.ipn.ui.util.PeerSet.Companion.FAVORITES_ID
import com.tailscale.ipn.ui.util.set
import com.tailscale.ipn.ui.viewModel.AppViewModel
import com.tailscale.ipn.ui.viewModel.IpnViewModel.NodeState
import com.tailscale.ipn.ui.viewModel.MainViewModel
import com.tailscale.ipn.util.FeatureFlags
import kotlinx.coroutines.flow.emptyFlow

// Navigation actions for the MainView
data class MainViewNavigation(
    val onNavigateToSettings: () -> Unit,
    val onNavigateToPeerDetails: (Tailcfg.Node) -> Unit,
    val onNavigateToExitNodes: () -> Unit,
    val onNavigateToHealth: () -> Unit,
    val onNavigateToSearch: () -> Unit,
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MainView(
    loginAtUrl: (String) -> Unit,
    navigation: MainViewNavigation,
    viewModel: MainViewModel,
) {
  val currentPingDevice by viewModel.pingViewModel.peer.collectAsState()
  val healthIcon by viewModel.healthIcon.collectAsState()
  NamePrivacy.load(LocalContext.current)

  LoadingIndicator.Wrap {
    Scaffold(
        contentWindowInsets = WindowInsets.statusBars,
        bottomBar = {
          if (!isAndroidTV()) {
            BottomBar(isHome = true, onHome = {}, onSettings = navigation.onNavigateToSettings)
          }
        },
    ) { paddingInsets ->
      Column(
          modifier =
              Modifier.fillMaxWidth().padding(paddingInsets).consumeWindowInsets(paddingInsets),
          verticalArrangement = Arrangement.Center,
      ) {
        val isPrepared by viewModel.isVpnPrepared.collectAsState()
        val isOn by viewModel.vpnToggleState.collectAsState()
        val state by viewModel.ipnState.collectAsState()
        val user by viewModel.loggedInUser.collectAsState()
        val stateVal by viewModel.stateRes.collectAsState(initial = R.string.placeholder)
        val stateStr = stringResource(id = stateVal)
        val netmap by viewModel.netmap.collectAsState()
        val showExitNodePicker by MDMSettings.exitNodesPicker.flow.collectAsState()
        val disableToggle by MDMSettings.forceEnabled.flow.collectAsState()
        val isToggleInProgress by viewModel.isToggleInProgress.collectAsState()
        val showKeyExpiry by viewModel.showExpiry.collectAsState()

        val hideHeader = (isAndroidTV() && state == Ipn.State.NeedsLogin)
        // TV keeps the compact header, which is built for D-pad focus.
        if (!isAndroidTV()) {
          ConnectionCard(
              style = AppearanceStore.cardStyle,
              deviceName = netmap?.SelfNode?.displayName?.let { NamePrivacy.device(it) },
              // This device is not listed in Peers, so it is counted separately.
              onlineCount = (netmap?.Peers?.count { it.Online == true } ?: 0) + 1,
              deviceCount = (netmap?.Peers?.size ?: 0) + 1,
              state = stateStr,
              tailnet =
                  user?.NetworkProfile?.tailnetNameForDisplay()?.let {
                    NamePrivacy.display(it).ifEmpty { null }
                  },
              isOn = isOn,
              enabled = !disableToggle.value && !isToggleInProgress,
              address =
                  if (state == Ipn.State.Running) netmap?.SelfNode?.primaryIPv4Address else null,
              onToggle = { desiredState -> viewModel.toggleVpn(desiredState) },
              healthIcon = {
                healthIcon?.let {
                  IconButton(onClick = { navigation.onNavigateToHealth() }) {
                    Icon(
                        painterResource(id = it),
                        contentDescription = stringResource(R.string.health_warnings),
                        modifier = Modifier.size(20.dp),
                        tint = Color(0xFFFFB4A9),
                    )
                  }
                }
              },
              account = {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                  PrivacyButton()
                  user?.let {
                    Avatar(
                        profile = it,
                        size = 36,
                        isTv = false,
                        { navigation.onNavigateToSettings() },
                        isFocusable = true,
                    )
                  }
                }
              },
          )
        } else ListItem(
            colors = MaterialTheme.colorScheme.surfaceContainerListItem,
            leadingContent = {
              if (!hideHeader) {
                TintedSwitch(
                    checked = isOn,
                    enabled =
                        !disableToggle.value &&
                            !isToggleInProgress, // Disable switch if toggle is in progress
                    onCheckedChange = { desiredState -> viewModel.toggleVpn(desiredState) },
                )
              }
            },
            headlineContent = {
              user?.NetworkProfile?.tailnetNameForDisplay()?.let { domain ->
                AutoResizingText(
                    text = NamePrivacy.display(domain),
                    style = MaterialTheme.typography.titleMedium.short,
                    minFontSize = MaterialTheme.typography.minTextSize,
                    overflow = TextOverflow.Ellipsis,
                )
              }
            },
            supportingContent = {
              if (!hideHeader) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                  Text(text = stateStr, style = MaterialTheme.typography.bodyMedium.short)
                  healthIcon?.let {
                    Spacer(modifier = Modifier.size(4.dp))
                    IconButton(
                        onClick = { navigation.onNavigateToHealth() },
                        modifier = Modifier.size(16.dp),
                    ) {
                      Icon(
                          painterResource(id = it),
                          contentDescription = null,
                          modifier = Modifier.size(16.dp),
                          tint = MaterialTheme.colorScheme.error,
                      )
                    }
                  }
                }
              }
            },
            trailingContent = {
              Box(modifier = Modifier.padding(8.dp), contentAlignment = Alignment.CenterEnd) {
                when (user) {
                  null -> SettingsButton { navigation.onNavigateToSettings() }
                  else -> {
                    Avatar(
                        profile = user,
                        size = 36,
                        isTv = isAndroidTV(),
                        { navigation.onNavigateToSettings() },
                        isFocusable = true,
                    )
                  }
                }
              }
            },
        )
        when (state) {
          Ipn.State.Running -> {
            viewModel.maybeRequestVpnPermission()
            LaunchVpnPermissionIfNeeded(viewModel)
            PromptForMissingPermissions(viewModel)

            val pending by viewModel.pendingTaildrop.pendingItems.collectAsState()
            PeerList(
                viewModel = viewModel,
                onNavigateToPeerDetails = navigation.onNavigateToPeerDetails,
                onSearchBarClick = navigation.onNavigateToSearch,
                onSearch = { viewModel.searchPeers(it) },
                header = {
                  if (showKeyExpiry) {
                    netmap?.let { ExpiryNotification(netmap = it, action = { viewModel.login() }) }
                  }
                  if (showExitNodePicker.value == ShowHide.Show) {
                    ExitNodeStatus(
                        navAction = navigation.onNavigateToExitNodes,
                        viewModel = viewModel,
                    )
                  }
                  if (pending.isNotEmpty()) {
                    TaildropBannerView(viewModel = viewModel.pendingTaildrop)
                  }
                },
            )
          }
          Ipn.State.NoState,
          Ipn.State.Starting -> StartingView()
          else -> {
            ConnectView(
                state,
                isPrepared,
                // If Tailscale is stopping, don't automatically restart; wait for user to take
                // action (eg, if the user connected to another VPN).
                state != Ipn.State.Stopping,
                user,
                { viewModel.toggleVpn(desiredState = !isOn) },
                { viewModel.login() },
                loginAtUrl,
                netmap?.SelfNode,
                { viewModel.showVPNPermissionLauncherIfUnauthorized() },
            )
          }
        }
      }
      currentPingDevice?.let { _ ->
        ModalBottomSheet(
            onDismissRequest = { viewModel.onPingDismissal() },
            sheetState =
                rememberModalBottomSheetState(
                    skipPartiallyExpanded = true,
                ),
        ) {
          PingView(model = viewModel.pingViewModel)
        }
      }
      val showPendingSheet by
          viewModel.pendingTaildrop.isPresentingPendingItemsList.collectAsState()
      if (showPendingSheet) {
        ModalBottomSheet(
            onDismissRequest = {
              viewModel.pendingTaildrop.isPresentingPendingItemsList.value = false
            }
        ) {
          InlineShareListSheet(viewModel = viewModel.pendingTaildrop)
        }
      }
    }
  }
}

@Composable
fun TaildropDirectoryPickerPrompt() {
  val uriHandler = LocalUriHandler.current
  Column(
      verticalArrangement = Arrangement.spacedBy(8.dp),
      horizontalAlignment = Alignment.Start,
  ) {
    Text(text = stringResource(id = R.string.taildrop_directory_picker_body))
    Text(
        text = stringResource(id = R.string.taildrop_directory_picker_info),
        modifier = Modifier.clickable { uriHandler.openUri(Links.TAILDROP_KB_URL) },
        color = MaterialTheme.colorScheme.primary,
        textDecoration = TextDecoration.Underline,
    )
  }
}

@Preview(showBackground = true)
@Composable
private fun TaildropDirectoryPickerPromptPreview() {
  TaildropDirectoryPickerPrompt()
}

@Composable
private fun LaunchVpnPermissionIfNeeded(viewModel: MainViewModel) {
  val lifecycleOwner = LocalLifecycleOwner.current
  val shouldRequest by viewModel.requestVpnPermission.collectAsState()
  LaunchedEffect(shouldRequest) {
    if (!shouldRequest) return@LaunchedEffect
    // Defer showing permission launcher until activity is resumed to avoid silent RESULT_CANCELED
    lifecycleOwner.lifecycle.repeatOnLifecycle(Lifecycle.State.RESUMED) {
      viewModel.showVPNPermissionLauncherIfUnauthorized()
    }
  }
}

@Composable
private fun ExitNodeStatus(navAction: () -> Unit, viewModel: MainViewModel) {
  val nodeState by viewModel.nodeState.collectAsState()
  val maybePrefs by viewModel.prefs.collectAsState()
  val netmap by viewModel.netmap.collectAsState()
  val managedByOrganization by viewModel.managedByOrganization.collectAsState()
  // There's nothing to render if we haven't loaded the prefs yet
  val prefs = maybePrefs ?: return
  // The activeExitNode is the source of truth.  The selectedExitNode is only relevant if we
  // don't have an active node.
  val chosenExitNodeId = prefs.activeExitNodeID ?: prefs.selectedExitNodeID
  val exitNodePeer = chosenExitNodeId?.let { id -> netmap?.Peers?.find { it.StableID == id } }
  val name =
      exitNodePeer?.let {
        if (it.Name.endsWith(".mullvad.ts.net.")) it.exitNodeName
        else NamePrivacy.device(it.exitNodeName)
      }

  Box(
      modifier =
          Modifier.fillMaxWidth().background(color = MaterialTheme.colorScheme.surfaceContainer)
  ) {
    if (nodeState == NodeState.OFFLINE_MDM) {
      Box(
          modifier =
              Modifier.padding(start = 16.dp, end = 16.dp, top = 56.dp, bottom = 16.dp)
                  .clip(shape = MaterialTheme.shapes.large)
                  .background(MaterialTheme.colorScheme.customErrorContainer)
                  .fillMaxWidth()
                  .align(Alignment.TopCenter)
      ) {
        Column(
            modifier = Modifier.padding(start = 16.dp, end = 16.dp, top = 36.dp, bottom = 16.dp)
        ) {
          Text(
              text =
                  managedByOrganization.value?.let {
                    stringResource(R.string.exit_node_offline_mdm_orgname, it)
                  } ?: stringResource(R.string.exit_node_offline_mdm),
              style = MaterialTheme.typography.bodyMedium,
              color = Color.White,
          )
        }
      }
    }
    Box(
        modifier =
            Modifier.padding(start = 16.dp, end = 16.dp, top = 4.dp, bottom = 16.dp)
                .clip(shape = MaterialTheme.shapes.large)
                .fillMaxWidth()
    ) {
      ListItem(
          modifier = Modifier.clickable { navAction() },
          colors =
              when (nodeState) {
                NodeState.ACTIVE_AND_RUNNING -> MaterialTheme.colorScheme.primaryListItem
                NodeState.ACTIVE_NOT_RUNNING -> MaterialTheme.colorScheme.listItem
                NodeState.RUNNING_AS_EXIT_NODE -> MaterialTheme.colorScheme.warningListItem
                NodeState.OFFLINE_ENABLED -> MaterialTheme.colorScheme.errorListItem
                NodeState.OFFLINE_DISABLED -> MaterialTheme.colorScheme.errorListItem
                NodeState.OFFLINE_MDM -> MaterialTheme.colorScheme.errorListItem
                else -> ListItemDefaults.colors(containerColor = MaterialTheme.colorScheme.surface)
              },
          overlineContent = {
            Text(
                text =
                    if (
                        nodeState == NodeState.OFFLINE_ENABLED ||
                            nodeState == NodeState.OFFLINE_DISABLED ||
                            nodeState == NodeState.OFFLINE_MDM
                    )
                        stringResource(R.string.exit_node_offline)
                    else stringResource(R.string.exit_node),
                style = MaterialTheme.typography.bodySmall,
            )
          },
          headlineContent = {
            Row(verticalAlignment = Alignment.CenterVertically) {
              Text(
                  text =
                      when (nodeState) {
                        NodeState.NONE -> stringResource(id = R.string.none)
                        NodeState.RUNNING_AS_EXIT_NODE ->
                            stringResource(id = R.string.running_exit_node)
                        else -> name ?: ""
                      },
                  style = MaterialTheme.typography.bodyMedium,
                  maxLines = 1,
                  overflow = TextOverflow.Ellipsis,
              )
              Icon(
                  imageVector = Icons.Outlined.ArrowDropDown,
                  contentDescription = null,
                  tint =
                      if (nodeState == NodeState.NONE) MaterialTheme.colorScheme.onSurfaceVariant
                      else MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.7f),
              )
            }
          },
          trailingContent = {
            if (nodeState != NodeState.NONE) {
              Button(
                  colors =
                      when (nodeState) {
                        NodeState.OFFLINE_ENABLED -> MaterialTheme.colorScheme.errorButton
                        NodeState.OFFLINE_DISABLED -> MaterialTheme.colorScheme.errorButton
                        NodeState.OFFLINE_MDM -> MaterialTheme.colorScheme.errorButton
                        NodeState.RUNNING_AS_EXIT_NODE -> MaterialTheme.colorScheme.warningButton
                        NodeState.ACTIVE_NOT_RUNNING ->
                            MaterialTheme.colorScheme.exitNodeToggleButton
                        else -> MaterialTheme.colorScheme.secondaryButton
                      },
                  onClick = {
                    if (nodeState == NodeState.RUNNING_AS_EXIT_NODE)
                        viewModel.setRunningExitNode(false)
                    else viewModel.toggleExitNode()
                  },
              ) {
                Text(
                    when (nodeState) {
                      NodeState.OFFLINE_DISABLED -> stringResource(id = R.string.enable)
                      NodeState.ACTIVE_NOT_RUNNING -> stringResource(id = R.string.enable)
                      NodeState.RUNNING_AS_EXIT_NODE -> stringResource(id = R.string.stop)
                      else -> stringResource(id = R.string.disable)
                    }
                )
              }
            }
          },
      )
    }
  }
}

@Composable
private fun SettingsButton(action: () -> Unit) {
  IconButton(modifier = Modifier.size(24.dp), onClick = { action() }) {
    Icon(
        Icons.Outlined.Settings,
        contentDescription = "Open settings",
        tint = MaterialTheme.colorScheme.onSurfaceVariant,
    )
  }
}

@Composable
private fun StartingView() {
  Column(
      modifier = Modifier.fillMaxSize(),
      verticalArrangement = Arrangement.Center,
      horizontalAlignment = Alignment.CenterHorizontally,
  ) {
    TailscaleLogoView(
        animated = true,
        usesOnBackgroundColors = false,
        Modifier.size(40.dp).alpha(0.3f),
    )
  }
}

@Composable
fun ConnectView(
    state: Ipn.State,
    isPrepared: Boolean,
    shouldStartAutomatically: Boolean,
    user: IpnLocal.LoginProfile?,
    connectAction: () -> Unit,
    loginAction: () -> Unit,
    loginAtUrlAction: (String) -> Unit,
    selfNode: Tailcfg.Node?,
    showVPNPermissionLauncher: () -> Unit,
) {
  LaunchedEffect(isPrepared) {
    if (!isPrepared && shouldStartAutomatically) {
      showVPNPermissionLauncher()
    }
  }

  Row(
      horizontalArrangement = Arrangement.Center,
      modifier = Modifier.fillMaxWidth(),
  ) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier.fillMaxWidth(),
    ) {
      Column(
          modifier = Modifier.padding(8.dp).fillMaxWidth(0.7f).fillMaxHeight(),
          verticalArrangement =
              Arrangement.spacedBy(
                  8.dp,
                  alignment = Alignment.CenterVertically,
              ),
          horizontalAlignment = Alignment.CenterHorizontally,
      ) {
        if (!isPrepared) {
          TailscaleLogoView(modifier = Modifier.size(50.dp))
          Spacer(modifier = Modifier.size(1.dp))
          Text(
              text = stringResource(id = R.string.welcome_to_tailscale),
              style = MaterialTheme.typography.titleMedium,
              textAlign = TextAlign.Center,
          )
          Text(
              stringResource(R.string.give_permissions),
              style = MaterialTheme.typography.titleSmall,
              textAlign = TextAlign.Center,
          )
          Spacer(modifier = Modifier.size(1.dp))
          PrimaryActionButton(onClick = connectAction) {
            Text(
                text = stringResource(id = R.string.connect),
                fontSize = MaterialTheme.typography.titleMedium.fontSize,
            )
          }
        } else if (state == Ipn.State.NeedsMachineAuth) {
          Icon(
              modifier = Modifier.size(40.dp),
              imageVector = Icons.Outlined.Lock,
              contentDescription = "Device requires authentication",
          )
          Text(
              text = stringResource(id = R.string.machine_auth_required),
              style = MaterialTheme.typography.titleMedium,
              textAlign = TextAlign.Center,
          )
          Text(
              text = stringResource(id = R.string.machine_auth_explainer),
              style = MaterialTheme.typography.bodyMedium,
              textAlign = TextAlign.Center,
          )
          Spacer(modifier = Modifier.size(1.dp))

          selfNode?.let {
            PrimaryActionButton(onClick = { loginAtUrlAction(it.nodeAdminUrl) }) {
              Text(
                  text = stringResource(id = R.string.open_admin_console),
                  fontSize = MaterialTheme.typography.titleMedium.fontSize,
              )
            }
          }
        } else if (state != Ipn.State.NeedsLogin && user != null && !user.isEmpty()) {
          Icon(
              painter = painterResource(id = R.drawable.power),
              contentDescription = null,
              modifier = Modifier.size(40.dp),
              tint = MaterialTheme.colorScheme.disabled,
          )
          Text(
              text = stringResource(id = R.string.not_connected),
              fontSize = MaterialTheme.typography.titleMedium.fontSize,
              fontWeight = FontWeight.SemiBold,
              textAlign = TextAlign.Center,
              fontFamily = MaterialTheme.typography.titleMedium.fontFamily,
          )
          Text(
              buildAnnotatedString {
                append(stringResource(id = R.string.connect_to_tailnet_prefix))
                pushStyle(SpanStyle(fontWeight = FontWeight.Bold))
                append(
                    NamePrivacy.display(user.NetworkProfile?.tailnetNameForDisplay() ?: "")
                        .ifEmpty { "Tailscale" }
                )
                pop()
                append(stringResource(id = R.string.connect_to_tailnet_suffix))
              },
              fontSize = MaterialTheme.typography.titleMedium.fontSize,
              fontWeight = FontWeight.Normal,
              textAlign = TextAlign.Center,
          )
          Spacer(modifier = Modifier.size(1.dp))
          PrimaryActionButton(onClick = connectAction) {
            Text(
                text = stringResource(id = R.string.connect),
                fontSize = MaterialTheme.typography.titleMedium.fontSize,
            )
          }
        } else {
          TailscaleLogoView(modifier = Modifier.size(50.dp))
          Spacer(modifier = Modifier.size(1.dp))
          Text(
              text = stringResource(id = R.string.welcome_to_tailscale),
              style = MaterialTheme.typography.titleMedium,
              textAlign = TextAlign.Center,
          )
          Text(
              stringResource(R.string.login_to_join_your_tailnet),
              style = MaterialTheme.typography.titleSmall,
              textAlign = TextAlign.Center,
          )
          Spacer(modifier = Modifier.size(1.dp))
          PrimaryActionButton(onClick = loginAction) {
            Text(
                text = stringResource(id = R.string.log_in),
                fontSize = MaterialTheme.typography.titleMedium.fontSize,
            )
          }
        }
      }
    }
  }
}

@Preview(showBackground = true)
@Composable
private fun ConnectViewPreview() {
  var isPrepared by remember { mutableStateOf(false) }
  var showUser by remember { mutableStateOf(false) }
  var showNode by remember { mutableStateOf(false) }
  var showState by remember { mutableStateOf(false) }
  var state by remember { mutableStateOf(Ipn.State.NoState) }
  val user =
      IpnLocal.LoginProfile(
          ID = "id",
          Name = "name",
          Key = "key",
          UserProfile = Tailcfg.UserProfile(ID = -1),
          NetworkProfile = null,
          LocalUserID = "id",
          ControlURL = null,
      )

  Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
    Row(
        horizontalArrangement = Arrangement.spacedBy(10.dp),
        modifier = Modifier.horizontalScroll(rememberScrollState()),
    ) {
      Button(onClick = { isPrepared = !isPrepared }) { Text("Prepared: $isPrepared") }
      Button(onClick = { showState = true }) {
        Text("State: $state")
        DropdownMenu(expanded = showState, onDismissRequest = { showState = false }) {
          Ipn.State.entries.forEach { entry ->
            DropdownMenuItem(text = { Text("$entry") }, onClick = { state = entry })
          }
        }
      }
      Button(onClick = { showUser = !showUser }) { Text("User: $showUser") }
      Button(onClick = { showNode = !showNode }) { Text("Node: $showNode") }
    }

    ConnectView(
        state = state,
        isPrepared = isPrepared,
        shouldStartAutomatically = false,
        user = if (showUser) user else null,
        connectAction = {},
        loginAction = {},
        loginAtUrlAction = {},
        selfNode = if (showNode) Tailcfg.Node() else null,
        showVPNPermissionLauncher = {},
    )
  }
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalFoundationApi::class)
@Composable
fun PeerList(
    viewModel: MainViewModel,
    onNavigateToPeerDetails: (Tailcfg.Node) -> Unit,
    onSearchBarClick: () -> Unit,
    onSearch: (String) -> Unit,
    header: @Composable () -> Unit = {},
) {
  val context = LocalContext.current
  val uriHandler = LocalUriHandler.current
  DeviceListStore.load(context)
  NamePrivacy.load(context)
  val focusManager = LocalFocusManager.current
  val peerList by viewModel.peers.collectAsState()
  val searchTermStr by viewModel.searchTerm.collectAsState()
  val expandedPeer by viewModel.expandedMenuPeer.collectAsState()
  val netmap by viewModel.netmap.collectAsState()
  val showNoResults by remember {
    derivedStateOf { searchTermStr.isNotEmpty() && peerList.isEmpty() }
  }
  var isSearchFocussed by remember { mutableStateOf(false) }
  var isListFocussed by remember { mutableStateOf(false) }
  var onlineOnly by rememberSaveable { mutableStateOf(false) }

  // Restrict search to devices running API 33+ (see https://github.com/tailscale/corp/issues/27375)
  val enableSearch = Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU

  val renderedPeers = peerList.flatMap { peerSet ->
    peerSet.nodes.map { peer -> peerSet.id to peer }
  }
  val duplicateRenderedStableIDs =
      renderedPeers.groupBy { (_, peer) -> peer.StableID }.filterValues { it.size > 1 }
  val duplicateRenderedNodeIDs =
      renderedPeers.groupBy { (_, peer) -> peer.ID }.filterValues { it.size > 1 }

  val netmapPeers = netmap?.Peers.orEmpty()
  val self = netmap?.SelfNode
  val duplicateNetmapStableIDs = netmapPeers.groupBy { it.StableID }.filterValues { it.size > 1 }
  val duplicateNetmapNodeIDs = netmapPeers.groupBy { it.ID }.filterValues { it.size > 1 }
  val selfInPeersByStableID = self != null && netmapPeers.any { it.StableID == self.StableID }
  val selfInPeersByNodeID = self != null && netmapPeers.any { it.ID == self.ID }

  check(duplicateRenderedStableIDs.isEmpty()) {
    buildString {
      append("Duplicate StableIDs in MainView")
      append("; peerSets=${peerList.size}")
      append("; renderedPeers=${renderedPeers.size}")
      append("; netmapPeers=${netmapPeers.size}")
      append("; duplicateRenderedStableIDs=${duplicateRenderedStableIDs.keys}")
      append("; duplicateRenderedNodeIDs=${duplicateRenderedNodeIDs.keys}")
      append("; duplicateNetmapStableIDs=${duplicateNetmapStableIDs.keys}")
      append("; duplicateNetmapNodeIDs=${duplicateNetmapNodeIDs.keys}")
      append("; selfNodeID=${self?.ID}")
      append("; selfStableID=${self?.StableID}")
      append("; selfInPeersByNodeID=$selfInPeersByNodeID")
      append("; selfInPeersByStableID=$selfInPeersByStableID")
      append("; entries=")
      append(
          duplicateRenderedStableIDs.entries.joinToString("|") { (stableID, entries) ->
            "$stableID=[" +
                entries.joinToString(",") { (setUser, peer) ->
                  "nodeID=${peer.ID}" +
                      "/peerUser=${peer.User}" +
                      "/setUser=$setUser" +
                      "/self=${self?.ID == peer.ID}"
                } +
                "]"
          }
      )
    }
  }

  // Searching looks through everything, including hidden devices and closed sections.
  val searching = searchTermStr.isNotEmpty()
  // A hidden device comes back on its own as soon as it is online again.
  val visiblePeers =
      peerList
          .map { set ->
            set.copy(
                nodes =
                    set.nodes
                        .filter {
                          val online = it.connectedOrSelfNode(netmap)
                          (!onlineOnly || online) &&
                              (searching || online || it.StableID !in DeviceListStore.hidden)
                        }
                        // Connected devices always come first.
                        .sortedByDescending { it.connectedOrSelfNode(netmap) }
            )
          }
          .filter { it.nodes.isNotEmpty() }
  val hiddenCount =
      netmapPeers.count { it.Online != true && it.StableID in DeviceListStore.hidden }

  Column(modifier = Modifier.fillMaxSize()) {
    // Peers display
    LazyColumn(
        modifier =
            Modifier.fillMaxWidth()
                .weight(1f) // LazyColumn gets the remaining vertical space
                .onFocusChanged { isListFocussed = it.isFocused }
                .background(color = MaterialTheme.colorScheme.background)
                .windowInsetsPadding(WindowInsets.navigationBars)
    ) {
      item(key = "list_top") {
        header()
          if (enableSearch && FeatureFlags.isEnabled("enable_new_search")) {
            Search(onSearchBarClick)
          } else {
            if (!isAndroidTV()) {
              Box(
                  modifier =
                      Modifier.fillMaxWidth().background(color = MaterialTheme.colorScheme.background)
              ) {
                OutlinedTextField(
                    modifier =
                        Modifier.fillMaxWidth()
                            .padding(start = 16.dp, end = 16.dp, top = 4.dp, bottom = 0.dp)
                            .onFocusChanged { isSearchFocussed = it.isFocused },
                    singleLine = true,
                    shape = MaterialTheme.shapes.extraLarge,
                    colors = MaterialTheme.colorScheme.searchBarColors,
                    leadingIcon = {
                      Icon(imageVector = Icons.Outlined.Search, contentDescription = "search")
                    },
                    trailingIcon = {
                      if (isSearchFocussed) {
                        IconButton(
                            onClick = {
                              focusManager.clearFocus()
                              onSearch("")
                            }
                        ) {
                          Icon(
                              imageVector =
                                  if (searchTermStr.isEmpty()) Icons.Outlined.Close
                                  else Icons.Outlined.Clear,
                              contentDescription = "clear search",
                              tint = MaterialTheme.colorScheme.onSurfaceVariant,
                          )
                        }
                      }
                    },
                    placeholder = {
                      Text(
                          text = stringResource(id = R.string.search),
                          style = MaterialTheme.typography.bodyLarge,
                          maxLines = 1,
                      )
                    },
                    value = searchTermStr,
                    onValueChange = { onSearch(it) },
                )
              }
            }
          }

          if (!isAndroidTV()) {
            Row(
                modifier = Modifier.padding(horizontal = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
              FilterChip(
                  selected = !onlineOnly,
                  onClick = { onlineOnly = false },
                  label = { Text(stringResource(R.string.filter_all)) },
              )
              FilterChip(
                  selected = onlineOnly,
                  onClick = { onlineOnly = true },
                  label = { Text(stringResource(R.string.filter_online)) },
              )
              if (hiddenCount > 0) {
                AssistChip(
                    onClick = { DeviceListStore.restoreHidden(context) },
                    label = { Text(stringResource(R.string.restore_hidden_devices, hiddenCount)) },
                )
              }
            }
          }
      }

      // Handle case when no results are found
      if (showNoResults || (onlineOnly && visiblePeers.isEmpty())) {
        item {
          Spacer(
              Modifier.height(16.dp)
                  .fillMaxSize()
                  .focusable(false)
                  .background(color = MaterialTheme.colorScheme.background)
          )
          Lists.LargeTitle(
              stringResource(id = R.string.no_results),
              bottomPadding = 8.dp,
              style = MaterialTheme.typography.bodyMedium,
              fontWeight = FontWeight.Light,
          )
        }
      }

      // Iterate over peer sets to display them
      visiblePeers.forEach { peerSet ->
        val sectionId = peerSet.id.toString()
        val collapsed = !searching && sectionId in DeviceListStore.collapsed
        if (isAndroidTV()) {
          item { NodesSectionHeader(peerSet = peerSet) }
        } else {
          stickyHeader(key = "section_$sectionId") {
            val offline = peerSet.nodes.filter { !it.connectedOrSelfNode(netmap) }
            val title = peerSet.privateTitle(self?.User)
            DeviceSectionHeader(
                title = title,
                count = peerSet.nodes.size,
                collapsed = collapsed,
                onToggleCollapsed = { DeviceListStore.toggleCollapsed(context, sectionId) },
                offlineCount = offline.size,
                onHideOffline = { DeviceListStore.hide(context, offline.map { it.StableID }) },
            )
          }
        }
        val shown = if (collapsed && !isAndroidTV()) 0 else peerSet.nodes.size
        items(count = shown, key = { peerSet.nodes[it].StableID }) { index ->
          val peer = peerSet.nodes[index]
          // Round only the outer corners so each section reads as one card.
          val top = if (index == 0) 20.dp else 0.dp
          val bottom = if (index == peerSet.nodes.lastIndex) 20.dp else 0.dp
          if (index > 0) {
            Box(Modifier.padding(horizontal = 16.dp)) { Lists.ItemDivider() }
          }
          ListItem(
              modifier =
                  Modifier.padding(horizontal = 16.dp)
                      .clip(RoundedCornerShape(top, top, bottom, bottom))
                      .combinedClickable(
                      onClick = { onNavigateToPeerDetails(peer) },
                      onLongClick = { viewModel.expandedMenuPeer.set(peer) },
                  ),
              colors = MaterialTheme.colorScheme.listItem,
              headlineContent = {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                  Box(
                      modifier =
                          Modifier.padding(top = 2.dp)
                              .size(10.dp)
                              .background(
                                  color = peer.connectedColor(netmap),
                                  shape = RoundedCornerShape(percent = 50),
                              )
                  )
                  Text(
                      text = NamePrivacy.device(peer.displayName),
                      style = MaterialTheme.typography.titleMedium,
                  )
                  if (expandedPeer?.StableID == peer.StableID) {
                    DeviceDropdownMenu(
                        viewModel,
                        peer,
                        netmap,
                        onHide =
                            if (peer.connectedOrSelfNode(netmap)) null
                            else {
                              { DeviceListStore.hide(context, listOf(peer.StableID)) }
                            },
                        onDeleteInConsole = { uriHandler.openUri(peer.nodeAdminUrl) },
                    )
                  }
                }
              },
              supportingContent = {
                Text(
                    text =
                        NamePrivacy.address(peer.Addresses?.first()?.split("/")?.first() ?: ""),
                    style =
                        MaterialTheme.typography.bodyMedium.copy(
                            lineHeight = MaterialTheme.typography.titleMedium.lineHeight
                        ),
                )
              },
          )
        }
      }
    }
  }
}

@Composable
fun DeviceDropdownMenu(
    viewModel: MainViewModel,
    peer: Tailcfg.Node,
    netmap: Netmap.NetworkMap?,
    onHide: (() -> Unit)? = null,
    onDeleteInConsole: (() -> Unit)? = null,
) {
  val localClipboardManager = LocalClipboardManager.current
  val favorites by viewModel.favorites.collectAsState()
  val isFavorite = favorites?.isFavoriteDevice(peer.StableID) == true

  DropdownMenu(
      expanded = true,
      onDismissRequest = viewModel::hidePeerDropdownMenu,
  ) {
    netmap?.let { netMap ->
      if (!peer.isSelfNode(netMap)) {
        DropdownMenuItem(
            leadingIcon = {
              Icon(
                  painter = painterResource(R.drawable.sensors_24),
                  contentDescription = null,
              )
            },
            text = { Text(text = stringResource(R.string.ping)) },
            onClick = {
              viewModel.hidePeerDropdownMenu()
              viewModel.startPing(peer)
            },
        )
      }
    }
    DropdownMenuItem(
        leadingIcon = {
          Icon(
              painter = painterResource(R.drawable.clipboard),
              contentDescription = null,
          )
        },
        text = { Text(text = stringResource(R.string.copy_magic_dns_address)) },
        onClick = {
          viewModel.copyMagicDNSAddress(peer, localClipboardManager)
          viewModel.hidePeerDropdownMenu()
        },
    )
    DropdownMenuItem(
        leadingIcon = {
          Icon(
              painter = painterResource(R.drawable.clipboard),
              contentDescription = null,
          )
        },
        text = { Text(text = stringResource(R.string.copy_ipv4_address)) },
        onClick = {
          viewModel.copyIPV4Address(peer, localClipboardManager)
          viewModel.hidePeerDropdownMenu()
        },
    )
    DropdownMenuItem(
        leadingIcon = {
          Icon(
              painter = painterResource(R.drawable.clipboard),
              contentDescription = null,
          )
        },
        text = { Text(text = stringResource(R.string.copy_ipv6_address)) },
        onClick = {
          viewModel.copyIPV6Address(peer, localClipboardManager)
          viewModel.hidePeerDropdownMenu()
        },
    )

    HorizontalDivider()

    DropdownMenuItem(
        leadingIcon = {
          Icon(
              painter = painterResource(if (isFavorite) R.drawable.unpin_24 else R.drawable.pin_24),
              contentDescription = null,
          )
        },
        text = {
          Text(
              text = stringResource(if (isFavorite) R.string.unpin_device else R.string.pin_device)
          )
        },
        onClick = {
          viewModel.togglePin(peer)
          viewModel.hidePeerDropdownMenu()
        },
    )
    onHide?.let { hide ->
      DropdownMenuItem(
          text = { Text(stringResource(R.string.hide_from_list)) },
          onClick = {
            viewModel.hidePeerDropdownMenu()
            hide()
          },
      )
    }
    onDeleteInConsole?.let { delete ->
      DropdownMenuItem(
          text = { Text(stringResource(R.string.delete_in_admin_console)) },
          onClick = {
            viewModel.hidePeerDropdownMenu()
            delete()
          },
      )
    }
  }
}

@Composable
fun PeerSet.sectionTitle(): String =
    if (isFavorite) stringResource(id = R.string.pinned_devices)
    else title ?: stringResource(id = R.string.unknown_user)

/**
 * The section title as shown in privacy mode. The pinned section has a fixed title; the others are
 * people's names. A made-up name applies to the user's own section, other names are masked.
 */
@Composable
fun PeerSet.privateTitle(selfUser: Long?): String {
  val real = sectionTitle()
  return when {
    isFavorite -> real
    NamePrivacy.active && NamePrivacy.mode == NameMode.CUSTOM && id != selfUser ->
        NamePrivacy.mask(real)
    else -> NamePrivacy.display(real).ifEmpty { stringResource(R.string.devices_section_title) }
  }
}

@Composable
fun NodesSectionHeader(peerSet: PeerSet) {
  Spacer(
      Modifier.height(8.dp).fillMaxSize().background(color = MaterialTheme.colorScheme.background)
  )
  Lists.LargeTitle(
      peerSet.privateTitle(null),
      bottomPadding = 8.dp,
      focusable = isAndroidTV(),
      backgroundColor = MaterialTheme.colorScheme.background,
      style = MaterialTheme.typography.titleMedium,
      fontWeight = FontWeight.SemiBold,
      leadingIcon =
          if (peerSet.isFavorite) {
            {
              Icon(
                  painter = painterResource(R.drawable.pin_24),
                  contentDescription = null,
                  modifier = Modifier.size(16.dp),
                  tint = MaterialTheme.colorScheme.onSurfaceVariant,
              )
            }
          } else null,
  )
}

@Preview(showBackground = true)
@Composable
private fun NodesSectionHeaderPreview() {
  Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
    NodesSectionHeader(peerSet = PeerSet(FAVORITES_ID, null, nodes = emptyList()))
    NodesSectionHeader(peerSet = PeerSet(1, "Thing", nodes = emptyList()))
  }
}

@Composable
fun ExpiryNotification(netmap: Netmap.NetworkMap, action: () -> Unit = {}) {
  Box(modifier = Modifier.background(color = MaterialTheme.colorScheme.surfaceContainer)) {
    Box(
        modifier =
            Modifier.padding(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 8.dp)
                .clip(shape = MaterialTheme.shapes.large)
                .fillMaxWidth()
    ) {
      ListItem(
          modifier = Modifier.clickable { action() },
          colors = MaterialTheme.colorScheme.warningListItem,
          headlineContent = {
            Text(
                netmap.SelfNode.expiryLabel(),
                style = MaterialTheme.typography.titleMedium,
            )
          },
          supportingContent = {
            Text(
                stringResource(id = R.string.keyExpiryExplainer),
                style = MaterialTheme.typography.bodyMedium,
            )
          },
      )
    }
  }
}

@Composable
fun PromptForMissingPermissions(viewModel: MainViewModel) {
  if (viewModel.skipPromptsForAuthKeyLogin()) {
    return
  }
  Permissions.prompt.forEach { (permission, requestPermissions) ->
    ErrorDialog(
        title = permission.title,
        message = permission.description,
        buttonText = R.string._continue,
    ) {
      requestPermissions()
    }
  }
}

@Composable
fun Search(
    onSearchBarClick: () -> Unit, // Callback for navigating to SearchView
    backgroundColor: Color = MaterialTheme.colorScheme.surface, // Default background color
) {
  // Prevent multiple taps
  var isNavigating by remember { mutableStateOf(false) }
  Box(
      modifier =
          Modifier.fillMaxWidth().background(MaterialTheme.colorScheme.background).padding(top = 8.dp)
  ) {
    Box(
        modifier =
            Modifier.fillMaxWidth()
                .padding(start = 16.dp, end = 16.dp, top = 16.dp)
                .height(56.dp)
                .clip(MaterialTheme.shapes.extraLarge) // Rounded corners for search bar
                .background(backgroundColor) // Search bar background
                .clickable(enabled = !isNavigating) { // Intercept taps
                  isNavigating = true
                  onSearchBarClick()
                }
                .padding(horizontal = 16.dp) // Internal padding
    ) {
      Row(
          verticalAlignment = Alignment.CenterVertically, // Ensure icon aligns with text
          modifier = Modifier.fillMaxSize(),
      ) {
        // Leading Icon
        Icon(
            imageVector = Icons.Outlined.Search,
            contentDescription = "Search",
            tint = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.padding(start = 0.dp), // Optional start padding for alignment
        )
        Spacer(modifier = Modifier.width(4.dp))
        // Placeholder Text
        Text(
            text = stringResource(R.string.search_ellipsis),
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.weight(1f), // Ensure text takes up remaining space
        )
      }
    }
  }
}

@Preview
@Composable
fun MainViewPreview() {
  val fakePrompt = emptyFlow<Unit>()
  val appViewModel = AppViewModel(App.get(), fakePrompt)
  val vm = MainViewModel(appViewModel)
  MainView(
      {},
      MainViewNavigation(
          onNavigateToSettings = {},
          onNavigateToPeerDetails = {},
          onNavigateToExitNodes = {},
          onNavigateToHealth = {},
          onNavigateToSearch = {},
      ),
      vm,
  )
}
