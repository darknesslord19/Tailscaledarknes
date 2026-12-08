// Copyright (c) Tailscale Inc & AUTHORS
// SPDX-License-Identifier: BSD-3-Clause

package com.tailscale.ipn.ui.view

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.selection.selectable
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp
import com.tailscale.ipn.R
import com.tailscale.ipn.ui.util.NameMode
import com.tailscale.ipn.ui.util.NamePrivacy

@Composable
fun NamePrivacyDialog(onDismiss: () -> Unit) {
  val context = LocalContext.current
  var mode by remember { mutableStateOf(NamePrivacy.mode) }
  var fakeName by remember { mutableStateOf(NamePrivacy.fakeName) }

  AlertDialog(
      onDismissRequest = onDismiss,
      title = { Text(stringResource(R.string.name_privacy_title)) },
      text = {
        Column {
          NameMode.entries.forEach { option ->
            Row(
                modifier =
                    Modifier.fillMaxWidth()
                        .heightIn(min = 48.dp)
                        .selectable(
                            selected = mode == option,
                            role = Role.RadioButton,
                            onClick = { mode = option },
                        ),
                verticalAlignment = Alignment.CenterVertically,
            ) {
              RadioButton(selected = mode == option, onClick = null)
              Spacer(Modifier.width(12.dp))
              Text(
                  stringResource(
                      when (option) {
                        NameMode.NORMAL -> R.string.name_mode_normal
                        NameMode.MASKED -> R.string.name_mode_masked
                        NameMode.HIDDEN -> R.string.name_mode_hidden
                        NameMode.CUSTOM -> R.string.name_mode_custom
                      }
                  )
              )
            }
          }
          if (mode == NameMode.CUSTOM) {
            OutlinedTextField(
                value = fakeName,
                onValueChange = { fakeName = it.take(40) },
                singleLine = true,
                label = { Text(stringResource(R.string.fake_name_label)) },
                modifier = Modifier.fillMaxWidth(),
            )
          }
        }
      },
      confirmButton = {
        TextButton(
            enabled = mode != NameMode.CUSTOM || fakeName.isNotBlank(),
            onClick = {
              NamePrivacy.set(context, mode, fakeName)
              onDismiss()
            },
        ) {
          Text(stringResource(R.string.ok))
        }
      },
      dismissButton = {
        TextButton(onClick = onDismiss) { Text(stringResource(R.string.cancel)) }
      },
  )
}
