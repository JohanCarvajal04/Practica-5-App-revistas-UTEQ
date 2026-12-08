package com.uteq.software.app_revista_cientifica_uteq

import androidx.recyclerview.widget.RecyclerView
import com.uteq.software.app_revista_cientifica_uteq.Model.Revista
import com.uteq.software.app_revista_cientifica_uteq.adapters.RevistaAdapter
import org.json.JSONObject

/** Pantalla 1: lista de revistas científicas. */
class RevistasActivity : ListaActivity<Revista>() {

    override val adaptador: RecyclerView.Adapter<*> by lazy { RevistaAdapter(datos) }
    override val tituloPantalla = R.string.titulo_revistas
    override val etiquetaSeccion = R.string.seccion_revistas
    override val textoVacio = R.string.vacio_revistas
    override val mostrarAtras = false

    override fun ruta() = "journals.php"
    override fun convertir(j: JSONObject) = Revista.desde(j)
    override fun subtitulo(): String = getString(R.string.ayuda_revistas)
}
