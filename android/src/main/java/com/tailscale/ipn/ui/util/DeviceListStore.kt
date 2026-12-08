// Copyright (c) Tailscale Inc & AUTHORS
// SPDX-License-Identifier: BSD-3-Clause

package com.tailscale.ipn.ui.util

import android.content.Context
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue

/**
 * How the user arranged the device list on this phone. This only affects what is shown here;
 * nothing is changed on the tailnet.
 */
object DeviceListStore {
  private const val PREFS = "device_list"
  private const val STARRED = "starred_sections"
  private const val COLLAPSED = "collapsed_sections"
  private const val HIDDEN = "hidden_devices"
  private var loaded = false

  var starred by mutableStateOf(emptySet<String>())
    private set

  var collapsed by mutableStateOf(emptySet<String>())
    private set

  var hidden by mutableStateOf(emptySet<String>())
    private set

  fun load(context: Context) {
    if (loaded) return
    val prefs = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
    starred = prefs.getStringSet(STARRED, null)?.toSet() ?: emptySet()
    collapsed = prefs.getStringSet(COLLAPSED, null)?.toSet() ?: emptySet()
    hidden = prefs.getStringSet(HIDDEN, null)?.toSet() ?: emptySet()
    loaded = true
  }

  fun toggleStar(context: Context, section: String) {
    starred = if (section in starred) starred - section else starred + section
    save(context, STARRED, starred)
  }

  fun toggleCollapsed(context: Context, section: String) {
    collapsed = if (section in collapsed) collapsed - section else collapsed + section
    save(context, COLLAPSED, collapsed)
  }

  fun hide(context: Context, ids: Collection<String>) {
    hidden = hidden + ids
    save(context, HIDDEN, hidden)
  }

  fun restoreHidden(context: Context) {
    hidden = emptySet()
    save(context, HIDDEN, hidden)
  }

  private fun save(context: Context, key: String, value: Set<String>) {
    context.getSharedPreferences(PREFS, Context.MODE_PRIVATE).edit().putStringSet(key, value).apply()
  }
}
