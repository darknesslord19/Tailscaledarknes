// Copyright (c) Tailscale Inc & AUTHORS
// SPDX-License-Identifier: BSD-3-Clause

package com.tailscale.ipn.ui.util

import android.content.Context
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue

enum class NameMode {
  MASKED,
  HIDDEN,
  CUSTOM,
}

/**
 * Privacy mode, switched on before taking a screenshot. It only changes what is drawn; copying an
 * address still copies the real one.
 */
object NamePrivacy {
  private const val PREFS = "name_privacy"
  private const val ACTIVE = "active"
  private const val MODE = "mode"
  private const val FAKE = "fake_name"
  private const val ADDRESSES = "hide_addresses"
  private const val DEVICES = "hide_device_names"
  private const val PICTURE = "hide_picture"
  private var loaded = false

  var active by mutableStateOf(false)
    private set

  var mode by mutableStateOf(NameMode.MASKED)
    private set

  var fakeName by mutableStateOf("")
    private set

  var hideAddresses by mutableStateOf(true)
    private set

  var hideDeviceNames by mutableStateOf(true)
    private set

  var hidePicture by mutableStateOf(true)
    private set

  val pictureHidden: Boolean
    get() = active && hidePicture

  fun load(context: Context) {
    if (loaded) return
    val prefs = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
    val storedMode = prefs.getString(MODE, null)
    mode = NameMode.entries.firstOrNull { it.name == storedMode } ?: mode
    // An earlier version had no switch; any mode other than NORMAL meant the name was hidden.
    active = prefs.getBoolean(ACTIVE, storedMode != null && storedMode != "NORMAL")
    fakeName = prefs.getString(FAKE, null) ?: ""
    hideAddresses = prefs.getBoolean(ADDRESSES, true)
    hideDeviceNames = prefs.getBoolean(DEVICES, true)
    hidePicture = prefs.getBoolean(PICTURE, true)
    loaded = true
  }

  fun toggle(context: Context) {
    active = !active
    save(context)
  }

  fun set(
      context: Context,
      newMode: NameMode,
      newFakeName: String,
      newHideAddresses: Boolean,
      newHideDeviceNames: Boolean,
      newHidePicture: Boolean,
  ) {
    mode = newMode
    fakeName = newFakeName
    hideAddresses = newHideAddresses
    hideDeviceNames = newHideDeviceNames
    hidePicture = newHidePicture
    save(context)
  }

  private fun save(context: Context) {
    context
        .getSharedPreferences(PREFS, Context.MODE_PRIVATE)
        .edit()
        .putBoolean(ACTIVE, active)
        .putString(MODE, mode.name)
        .putString(FAKE, fakeName)
        .putBoolean(ADDRESSES, hideAddresses)
        .putBoolean(DEVICES, hideDeviceNames)
        .putBoolean(PICTURE, hidePicture)
        .apply()
  }

  /** A person's or account's name. Empty when names are hidden completely. */
  fun display(real: String): String =
      if (!active) real
      else
          when (mode) {
            NameMode.MASKED -> mask(real)
            NameMode.HIDDEN -> ""
            NameMode.CUSTOM -> fakeName.trim().ifEmpty { mask(real) }
          }

  fun device(real: String): String = if (active && hideDeviceNames) mask(real) else real

  /** An IPv4, IPv6 or MagicDNS address. */
  fun address(real: String): String =
      when {
        !active || !hideAddresses || real.isEmpty() -> real
        real.contains(':') -> real.substringBefore(':') + ":••••:••••"
        real.all { it.isDigit() || it == '.' } -> real.substringBefore('.') + ".•••.•••.•••"
        else -> if (real.trimEnd('.').endsWith(".ts.net")) "•••••.ts.net" else "•••••"
      }

  /** "Ada Lovelace" becomes "A** L*******"; an email address keeps only its domain readable. */
  fun mask(text: String): String {
    val at = text.indexOf('@')
    if (at > 0) return maskWord(text.substring(0, at)) + text.substring(at)
    return text.split(" ").joinToString(" ") { maskWord(it) }
  }

  private fun maskWord(word: String): String =
      if (word.isEmpty()) word else word.take(1) + "*".repeat(word.length - 1)
}
