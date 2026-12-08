package com.uteq.software.app_revista_cientifica_uteq.utils

import android.view.View
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.updatePadding

/**
 * Aplica los insets del sistema (barra de estado y de navegación) conservando
 * el padding original: [arriba] recibe el inset superior y [abajo] el inferior.
 */
fun View.aplicarInsets(arriba: View? = null, abajo: View? = null) {
    val topBase = arriba?.paddingTop ?: 0
    val bottomBase = abajo?.paddingBottom ?: 0
    ViewCompat.setOnApplyWindowInsetsListener(this) { _, w ->
        val i = w.getInsets(
            WindowInsetsCompat.Type.systemBars() or WindowInsetsCompat.Type.displayCutout()
        )
        arriba?.updatePadding(top = topBase + i.top, left = i.left, right = i.right)
        abajo?.updatePadding(bottom = bottomBase + i.bottom)
        w
    }
}
