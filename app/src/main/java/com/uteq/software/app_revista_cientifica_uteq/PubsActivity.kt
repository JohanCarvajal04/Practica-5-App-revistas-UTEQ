package com.uteq.software.app_revista_cientifica_uteq

import android.net.Uri
import androidx.recyclerview.widget.RecyclerView
import com.uteq.software.app_revista_cientifica_uteq.Model.Publicacion
import com.uteq.software.app_revista_cientifica_uteq.adapters.PublicacionAdapter
import com.uteq.software.app_revista_cientifica_uteq.utils.DescargasPdf
import org.json.JSONObject

/** Pantalla 3: artículos de la edición recibida por issue_id. */
class PubsActivity : ListaActivity<Publicacion>() {

    private var id = ""
    private val descargas = DescargasPdf(this)

    override val adaptador: RecyclerView.Adapter<*> by lazy {
        PublicacionAdapter(datos) { descargas.iniciar(it.pdf, it.titulo) }
    }
    override val tituloPantalla = R.string.titulo_articulos
    override val etiquetaSeccion = R.string.seccion_articulos
    override val textoVacio = R.string.vacio_articulos

    override fun leerExtras(): Boolean {
        id = intent.getStringExtra("issue_id").orEmpty()
        return id.isNotBlank()
    }

    override fun ruta() = "pubs.php?i_id=${Uri.encode(id)}"
    override fun convertir(j: JSONObject) = Publicacion.desde(j)
    override fun subtitulo(): String = intent.getStringExtra("titulo").orEmpty()
}
