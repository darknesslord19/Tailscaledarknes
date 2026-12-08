// Copyright (c) Tailscale Inc & AUTHORS
// SPDX-License-Identifier: BSD-3-Clause

package com.tailscale.ipn.ui.view

import com.tailscale.ipn.ui.theme.CardStyle
import com.tailscale.ipn.ui.components.ListItemText
import com.tailscale.ipn.ui.components.CardGroup
import androidx.compose.runtime.setValue
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.getValue
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.rememberScrollState
import android.os.Build
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Check
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp
import com.tailscale.ipn.R
import com.tailscale.ipn.ui.components.SectionTitle
import com.tailscale.ipn.ui.theme.AccentColor
import com.tailscale.ipn.ui.theme.AppearanceStore
import com.tailscale.ipn.ui.theme.ThemeMode

/** Settings row that opens the appearance options in a bottom sheet. */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AppearanceSection() {
  var showSheet by rememberSaveable { mutableStateOf(false) }

  SectionTitle(stringResource(R.string.theme_mode_title))
  CardGroup {
    ListItemText(
        R.string.appearance_open,
        subtitle =
            listOf(
                    stringResource(AppearanceStore.mode.label),
                    stringResource(AppearanceStore.accent.label),
                    stringResource(AppearanceStore.cardStyle.label),
                )
                .joinToString(" · "),
        onClick = { showSheet = true },
    )
  }
  Spacer(Modifier.size(16.dp))

  if (showSheet) {
    ModalBottomSheet(
        onDismissRequest = { showSheet = false },
        sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
        containerColor = MaterialTheme.colorScheme.background,
    ) {
      Column(modifier = Modifier.verticalScroll(rememberScrollState())) { AppearanceOptions() }
    }
  }
}

@Composable
private fun AppearanceOptions() {
  val context = LocalContext.current
  // Monet colors come from the wallpaper and only exist on Android 12 and later.
  val accents =
      AccentColor.entries.filter {
        it != AccentColor.MONET || Build.VERSION.SDK_INT >= Build.VERSION_CODES.S
      }

  SectionTitle(stringResource(R.string.theme_mode_title))
  Row(
      modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp),
      horizontalArrangement = Arrangement.spacedBy(8.dp),
  ) {
    ThemeMode.entries.forEach { mode ->
      Choice(
          label = stringResource(mode.label),
          selected = AppearanceStore.mode == mode,
          modifier = Modifier.weight(1f),
          onClick = { AppearanceStore.setMode(context, mode) },
      )
    }
  }

  SectionTitle(stringResource(R.string.card_style_title))
  Column(
      modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp),
      verticalArrangement = Arrangement.spacedBy(8.dp),
  ) {
    CardStyle.entries.forEach { style ->
      Choice(
          label = stringResource(style.label),
          selected = AppearanceStore.cardStyle == style,
          modifier = Modifier.fillMaxWidth(),
          onClick = { AppearanceStore.setCardStyle(context, style) },
      )
    }
  }

  SectionTitle(stringResource(R.string.theme_color_title))
  Column(
      modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp),
      verticalArrangement = Arrangement.spacedBy(8.dp),
  ) {
    accents.chunked(2).forEach { pair ->
      Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        pair.forEach { accent ->
          Choice(
              label = stringResource(accent.label),
              selected = AppearanceStore.accent == accent,
              modifier = Modifier.weight(1f),
              dot = {
                Box(Modifier.size(12.dp).background(accent.color, CircleShape))
                Spacer(Modifier.width(8.dp))
              },
              onClick = { AppearanceStore.setAccent(context, accent) },
          )
        }
        if (pair.size == 1) Spacer(Modifier.weight(1f))
      }
    }
  }
  Spacer(Modifier.size(16.dp))
}

@Composable
private fun Choice(
    label: String,
    selected: Boolean,
    modifier: Modifier = Modifier,
    dot: @Composable () -> Unit = {},
    onClick: () -> Unit,
) {
  Surface(
      modifier =
          modifier.selectable(selected = selected, role = Role.RadioButton, onClick = onClick),
      shape = MaterialTheme.shapes.medium,
      color =
          if (selected) MaterialTheme.colorScheme.primaryContainer
          else MaterialTheme.colorScheme.surface,
      border =
          BorderStroke(
              1.dp,
              if (selected) MaterialTheme.colorScheme.onPrimaryContainer
              else MaterialTheme.colorScheme.outlineVariant,
          ),
  ) {
    Row(
        modifier = Modifier.heightIn(min = 48.dp).padding(horizontal = 8.dp),
        horizontalArrangement = Arrangement.Center,
        verticalAlignment = Alignment.CenterVertically,
    ) {
      dot()
      if (selected) {
        Icon(Icons.Outlined.Check, contentDescription = null, modifier = Modifier.size(18.dp))
        Spacer(Modifier.width(4.dp))
      }
      Text(label, style = MaterialTheme.typography.bodyMedium, maxLines = 2)
    }
  }
}
