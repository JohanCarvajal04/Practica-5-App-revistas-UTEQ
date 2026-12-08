package com.uteq.software.app_revista_cientifica_uteq.adapters

import android.content.Intent
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.google.android.material.imageview.ShapeableImageView
import com.uteq.software.app_revista_cientifica_uteq.Model.Issue
import com.uteq.software.app_revista_cientifica_uteq.PubsActivity
import com.uteq.software.app_revista_cientifica_uteq.R
import com.uteq.software.app_revista_cientifica_uteq.utils.mostrarSiHay
import com.uteq.software.app_revista_cientifica_uteq.utils.soloFecha

/**
 * Adaptador de ediciones agrupadas por año: una banda verde por año
 * seguida de sus ediciones. Al pulsar una edición envía issue_id a PubsActivity.
 */
class IssueAdapter : RecyclerView.Adapter<RecyclerView.ViewHolder>() {

    sealed interface Fila {
        data class Anio(val anio: String, val total: Int) : Fila
        data class Item(val issue: Issue) : Fila
    }

    private var filas: List<Fila> = emptyList()

    fun mostrar(ediciones: List<Issue>) {
        filas = agrupar(ediciones)
        notifyDataSetChanged()
    }

    class AnioHolder(p: View) : RecyclerView.ViewHolder(p) {
        val anio: TextView = p.findViewById(R.id.anio)
        val total: TextView = p.findViewById(R.id.total)
    }

    class Holder(p: View) : RecyclerView.ViewHolder(p) {
        val titulo: TextView = p.findViewById(R.id.titulo)
        val subtitulo: TextView = p.findViewById(R.id.subtitulo)
        val fecha: TextView = p.findViewById(R.id.fecha)
        val doi: TextView = p.findViewById(R.id.doi)
        val filaDoi: View = p.findViewById(R.id.filaDoi)
        val portada: ShapeableImageView = p.findViewById(R.id.portada)
    }

    override fun getItemViewType(pos: Int) = when (filas[pos]) {
        is Fila.Anio -> TIPO_ANIO
        is Fila.Item -> TIPO_ITEM
    }

    override fun onCreateViewHolder(p: ViewGroup, tipo: Int): RecyclerView.ViewHolder {
        val inf = LayoutInflater.from(p.context)
        return if (tipo == TIPO_ANIO) {
            AnioHolder(inf.inflate(R.layout.item_anio, p, false))
        } else {
            Holder(inf.inflate(R.layout.item_issue, p, false))
        }
    }

    override fun getItemCount() = filas.size

    override fun onBindViewHolder(h: RecyclerView.ViewHolder, pos: Int) {
        when (val fila = filas[pos]) {
            is Fila.Anio -> enlazarAnio(h as AnioHolder, fila)
            is Fila.Item -> enlazarEdicion(h as Holder, fila.issue)
        }
    }

    private fun enlazarAnio(h: AnioHolder, fila: Fila.Anio) {
        val ctx = h.itemView.context
        h.anio.text = fila.anio
        h.total.text = ctx.resources.getQuantityString(R.plurals.ediciones_n, fila.total, fila.total)
    }

    private fun enlazarEdicion(h: Holder, x: Issue) {
        val nombre = h.itemView.context.getString(R.string.edicion_vol_num, x.volumen, x.numero)
        h.titulo.text = nombre
        h.subtitulo.mostrarSiHay(x.titulo.trim())
        h.fecha.text = soloFecha(x.fecha)
        h.doi.mostrarSiHay(x.doi, h.filaDoi)

        Glide.with(h.portada).load(x.portada)
            .placeholder(R.drawable.ph_cover)
            .error(R.drawable.ph_cover)
            .into(h.portada)

        h.itemView.setOnClickListener {
            val i = Intent(it.context, PubsActivity::class.java)
            i.putExtra("issue_id", x.id)
            i.putExtra("titulo", nombre)
            it.context.startActivity(i)
        }
    }

    private companion object {
        const val TIPO_ANIO = 0
        const val TIPO_ITEM = 1
        const val SIN_ANIO = "Sin año"

        /** groupBy conserva el orden del servicio (más reciente primero). */
        fun agrupar(ediciones: List<Issue>): List<Fila> =
            ediciones.groupBy { it.anio.ifBlank { SIN_ANIO } }
                .flatMap { (anio, lista) ->
                    listOf<Fila>(Fila.Anio(anio, lista.size)) + lista.map { Fila.Item(it) }
                }
    }
}
