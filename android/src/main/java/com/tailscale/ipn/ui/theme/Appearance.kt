// Copyright (c) Tailscale Inc & AUTHORS
// SPDX-License-Identifier: BSD-3-Clause

package com.tailscale.ipn.ui.theme

import android.content.Context
import androidx.annotation.StringRes
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.graphics.Color
import com.tailscale.ipn.R

enum class ThemeMode(@StringRes val label: Int) {
  SYSTEM(R.string.theme_mode_system),
  LIGHT(R.string.theme_mode_light),
  DARK(R.string.theme_mode_dark),
}

/** Layout of the connection area on the main screen. */
enum class CardStyle(@StringRes val label: Int) {
  STRIP(R.string.card_style_strip),
  PASS(R.string.card_style_pass),
  CLASSIC(R.string.card_style_classic),
}

enum class AccentColor(@StringRes val label: Int, val color: Color) {
  PETROL(R.string.accent_petrol, Color(0xFF0B6E7A)),
  PURPLE(R.string.accent_purple, Color(0xFF8E5CC8)),
  RED(R.string.accent_red, Color(0xFFE53935)),
  GREEN(R.string.accent_green, Color(0xFF43A047)),
  BLUE(R.string.accent_blue, Color(0xFF1E88E5)),
  ORANGE(R.string.accent_orange, Color(0xFFFB8C00)),
  CAMEL(R.string.accent_camel, Color(0xFFC19A6B)),
  DARK_BLACK(R.string.accent_dark_black, Color(0xFF616161)),
  GREY(R.string.accent_grey, Color(0xFF9E9E9E)),
  GOLD(R.string.accent_gold, Color(0xFFD4AF37)),
  SILVER(R.string.accent_silver, Color(0xFFB8C0CC)),
  MONET(R.string.accent_monet, Color(0xFF7E6BA8)),
  NIGHT(R.string.accent_night, Color(0xFF5C6BC0)),
  OCEAN(R.string.accent_ocean, Color(0xFF00ACC1)),
  EMERALD(R.string.accent_emerald, Color(0xFF00C853)),
  ROSE(R.string.accent_rose, Color(0xFFEC407A)),
  LAVENDER(R.string.accent_lavender, Color(0xFF9575CD)),
  SUNSET(R.string.accent_sunset, Color(0xFFFF7043)),
  COPPER(R.string.accent_copper, Color(0xFFB87333)),
  BURGUNDY(R.string.accent_burgundy, Color(0xFF8E1B3A)),
  FOREST(R.string.accent_forest, Color(0xFF2E7D32)),
  ICE(R.string.accent_ice, Color(0xFF4FC3F7)),
  MINT(R.string.accent_mint, Color(0xFF26A69A)),
  INK(R.string.accent_ink, Color(0xFF283593)),
  AMBER(R.string.accent_amber, Color(0xFFFFB300)),
  PEACH(R.string.accent_peach, Color(0xFFFF8A65)),
  EARTH(R.string.accent_earth, Color(0xFF8D6E63)),
  CYBER(R.string.accent_cyber, Color(0xFF76FF03)),
  AURORA(R.string.accent_aurora, Color(0xFF1DE9B6)),
}

/** User's appearance choice, observable by Compose and persisted across restarts. */
object AppearanceStore {
  private const val PREFS = "appearance"
  private const val KEY_MODE = "mode"
  private const val KEY_ACCENT = "accent"
  private const val KEY_CARD = "card_style"
  private var loaded = false

  var mode by mutableStateOf(ThemeMode.SYSTEM)
    private set

  var accent by mutableStateOf(AccentColor.PETROL)
    private set

  var cardStyle by mutableStateOf(CardStyle.STRIP)
    private set

  fun load(context: Context) {
    if (loaded) return
    val prefs = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
    mode = ThemeMode.entries.firstOrNull { it.name == prefs.getString(KEY_MODE, null) } ?: mode
    accent =
        AccentColor.entries.firstOrNull { it.name == prefs.getString(KEY_ACCENT, null) } ?: accent
    cardStyle =
        CardStyle.entries.firstOrNull { it.name == prefs.getString(KEY_CARD, null) } ?: cardStyle
    loaded = true
  }

  fun setMode(context: Context, value: ThemeMode) {
    mode = value
    context
        .getSharedPreferences(PREFS, Context.MODE_PRIVATE)
        .edit()
        .putString(KEY_MODE, value.name)
        .apply()
  }

  fun setAccent(context: Context, value: AccentColor) {
    accent = value
    context
        .getSharedPreferences(PREFS, Context.MODE_PRIVATE)
        .edit()
        .putString(KEY_ACCENT, value.name)
        .apply()
  }

  fun setCardStyle(context: Context, value: CardStyle) {
    cardStyle = value
    context
        .getSharedPreferences(PREFS, Context.MODE_PRIVATE)
        .edit()
        .putString(KEY_CARD, value.name)
        .apply()
  }
}
