package com.albertberbesi.kinetta

import android.annotation.SuppressLint
import android.content.Intent
import android.graphics.Color
import android.net.Uri
import android.os.Bundle
import android.view.View
import android.webkit.*
import androidx.activity.ComponentActivity
import androidx.activity.OnBackPressedCallback
import androidx.activity.result.contract.ActivityResultContracts

/**
 * Kinetta para Android: abre la web de Kinetta a pantalla completa.
 * - Conserva el plan, el progreso y los ajustes (almacenamiento local del navegador interno).
 * - Botón "atrás" del celular navega dentro de la app.
 * - Permite elegir archivos (importar animaciones .fbx/.glb o fotos).
 * - Los enlaces externos se abren en el navegador.
 */
class MainActivity : ComponentActivity() {

    private lateinit var web: WebView
    private var fileCallback: ValueCallback<Array<Uri>>? = null

    private val pickFiles = registerForActivityResult(ActivityResultContracts.GetMultipleContents()) { uris ->
        fileCallback?.onReceiveValue(uris.toTypedArray())
        fileCallback = null
    }

    @SuppressLint("SetJavaScriptEnabled")
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        web = WebView(this).apply {
            isVerticalScrollBarEnabled = false
            isHorizontalScrollBarEnabled = false
            overScrollMode = android.view.View.OVER_SCROLL_NEVER
            setOnLongClickListener { true }
            isLongClickable = false
            setBackgroundColor(Color.parseColor("#0E1211"))
            setLayerType(View.LAYER_TYPE_HARDWARE, null)
        }
        setContentView(web)

        with(web.settings) {
            javaScriptEnabled = true
            domStorageEnabled = true          // guarda el progreso (localStorage / IndexedDB)
            databaseEnabled = true
            mediaPlaybackRequiresUserGesture = false
            loadWithOverviewMode = true
            useWideViewPort = true
            allowFileAccess = true
            cacheMode = WebSettings.LOAD_DEFAULT
        }
        CookieManager.getInstance().setAcceptCookie(true)

        web.webViewClient = object : WebViewClient() {
            override fun shouldOverrideUrlLoading(view: WebView, req: WebResourceRequest): Boolean {
                val url = req.url
                // Todo lo de Atella se queda dentro de la app; lo demás abre el navegador.
                return if (url.host?.endsWith(HOST) == true) false
                else { runCatching { startActivity(Intent(Intent.ACTION_VIEW, url)) }; true }
            }
        }
        web.webChromeClient = object : WebChromeClient() {
            override fun onShowFileChooser(view: WebView, cb: ValueCallback<Array<Uri>>, params: FileChooserParams): Boolean {
                fileCallback?.onReceiveValue(null)
                fileCallback = cb
                val type = params.acceptTypes.firstOrNull { it.isNotBlank() && it.contains("/") } ?: "*/*"
                return runCatching { pickFiles.launch(type); true }.getOrElse { fileCallback = null; false }
            }
        }

        onBackPressedDispatcher.addCallback(this, object : OnBackPressedCallback(true) {
            override fun handleOnBackPressed() {
                if (web.canGoBack()) web.goBack() else finish()
            }
        })

        if (savedInstanceState != null) web.restoreState(savedInstanceState) else web.loadUrl(START_URL)
    }

    override fun onSaveInstanceState(outState: Bundle) {
        super.onSaveInstanceState(outState)
        web.saveState(outState)
    }

    override fun onPause() { super.onPause(); CookieManager.getInstance().flush(); web.onPause() }
    override fun onResume() { super.onResume(); web.onResume() }

    companion object {
        const val HOST = "albertberbesi.com"
        const val START_URL = "https://atella.albertberbesi.com/apps/labs/kinetta.html"
    }
}
