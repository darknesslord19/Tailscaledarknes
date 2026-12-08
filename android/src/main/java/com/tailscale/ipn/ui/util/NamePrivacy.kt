// Copyright (c) Tailscale Inc & AUTHORS
// SPDX-License-Identifier: BSD-3-Clause

package com.tailscale.ipn.ui.util

import android.content.Context
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue

enum class NameMode {
  NORMAL,
  MASKED,
  HIDDEN,
  CUSTOM,
}

/** How the user's own name and address are shown, for example before taking a screenshot. */
object NamePrivacy {
  private const val PREFS = "name_privacy"
  private const val MODE = "mode"
  private const val FAKE = "fake_name"
  private var loaded = false

  var mode by mutableStateOf(NameMode.NORMAL)
    private set

  var fakeName by mutableStateOf("")
    private set

  fun load(context: Context) {
    if (loaded) return
    val prefs = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
    mode = NameMode.entries.firstOrNull { it.name == prefs.getString(MODE, null) } ?: mode
    fakeName = prefs.getString(FAKE, null) ?: ""
    loaded = true
  }

  fun set(context: Context, newMode: NameMode, newFakeName: String) {
    mode = newMode
    fakeName = newFakeName.trim()
    context
        .getSharedPreferences(PREFS, Context.MODE_PRIVATE)
        .edit()
        .putString(MODE, mode.name)
        .putString(FAKE, fakeName)
        .apply()
  }

  /** The text to show in place of [real], following the chosen mode. */
  fun display(real: String): String =
      when (mode) {
        NameMode.NORMAL -> real
        NameMode.MASKED -> mask(real)
        NameMode.HIDDEN -> ""
        NameMode.CUSTOM -> fakeName.ifEmpty { mask(real) }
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
