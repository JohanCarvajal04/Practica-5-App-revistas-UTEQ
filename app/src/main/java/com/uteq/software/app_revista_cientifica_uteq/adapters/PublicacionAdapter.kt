package com.uteq.software.app_revista_cientifica_uteq.adapters

import android.content.Intent
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.core.text.HtmlCompat
import androidx.recyclerview.widget.RecyclerView
import com.google.android.material.button.MaterialButton
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import com.uteq.software.app_revista_cientifica_uteq.HtmlActivity
import com.uteq.software.app_revista_cientifica_uteq.Model.Publicacion
import com.uteq.software.app_revista_cientifica_uteq.R
import com.uteq.software.app_revista_cientifica_uteq.utils.mostrarSiHay
import com.uteq.software.app_revista_cientifica_uteq.utils.soloFecha
import com.uteq.software.app_revista_cientifica_uteq.utils.textoPlano

/**
 * Adaptador de artículos científicos.
 * [alDescargar] gestiona el PDF; HTML abre HtmlActivity; la tarjeta abre el resumen.
 */
class PublicacionAdapter(
    private val datos: List<Publicacion>,
    private val alDescargar: (Publicacion) -> Unit
) : RecyclerView.Adapter<PublicacionAdapter.Holder>() {

    class Holder(p: View) : RecyclerView.ViewHolder(p) {
        val titulo: TextView = p.findViewById(R.id.titulo)
        val seccion: TextView = p.findViewById(R.id.seccion)
        val autores: TextView = p.findViewById(R.id.autores)
        val filaAutores: View = p.findViewById(R.id.filaAutores)
        val fecha: TextView = p.findViewById(R.id.fecha)
        val doi: TextView = p.findViewById(R.id.doi)
        val filaDoi: View = p.findViewById(R.id.filaDoi)
        val resumen: TextView = p.findViewById(R.id.resumen)
        val pdf: MaterialButton = p.findViewById(R.id.pdf)
        val html: MaterialButton = p.findViewById(R.id.html)
    }

    override fun onCreateViewHolder(p: ViewGroup, t: Int): Holder = Holder(
        LayoutInflater.from(p.context).inflate(R.layout.item_pub, p, false)
    )

    override fun getItemCount() = datos.size

    override fun onBindViewHolder(h: Holder, pos: Int) {
        val x = datos[pos]
        h.titulo.text = x.titulo
        h.seccion.mostrarSiHay(x.seccion.trim())
        h.autores.mostrarSiHay(x.autores, h.filaAutores)
        h.fecha.text = soloFecha(x.fecha)
        h.doi.mostrarSiHay(x.doi, h.filaDoi)
        h.resumen.text = textoPlano(x.resumen)
            .ifEmpty { h.itemView.context.getString(R.string.sin_resumen) }

        h.pdf.isEnabled = x.pdf.isNotBlank()
        h.html.isEnabled = x.html.isNotBlank()
        h.pdf.setOnClickListener { alDescargar(x) }
        h.html.setOnClickListener {
            val i = Intent(it.context, HtmlActivity::class.java)
            i.putExtra("url", x.html)
            i.putExtra("titulo", x.titulo)
            it.context.startActivity(i)
        }

        h.itemView.setOnClickListener {
            MaterialAlertDialogBuilder(it.context)
                .setTitle(x.titulo)
                .setMessage(
                    if (x.resumen.isBlank()) it.context.getString(R.string.sin_resumen)
                    else HtmlCompat.fromHtml(x.resumen, HtmlCompat.FROM_HTML_MODE_COMPACT)
                )
                .setPositiveButton(R.string.cerrar, null)
                .show()
        }
    }
}
