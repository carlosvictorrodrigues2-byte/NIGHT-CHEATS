package com.nightcheats.app

import android.app.Activity
import android.os.Bundle
import android.webkit.JavascriptInterface
import android.webkit.WebChromeClient
import android.webkit.WebView
import android.webkit.WebViewClient
import android.widget.Toast

class MainActivity : Activity() {

    private lateinit var webView: WebView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        webView = WebView(this)
        setContentView(webView)

        webView.settings.javaScriptEnabled = true
        webView.settings.domStorageEnabled = true
        webView.webViewClient = WebViewClient()
        webView.webChromeClient = WebChromeClient()

        // A interface JavaScript é exposta apenas ao HTML local empacotado no APK.
        webView.addJavascriptInterface(GameLauncher(this), "NightCheats")
        webView.loadUrl("file:///android_asset/index.html")
    }

    override fun onBackPressed() {
        if (::webView.isInitialized && webView.canGoBack()) {
            webView.goBack()
        } else {
            super.onBackPressed()
        }
    }

    private class GameLauncher(private val activity: Activity) {
        @JavascriptInterface
        fun openGame(packageName: String) {
            activity.runOnUiThread {
                val allowedPackages = setOf(
                    "com.dts.freefireth",
                    "com.dts.freefiremax"
                )

                if (packageName !in allowedPackages) {
                    Toast.makeText(activity, "Aplicativo não autorizado.", Toast.LENGTH_SHORT).show()
                    return@runOnUiThread
                }

                val launchIntent = activity.packageManager.getLaunchIntentForPackage(packageName)
                if (launchIntent != null) {
                    activity.startActivity(launchIntent)
                } else {
                    Toast.makeText(
                        activity,
                        "Esse jogo não foi encontrado instalado.",
                        Toast.LENGTH_LONG
                    ).show()
                }
            }
        }
    }
}
