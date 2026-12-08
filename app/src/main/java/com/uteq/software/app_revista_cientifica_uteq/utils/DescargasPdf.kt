package com.uteq.software.app_revista_cientifica_uteq.utils

import android.app.DownloadManager
import android.content.ActivityNotFoundException
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.net.Uri
import android.os.Environment
import android.view.View
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import androidx.lifecycle.DefaultLifecycleObserver
import androidx.lifecycle.LifecycleOwner
import com.google.android.material.snackbar.Snackbar
import com.uteq.software.app_revista_cientifica_uteq.R

/**
 * Descarga PDFs a la carpeta pública "Descargas" y avisa con un Snackbar
 * que permite abrir el archivo en cuanto termina.
 */
class DescargasPdf(private val activity: AppCompatActivity) : DefaultLifecycleObserver {

    private val receptor = object : BroadcastReceiver() {
        override fun onReceive(context: Context, intent: Intent) {
            val id = intent.getLongExtra(DownloadManager.EXTRA_DOWNLOAD_ID, -1L)
            if (pendientes.remove(id)) alTerminar(id)
        }
    }

    init {
        activity.lifecycle.addObserver(this)
    }

    override fun onStart(owner: LifecycleOwner) {
        ContextCompat.registerReceiver(
            activity, receptor,
            IntentFilter(DownloadManager.ACTION_DOWNLOAD_COMPLETE),
            ContextCompat.RECEIVER_EXPORTED
        )
    }

    override fun onStop(owner: LifecycleOwner) {
        runCatching { activity.unregisterReceiver(receptor) }
    }

    fun iniciar(vista: String, titulo: String) {
        if (!Enlaces.seguro(vista)) {
            Toast.makeText(activity, R.string.enlace_invalido, Toast.LENGTH_SHORT).show()
            return
        }
        try {
            val solicitud = DownloadManager.Request(Uri.parse(Enlaces.urlDescarga(vista)))
                .setTitle(titulo.ifBlank { "Artículo UTEQ" })
                .setMimeType("application/pdf")
                .setNotificationVisibility(
                    DownloadManager.Request.VISIBILITY_VISIBLE_NOTIFY_COMPLETED
                )
                .setDestinationInExternalPublicDir(
                    Environment.DIRECTORY_DOWNLOADS,
                    "UTEQ_${nombreSeguro(titulo)}_${System.currentTimeMillis() % 100000}.pdf"
                )
            val dm = activity.getSystemService(Context.DOWNLOAD_SERVICE) as DownloadManager
            pendientes.add(dm.enqueue(solicitud))
            mostrar(activity.getString(R.string.descarga_iniciada), null)
        } catch (e: Exception) {
            mostrar(activity.getString(R.string.descarga_error), null)
        }
    }

    private fun alTerminar(id: Long) {
        val dm = activity.getSystemService(Context.DOWNLOAD_SERVICE) as DownloadManager
        val exito = dm.query(DownloadManager.Query().setFilterById(id)).use { c ->
            c.moveToFirst() &&
                c.getInt(c.getColumnIndexOrThrow(DownloadManager.COLUMN_STATUS)) ==
                DownloadManager.STATUS_SUCCESSFUL
        }
        if (!exito) {
            mostrar(activity.getString(R.string.descarga_error), null)
            return
        }
        mostrar(activity.getString(R.string.descarga_lista), dm.getUriForDownloadedFile(id))
    }

    private fun mostrar(mensaje: String, abrir: Uri?) {
        val raiz = activity.findViewById<View>(android.R.id.content)
        val sb = Snackbar.make(raiz, mensaje, Snackbar.LENGTH_LONG)
        if (abrir != null) sb.setAction(R.string.abrir) { abrirPdf(abrir) }
        sb.show()
    }

    private fun abrirPdf(uri: Uri) {
        val i = Intent(Intent.ACTION_VIEW)
            .setDataAndType(uri, "application/pdf")
            .addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        try {
            activity.startActivity(i)
        } catch (e: ActivityNotFoundException) {
            Toast.makeText(activity, R.string.sin_visor_pdf, Toast.LENGTH_LONG).show()
        }
    }

    private fun nombreSeguro(titulo: String): String =
        titulo.replace(Regex("[^A-Za-z0-9]+"), "_").trim('_').take(40).ifEmpty { "articulo" }

    private companion object {
        /** Sobrevive a rotaciones para no perder el aviso de descargas en curso. */
        val pendientes = mutableSetOf<Long>()
    }
}
