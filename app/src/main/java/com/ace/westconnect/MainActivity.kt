package com.ace.westconnect

import android.app.Activity
import android.content.Intent
import android.graphics.Color
import android.net.Uri
import android.os.Bundle
import android.view.ViewGroup
import android.webkit.ValueCallback
import android.webkit.WebChromeClient
import android.webkit.WebResourceRequest
import android.webkit.WebSettings
import android.webkit.WebView
import android.webkit.WebViewClient
import android.widget.Button
import android.widget.LinearLayout
import android.widget.TextView

class MainActivity : Activity() {

    private var web: WebView? = null
    private var fileCallback: ValueCallback<Array<Uri>>? = null
    private val fileRequest = 4100

    private val site = "https://amkderb.github.io/westconnect/"
    private val siteHost = "amkderb.github.io"

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val view: WebView? = try {
            WebView(this).also { web = it }
        } catch (e: Throwable) {
            null
        }

        if (view == null) {
            showNoWebView()
            return
        }

        view.setBackgroundColor(Color.parseColor("#080a10"))
        setContentView(
            view,
            ViewGroup.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.MATCH_PARENT
            )
        )

        val s: WebSettings = view.settings
        s.javaScriptEnabled = true
        s.domStorageEnabled = true
        s.databaseEnabled = true
        s.allowFileAccess = true
        s.mediaPlaybackRequiresUserGesture = false
        s.cacheMode = WebSettings.LOAD_DEFAULT
        s.userAgentString = s.userAgentString + " WestConnectApp/1.1"

        view.webViewClient = object : WebViewClient() {
            override fun shouldOverrideUrlLoading(
                v: WebView?,
                request: WebResourceRequest?
            ): Boolean {
                val url = request?.url ?: return false
                val host = url.host ?: return false
                if (host == siteHost) return false
                try {
                    startActivity(Intent(Intent.ACTION_VIEW, url))
                } catch (e: Exception) {
                }
                return true
            }
        }

        view.webChromeClient = object : WebChromeClient() {
            override fun onShowFileChooser(
                v: WebView?,
                callback: ValueCallback<Array<Uri>>?,
                params: FileChooserParams?
            ): Boolean {
                fileCallback?.onReceiveValue(null)
                fileCallback = callback
                val intent = Intent(Intent.ACTION_GET_CONTENT)
                intent.addCategory(Intent.CATEGORY_OPENABLE)
                intent.type = "*/*"
                return try {
                    startActivityForResult(Intent.createChooser(intent, "Pick a file"), fileRequest)
                    true
                } catch (e: Exception) {
                    fileCallback = null
                    false
                }
            }
        }

        if (savedInstanceState == null) view.loadUrl(site) else view.restoreState(savedInstanceState)
    }

    private fun showNoWebView() {
        val col = LinearLayout(this)
        col.orientation = LinearLayout.VERTICAL
        col.setBackgroundColor(Color.parseColor("#080a10"))
        col.setPadding(48, 160, 48, 48)

        val title = TextView(this)
        title.text = "WestConnect"
        title.setTextColor(Color.parseColor("#eef1f7"))
        title.textSize = 26f
        col.addView(title)

        val msg = TextView(this)
        msg.text = "This phone has no system WebView, which the app needs. Open WestConnect in your browser instead."
        msg.setTextColor(Color.parseColor("#8b93a7"))
        msg.textSize = 15f
        col.addView(msg)

        val btn = Button(this)
        btn.text = "Open in the browser"
        btn.setOnClickListener {
            try {
                startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(site)))
            } catch (e: Exception) {
            }
            finish()
        }
        col.addView(btn)

        setContentView(col)
    }

    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        if (requestCode == fileRequest) {
            var results: Array<Uri>? = null
            if (resultCode == RESULT_OK && data != null) {
                val clip = data.clipData
                if (clip != null) {
                    val list = ArrayList<Uri>()
                    for (i in 0 until clip.itemCount) list.add(clip.getItemAt(i).uri)
                    results = list.toTypedArray()
                } else {
                    data.data?.let { results = arrayOf(it) }
                }
            }
            fileCallback?.onReceiveValue(results)
            fileCallback = null
            return
        }
        super.onActivityResult(requestCode, resultCode, data)
    }

    override fun onBackPressed() {
        val w = web
        if (w != null && w.canGoBack()) w.goBack() else super.onBackPressed()
    }

    override fun onSaveInstanceState(outState: Bundle) {
        super.onSaveInstanceState(outState)
        web?.saveState(outState)
    }

    override fun onDestroy() {
        web?.destroy()
        super.onDestroy()
    }
}
