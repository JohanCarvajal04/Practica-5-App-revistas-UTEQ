package com.uteq.software.app_revista_cientifica_uteq.api

import android.content.Context
import com.android.volley.AuthFailureError
import com.android.volley.DefaultRetryPolicy
import com.android.volley.NoConnectionError
import com.android.volley.ParseError
import com.android.volley.Request
import com.android.volley.RequestQueue
import com.android.volley.ServerError
import com.android.volley.TimeoutError
import com.android.volley.VolleyError
import com.android.volley.toolbox.StringRequest
import com.android.volley.toolbox.Volley
import org.json.JSONArray

/**
 * Servicio REST centralizado con Volley.
 * Una sola cola de peticiones para las tres pantallas y mensajes de error amigables.
 */
object Api {

    private const val BASE = "https://revistas.uteq.edu.ec/ws/"

    private var cola: RequestQueue? = null

    private fun queue(c: Context) = cola ?: Volley.newRequestQueue(
        c.applicationContext
    ).also { cola = it }

    fun get(
        c: Context,
        tag: Any,
        ruta: String,
        ok: (JSONArray) -> Unit,
        fallo: (String) -> Unit
    ) {
        val req = StringRequest(
            Request.Method.GET,
            BASE + ruta,
            { texto ->
                try {
                    ok(JSONArray(texto.removePrefix("﻿").trim()))
                } catch (e: Exception) {
                    fallo("Respuesta JSON no válida")
                }
            },
            { error -> fallo(mensaje(error)) }
        )
        req.tag = tag
        req.retryPolicy = DefaultRetryPolicy(12000, 1, 1f)
        queue(c).add(req)
    }

    fun cancelar(c: Context, tag: Any) {
        queue(c).cancelAll(tag)
    }

    private fun mensaje(e: VolleyError): String = when (e) {
        is TimeoutError -> "Tiempo de espera agotado"
        is NoConnectionError -> "Sin conexión a Internet"
        is AuthFailureError -> "Acceso denegado (401/403)"
        is ServerError -> "Error del servidor: ${e.networkResponse?.statusCode ?: 500}"
        is ParseError -> "Respuesta no compatible"
        else -> "No se pudo consultar el servicio"
    }
}
