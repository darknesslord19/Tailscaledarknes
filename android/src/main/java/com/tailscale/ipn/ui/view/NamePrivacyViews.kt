// Copyright (c) Tailscale Inc & AUTHORS
// SPDX-License-Identifier: BSD-3-Clause

package com.tailscale.ipn.ui.view

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledIconToggleButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.tailscale.ipn.R
import com.tailscale.ipn.ui.util.NameMode
import com.tailscale.ipn.ui.util.NamePrivacy

/** The eye that switches privacy mode on and off. */
@Composable
fun PrivacyButton() {
  val context = LocalContext.current
  FilledIconToggleButton(
      checked = NamePrivacy.active,
      onCheckedChange = { NamePrivacy.toggle(context) },
      modifier = Modifier.size(36.dp),
      colors =
          IconButtonDefaults.filledIconToggleButtonColors(
              containerColor = MaterialTheme.colorScheme.secondaryContainer,
              contentColor = MaterialTheme.colorScheme.onSecondaryContainer,
              checkedContainerColor = MaterialTheme.colorScheme.primary,
              checkedContentColor = MaterialTheme.colorScheme.onPrimary,
          ),
  ) {
    Icon(
        painter = painterResource(if (NamePrivacy.active) R.drawable.eye_off else R.drawable.eye),
        contentDescription = stringResource(R.string.privacy_mode),
        modifier = Modifier.size(20.dp),
    )
  }
}

/** Bottom sheet choosing what privacy mode hides. Changes apply immediately. */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun NamePrivacySheet(onDismiss: () -> Unit) {
  val context = LocalContext.current
  fun update(
      mode: NameMode = NamePrivacy.mode,
      fakeName: String = NamePrivacy.fakeName,
      addresses: Boolean = NamePrivacy.hideAddresses,
      devices: Boolean = NamePrivacy.hideDeviceNames,
      picture: Boolean = NamePrivacy.hidePicture,
  ) = NamePrivacy.set(context, mode, fakeName, addresses, devices, picture)

  ModalBottomSheet(
      onDismissRequest = onDismiss,
      sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
  ) {
    Column(
        modifier =
            Modifier.verticalScroll(rememberScrollState())
                .padding(horizontal = 24.dp)
                .padding(bottom = 32.dp)
    ) {
      Text(
          stringResource(R.string.privacy_sheet_title),
          style = MaterialTheme.typography.titleMedium,
          fontWeight = FontWeight.Bold,
      )
      NameMode.entries.forEach { option ->
        Row(
            modifier =
                Modifier.fillMaxWidth()
                    .heightIn(min = 48.dp)
                    .selectable(
                        selected = NamePrivacy.mode == option,
                        role = Role.RadioButton,
                        onClick = { update(mode = option) },
                    ),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
          RadioButton(selected = NamePrivacy.mode == option, onClick = null)
          Text(
              stringResource(
                  when (option) {
                    NameMode.MASKED -> R.string.name_mode_masked
                    NameMode.HIDDEN -> R.string.name_mode_hidden
                    NameMode.CUSTOM -> R.string.name_mode_custom
                  }
              )
          )
        }
      }
      if (NamePrivacy.mode == NameMode.CUSTOM) {
        OutlinedTextField(
            value = NamePrivacy.fakeName,
            onValueChange = { update(fakeName = it.take(40)) },
            singleLine = true,
            label = { Text(stringResource(R.string.fake_name_label)) },
            modifier = Modifier.fillMaxWidth(),
        )
      }
      PrivacySwitch(R.string.hide_addresses, NamePrivacy.hideAddresses) { update(addresses = it) }
      PrivacySwitch(R.string.hide_device_names, NamePrivacy.hideDeviceNames) {
        update(devices = it)
      }
      PrivacySwitch(R.string.hide_picture, NamePrivacy.hidePicture) { update(picture = it) }
    }
  }
}

@Composable
private fun PrivacySwitch(label: Int, checked: Boolean, onChange: (Boolean) -> Unit) {
  Row(
      modifier =
          Modifier.fillMaxWidth()
              .heightIn(min = 52.dp)
              .toggleable(value = checked, role = Role.Switch, onValueChange = onChange),
      verticalAlignment = Alignment.CenterVertically,
  ) {
    Text(stringResource(label), modifier = Modifier.weight(1f))
    Switch(checked = checked, onCheckedChange = null)
  }
}
