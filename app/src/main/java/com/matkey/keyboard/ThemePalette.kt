package com.matkey.keyboard

import android.content.Context
import android.graphics.Color

data class Palette(val background: Int, val key: Int, val accent: Int, val text: Int)

object ThemePalette {
    fun get(context: Context): Palette = when (MatKeyPrefs.theme(context)) {
        "Midnight" -> Palette(Color.rgb(12, 14, 28), Color.rgb(35, 39, 62), Color.rgb(129, 140, 248), Color.WHITE)
        "Ocean" -> Palette(Color.rgb(5, 24, 38), Color.rgb(15, 62, 82), Color.rgb(34, 211, 238), Color.WHITE)
        "Lavender" -> Palette(Color.rgb(28, 20, 42), Color.rgb(70, 52, 91), Color.rgb(216, 180, 254), Color.WHITE)
        "Forest" -> Palette(Color.rgb(12, 28, 22), Color.rgb(35, 65, 48), Color.rgb(74, 222, 128), Color.WHITE)
        "Sunset" -> Palette(Color.rgb(40, 20, 24), Color.rgb(82, 43, 48), Color.rgb(251, 146, 60), Color.WHITE)
        "Rose Gold" -> Palette(Color.rgb(39, 23, 31), Color.rgb(78, 48, 61), Color.rgb(244, 167, 190), Color.WHITE)
        "Light" -> Palette(Color.rgb(226, 230, 240), Color.rgb(255, 255, 255), Color.rgb(124, 58, 237), Color.rgb(35, 35, 48))
        else -> Palette(Color.rgb(15, 15, 29), Color.rgb(43, 42, 66), Color.rgb(0, 229, 255), Color.WHITE)
    }
}
