package com.uteq.software.app_revista_cientifica_uteq.utils

import android.view.View
import android.widget.TextView
import androidx.core.text.HtmlCompat

/** Convierte HTML (resúmenes, descripciones) a texto plano en una sola línea lógica. */
fun textoPlano(html: String): String =
    HtmlCompat.fromHtml(html, HtmlCompat.FROM_HTML_MODE_COMPACT)
        .toString().replace(Regex("\\s+"), " ").trim()

/** Muestra [texto] en el TextView y oculta [contenedor] cuando está vacío. */
fun TextView.mostrarSiHay(texto: String, contenedor: View = this) {
    this.text = texto
    contenedor.visibility = if (texto.isBlank()) View.GONE else View.VISIBLE
}

/** Deja solo la fecha (aaaa-mm-dd) de un valor `aaaa-mm-dd hh:mm:ss`. */
fun soloFecha(valor: String): String = valor.take(10)
