package com.melvin.downloader

import android.annotation.SuppressLint
import android.os.Bundle
import android.view.*
import android.view.inputmethod.EditorInfo
import android.webkit.*
import android.widget.*
import androidx.appcompat.app.AlertDialog
import androidx.fragment.app.Fragment
import com.google.android.material.switchmaterial.SwitchMaterial

class BrowserFragment : Fragment() {
    private lateinit var web: WebView
    private lateinit var urlBar: EditText
    private lateinit var blockedTv: TextView
    private var blocked = 0

    @SuppressLint("SetJavaScriptEnabled")
    override fun onCreateView(i: LayoutInflater, c: ViewGroup?, s: Bundle?): View {
        val v = i.inflate(R.layout.fragment_browser, c, false)
        web = v.findViewById(R.id.web); urlBar = v.findViewById(R.id.urlBar)
        blockedTv = v.findViewById(R.id.blocked)
        val bar = v.findViewById<ProgressBar>(R.id.pageProgress)
        v.findViewById<SwitchMaterial>(R.id.adSwitch).setOnCheckedChangeListener { _, on -> AdBlocker.enabled = on }
        web.settings.apply { javaScriptEnabled = true; domStorageEnabled = true; builtInZoomControls = true; displayZoomControls = false }
        web.webViewClient = object : WebViewClient() {
            override fun shouldInterceptRequest(view: WebView, r: WebResourceRequest): WebResourceResponse? {
                if (AdBlocker.isBlocked(r.url.toString())) {
                    view.post { blocked++; blockedTv.text = "Blocked: $blocked" }
                    return WebResourceResponse("text/plain", "utf-8", java.io.ByteArrayInputStream(ByteArray(0)))
                }
                return null
            }
            override fun onPageFinished(view: WebView, url: String) { urlBar.setText(url) }
        }
        web.webChromeClient = object : WebChromeClient() {
            override fun onProgressChanged(view: WebView, p: Int) {
                bar.visibility = if (p < 100) View.VISIBLE else View.GONE; bar.progress = p
            }
        }
        web.setDownloadListener { url, ua, cd, mime, _ ->
            val name = URLUtil.guessFileName(url, cd, mime)
            AlertDialog.Builder(requireContext()).setTitle("Download with Melvin?").setMessage(name)
                .setPositiveButton("Download") { _, _ ->
                    Downloader.enqueue(requireContext(), url, ua, mime, cd)
                    (activity as? MainActivity)?.showDownloads()
                }.setNegativeButton("Cancel", null).show()
        }
        v.findViewById<View>(R.id.goBtn).setOnClickListener { go() }
        urlBar.setOnEditorActionListener { _, a, _ -> if (a == EditorInfo.IME_ACTION_GO) { go(); true } else false }
        web.loadUrl("https://duckduckgo.com")
        return v
    }

    private fun go() {
        val t = urlBar.text.toString().trim()
        val u = when {
            t.startsWith("http://") || t.startsWith("https://") -> t
            t.contains(".") && !t.contains(" ") -> "https://$t"
            else -> "https://duckduckgo.com/?q=" + java.net.URLEncoder.encode(t, "UTF-8")
        }
        web.loadUrl(u)
    }

    fun goBack(): Boolean = if (web.canGoBack()) { web.goBack(); true } else false
}
