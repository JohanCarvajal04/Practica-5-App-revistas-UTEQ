package com.uteq.software.app_revista_cientifica_uteq

import android.graphics.Bitmap
import android.os.Bundle
import android.view.View
import android.webkit.WebResourceError
import android.webkit.WebResourceRequest
import android.webkit.WebView
import android.webkit.WebViewClient
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.google.android.material.appbar.MaterialToolbar
import com.google.android.material.progressindicator.LinearProgressIndicator
import com.uteq.software.app_revista_cientifica_uteq.utils.Enlaces
import com.uteq.software.app_revista_cientifica_uteq.utils.aplicarInsets

/**
 * Visor de la galerada HTML. Carga el contenido "inline" de OJS (sin la
 * página envoltorio). JavaScript y acceso a archivos permanecen deshabilitados:
 * la galerada es HTML estático y no los necesita.
 */
class HtmlActivity : AppCompatActivity() {

    private lateinit var web: WebView

    override fun onCreate(b: Bundle?) {
        super.onCreate(b)
        val url = intent.getStringExtra("url").orEmpty()
        if (!Enlaces.seguro(url)) {
            finish()
            return
        }

        setContentView(R.layout.activity_html)
        val barra = findViewById<MaterialToolbar>(R.id.barra)
        val progreso = findViewById<LinearProgressIndicator>(R.id.progreso)
        barra.title = intent.getStringExtra("titulo").orEmpty()
        barra.setNavigationOnClickListener { finish() }
        findViewById<View>(R.id.raiz).aplicarInsets(arriba = barra)

        web = findViewById(R.id.web)
        web.settings.apply {
            javaScriptEnabled = false
            allowFileAccess = false
            allowContentAccess = false
            setSupportZoom(true)
            builtInZoomControls = true
            displayZoomControls = false
            useWideViewPort = true
            loadWithOverviewMode = true
        }
        web.webViewClient = object : WebViewClient() {
            override fun shouldOverrideUrlLoading(
                view: WebView,
                request: WebResourceRequest
            ) = !Enlaces.seguro(request.url.toString())

            override fun onPageStarted(view: WebView, u: String?, f: Bitmap?) {
                progreso.visibility = View.VISIBLE
            }

            override fun onPageFinished(view: WebView, u: String?) {
                progreso.visibility = View.INVISIBLE
            }

            override fun onReceivedError(
                view: WebView,
                request: WebResourceRequest,
                error: WebResourceError
            ) {
                if (request.isForMainFrame) {
                    progreso.visibility = View.INVISIBLE
                    Toast.makeText(
                        this@HtmlActivity, R.string.error_pagina, Toast.LENGTH_LONG
                    ).show()
                }
            }
        }
        web.loadUrl(Enlaces.urlHtmlInline(url))
    }

    override fun onDestroy() {
        if (::web.isInitialized) {
            web.stopLoading()
            web.destroy()
        }
        super.onDestroy()
    }
}
