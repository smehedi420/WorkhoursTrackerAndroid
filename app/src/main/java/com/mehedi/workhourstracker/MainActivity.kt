package com.mehedi.workhourstracker

import android.app.Activity
import android.os.Bundle
import android.print.PrintManager
import android.webkit.*
import android.print.PrintAttributes
import android.print.PrintDocumentAdapter
import android.webkit.JavascriptInterface
import android.content.Context
import android.view.View
import android.view.WindowManager

class MainActivity : Activity() {
    private lateinit var webView: WebView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        window.setSoftInputMode(WindowManager.LayoutParams.SOFT_INPUT_ADJUST_RESIZE)
        webView = WebView(this)
        webView.setBackgroundColor(android.graphics.Color.WHITE)
        webView.settings.apply {
            javaScriptEnabled = true
            domStorageEnabled = true
            databaseEnabled = true
            allowFileAccess = true
            allowContentAccess = true
            setSupportZoom(false)
        }
        webView.addJavascriptInterface(object {
            @JavascriptInterface
            fun printReport() {
                runOnUiThread {
                    val printManager = getSystemService(Context.PRINT_SERVICE) as PrintManager
                    val adapter = webView.createPrintDocumentAdapter("Work Hours Report")
                    printManager.print(
                        "Work Hours Report",
                        adapter,
                        PrintAttributes.Builder()
                            .setMediaSize(PrintAttributes.MediaSize.ISO_A4)
                            .setResolution(PrintAttributes.Resolution("pdf", "pdf", 300, 300))
                            .setMinMargins(PrintAttributes.Margins.NO_MARGINS)
                            .build()
                    )
                }
            }
        }, "AndroidPrint")
        webView.webViewClient = WebViewClient()
        webView.webChromeClient = WebChromeClient()
        webView.setDownloadListener { url, _, _, _, _ ->
            // File exports are handled by the browser UI where supported.
            if (url.startsWith("blob:")) webView.evaluateJavascript("window.open('$url')", null)
        }
        webView.setLayerType(View.LAYER_TYPE_HARDWARE, null)
        setContentView(webView)
        webView.loadUrl("file:///android_asset/index.html")
    }

    override fun onBackPressed() {
        if (webView.canGoBack()) webView.goBack() else super.onBackPressed()
    }
}
