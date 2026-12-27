package com.example.ui.components

import androidx.compose.ui.graphics.Color
import com.example.game.LudoColor
import com.example.ui.theme.LudoBlue
import com.example.ui.theme.LudoBlueDark
import com.example.ui.theme.LudoBlueLight
import com.example.ui.theme.LudoBlueSoft
import com.example.ui.theme.LudoGreen
import com.example.ui.theme.LudoGreenDark
import com.example.ui.theme.LudoGreenLight
import com.example.ui.theme.LudoGreenSoft
import com.example.ui.theme.LudoRed
import com.example.ui.theme.LudoRedDark
import com.example.ui.theme.LudoRedLight
import com.example.ui.theme.LudoRedSoft
import com.example.ui.theme.LudoYellow
import com.example.ui.theme.LudoYellowDark
import com.example.ui.theme.LudoYellowLight
import com.example.ui.theme.LudoYellowSoft

data class LudoPalette(
  val main: Color,
  val dark: Color,
  val light: Color,
  val soft: Color,
)

fun LudoColor.palette(): LudoPalette = when (this) {
  LudoColor.RED -> LudoPalette(LudoRed, LudoRedDark, LudoRedLight, LudoRedSoft)
  LudoColor.GREEN -> LudoPalette(LudoGreen, LudoGreenDark, LudoGreenLight, LudoGreenSoft)
  LudoColor.YELLOW -> LudoPalette(LudoYellow, LudoYellowDark, LudoYellowLight, LudoYellowSoft)
  LudoColor.BLUE -> LudoPalette(LudoBlue, LudoBlueDark, LudoBlueLight, LudoBlueSoft)
}
