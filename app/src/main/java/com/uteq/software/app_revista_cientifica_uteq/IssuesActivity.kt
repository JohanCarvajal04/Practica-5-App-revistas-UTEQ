package com.uteq.software.app_revista_cientifica_uteq

import android.net.Uri
import androidx.recyclerview.widget.RecyclerView
import com.uteq.software.app_revista_cientifica_uteq.Model.Issue
import com.uteq.software.app_revista_cientifica_uteq.adapters.IssueAdapter
import org.json.JSONObject

/** Pantalla 2: ediciones de la revista recibida por journal_id, agrupadas por año. */
class IssuesActivity : ListaActivity<Issue>() {

    private var id = ""
    private val adaptadorEdiciones = IssueAdapter()

    override val adaptador: RecyclerView.Adapter<*> get() = adaptadorEdiciones
    override val tituloPantalla = R.string.titulo_ediciones
    override val etiquetaSeccion = R.string.seccion_ediciones
    override val textoVacio = R.string.vacio_ediciones

    override fun leerExtras(): Boolean {
        id = intent.getStringExtra("journal_id").orEmpty()
        return id.isNotBlank()
    }

    override fun ruta() = "issues.php?j_id=${Uri.encode(id)}"
    override fun convertir(j: JSONObject) = Issue.desde(j)
    override fun subtitulo(): String = intent.getStringExtra("titulo").orEmpty()

    override fun datosCambiados() = adaptadorEdiciones.mostrar(datos)
}
