package com.uteq.software.app_revista_cientifica_uteq.utils

import android.net.Uri

/**
 * Validación de enlaces y conversión de URLs de galeradas OJS.
 */
object Enlaces {

    private const val DOMINIO = "revistas.uteq.edu.ec"

    /** Solo se permiten enlaces HTTPS del dominio institucional. */
    fun seguro(url: String): Boolean = runCatching {
        val u = Uri.parse(url)
        u.scheme.equals("https", true) && u.host.equals(DOMINIO, true)
    }.getOrDefault(false)

    /** `.../article/view/ID/GALLEY` → `.../article/download/ID/GALLEY` */
    fun urlDescarga(vista: String): String =
        vista.replace("/article/view/", "/article/download/")

    /** Contenido HTML puro de la galerada, sin la página envoltorio de OJS. */
    fun urlHtmlInline(vista: String): String {
        val descarga = urlDescarga(vista)
        return if (descarga == vista) vista else "$descarga?inline=1"
    }
}
