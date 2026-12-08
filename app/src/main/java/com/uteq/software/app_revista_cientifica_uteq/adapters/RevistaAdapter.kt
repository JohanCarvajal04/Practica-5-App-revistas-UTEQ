package com.uteq.software.app_revista_cientifica_uteq.adapters

import android.content.Intent
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.google.android.material.imageview.ShapeableImageView
import com.uteq.software.app_revista_cientifica_uteq.IssuesActivity
import com.uteq.software.app_revista_cientifica_uteq.Model.Revista
import com.uteq.software.app_revista_cientifica_uteq.R
import com.uteq.software.app_revista_cientifica_uteq.utils.textoPlano

/** Adaptador de revistas: al pulsar una tarjeta envía journal_id a IssuesActivity. */
class RevistaAdapter(private val datos: List<Revista>) :
    RecyclerView.Adapter<RevistaAdapter.Holder>() {

    class Holder(p: View) : RecyclerView.ViewHolder(p) {
        val titulo: TextView = p.findViewById(R.id.titulo)
        val sigla: TextView = p.findViewById(R.id.sigla)
        val descripcion: TextView = p.findViewById(R.id.descripcion)
        val portada: ShapeableImageView = p.findViewById(R.id.portada)
    }

    override fun onCreateViewHolder(p: ViewGroup, t: Int): Holder = Holder(
        LayoutInflater.from(p.context).inflate(R.layout.item_revista, p, false)
    )

    override fun getItemCount() = datos.size

    override fun onBindViewHolder(h: Holder, pos: Int) {
        val x = datos[pos]
        h.titulo.text = x.nombre
        h.sigla.text = x.sigla.trim()
        h.sigla.visibility = if (x.sigla.isBlank()) View.GONE else View.VISIBLE
        h.descripcion.text = textoPlano(x.descripcion)

        Glide.with(h.portada).load(x.portada)
            .placeholder(R.drawable.ph_cover)
            .error(R.drawable.ph_cover)
            .into(h.portada)

        h.itemView.setOnClickListener {
            val i = Intent(it.context, IssuesActivity::class.java)
            i.putExtra("journal_id", x.id)
            i.putExtra("titulo", x.nombre)
            it.context.startActivity(i)
        }
    }
}
