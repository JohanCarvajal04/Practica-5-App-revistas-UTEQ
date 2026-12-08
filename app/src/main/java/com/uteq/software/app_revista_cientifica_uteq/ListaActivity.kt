package com.uteq.software.app_revista_cientifica_uteq

import android.os.Bundle
import android.view.View
import android.widget.ImageButton
import android.widget.TextView
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.ViewModel
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.android.material.button.MaterialButton
import com.google.android.material.progressindicator.LinearProgressIndicator
import com.uteq.software.app_revista_cientifica_uteq.api.Api
import com.uteq.software.app_revista_cientifica_uteq.utils.aplicarInsets
import org.json.JSONArray
import org.json.JSONObject

/**
 * Pantalla de lista reutilizable (revistas, ediciones, artículos).
 *
 * - Cabecera institucional y encabezado de sección con contador.
 * - Conserva los datos al rotar mediante un ViewModel (sin volver a pedirlos).
 * - Gestiona los estados: cargando, vacío, error y error con datos previos.
 */
abstract class ListaActivity<T> : AppCompatActivity() {

    /** Estado que sobrevive a los cambios de configuración. */
    class Estado : ViewModel() {
        var json: JSONArray? = null
        var error: String? = null
        var cargando = false
    }

    protected val datos = mutableListOf<T>()
    private val estado: Estado by viewModels()
    private var animado = false

    protected abstract val adaptador: RecyclerView.Adapter<*>
    protected abstract val tituloPantalla: Int
    protected abstract val etiquetaSeccion: Int
    protected abstract val textoVacio: Int
    protected abstract fun ruta(): String
    protected abstract fun convertir(j: JSONObject): T

    protected open val mostrarAtras = true

    /** Texto bajo el título: contexto (revista, edición) o una ayuda. */
    protected abstract fun subtitulo(): String

    /** Lee los extras del Intent; devuelve false para cerrar la pantalla. */
    protected open fun leerExtras(): Boolean = true

    /** Se invoca cuando cambian los datos; por defecto refresca el adaptador. */
    protected open fun datosCambiados() = adaptador.notifyDataSetChanged()

    override fun onCreate(b: Bundle?) {
        super.onCreate(b)
        if (!leerExtras()) {
            finish()
            return
        }
        setContentView(R.layout.activity_list)
        configurarVistas()
        val previo = estado.json
        if (previo != null) aplicar(previo) else cargar()
        pintar()
    }

    private fun configurarVistas() {
        findViewById<TextView>(R.id.encabezado).setText(tituloPantalla)
        findViewById<TextView>(R.id.subtitulo).text = subtitulo()
        findViewById<TextView>(R.id.seccionTitulo).setText(etiquetaSeccion)
        findViewById<ImageButton>(R.id.atras).apply {
            visibility = if (mostrarAtras) View.VISIBLE else View.GONE
            setOnClickListener { finish() }
        }
        findViewById<ImageButton>(R.id.recargar).setOnClickListener { cargar() }
        findViewById<MaterialButton>(R.id.vacioReintentar).setOnClickListener { cargar() }
        findViewById<RecyclerView>(R.id.lista).apply {
            layoutManager = LinearLayoutManager(this@ListaActivity)
            adapter = adaptador
        }
        findViewById<View>(R.id.raiz).aplicarInsets(
            arriba = findViewById(R.id.raiz),
            abajo = findViewById(R.id.lista)
        )
    }

    private fun cargar() {
        estado.cargando = true
        estado.error = null
        pintar()
        Api.cancelar(this, this)
        Api.get(this, this, ruta(), { arr ->
            estado.json = arr
            estado.cargando = false
            aplicar(arr)
            pintar()
        }, { mensaje ->
            estado.cargando = false
            estado.error = mensaje
            pintar()
        })
    }

    private fun aplicar(arr: JSONArray) {
        datos.clear()
        for (i in 0 until arr.length()) {
            arr.optJSONObject(i)?.let { datos.add(convertir(it)) }
        }
        datosCambiados()
        if (!animado && datos.isNotEmpty()) {
            animado = true
            findViewById<RecyclerView>(R.id.lista).scheduleLayoutAnimation()
        }
    }

    /** Refleja el estado actual en las vistas. */
    private fun pintar() {
        val vacio = datos.isEmpty()
        val error = estado.error

        findViewById<LinearProgressIndicator>(R.id.progreso).visibility =
            if (estado.cargando) View.VISIBLE else View.INVISIBLE

        findViewById<View>(R.id.seccion).visibility = if (vacio) View.INVISIBLE else View.VISIBLE
        val n = datos.size
        findViewById<TextView>(R.id.seccionConteo).text =
            resources.getQuantityString(R.plurals.registros, n, n)

        findViewById<TextView>(R.id.aviso).apply {
            visibility = if (!vacio && error != null) View.VISIBLE else View.GONE
            if (error != null) text = getString(R.string.aviso_anteriores, error)
        }

        val mostrarVacio = vacio && !estado.cargando
        findViewById<View>(R.id.vacio).visibility = if (mostrarVacio) View.VISIBLE else View.GONE
        if (mostrarVacio) {
            findViewById<TextView>(R.id.vacioMensaje).text = error ?: getString(textoVacio)
        }
    }

    override fun onDestroy() {
        Api.cancelar(this, this)
        super.onDestroy()
    }
}
