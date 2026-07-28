package com.nobby.dashboard.web

import android.annotation.SuppressLint
import android.os.Bundle
import android.view.View
import android.webkit.WebChromeClient
import android.webkit.WebView
import android.webkit.WebViewClient
import android.widget.ProgressBar
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.widget.Toolbar
import android.graphics.Color
import android.view.animation.AccelerateDecelerateInterpolator
import com.nobby.dashboard.R

@SuppressLint("SetJavaScriptEnabled")
class WebViewActivity : AppCompatActivity() {

    private lateinit var webView: WebView
    private lateinit var progressBar: ProgressBar
    private lateinit var loadingOverlay: View
    private lateinit var loadingContent: View
    private lateinit var toolbar: Toolbar

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_web_view)

        toolbar = findViewById(R.id.webToolbar)
        progressBar = findViewById(R.id.progressBar)
        webView = findViewById(R.id.webView)
        loadingOverlay = findViewById(R.id.loadingOverlay)
        loadingContent = findViewById(R.id.loadingContent)

        setSupportActionBar(toolbar)
        supportActionBar?.apply {
            setDisplayHomeAsUpEnabled(true)
            title = intent.getStringExtra("title") ?: "Halaman"
        }

        toolbar.setTitleTextColor(Color.WHITE)
        toolbar.navigationIcon?.setTint(Color.WHITE)

        val url = intent.getStringExtra("url")
            ?: "https://nobby.bond/elearning/"

        loadingContent.animate()
            .alpha(1f)
            .scaleX(1f)
            .scaleY(1f)
            .setDuration(400)
            .setInterpolator(AccelerateDecelerateInterpolator())
            .start()

        loadingContent.animate()
            .scaleX(1.02f)
            .scaleY(1.02f)
            .setDuration(900)
            .setInterpolator(AccelerateDecelerateInterpolator())
            .withEndAction {
                loadingContent.animate()
                    .scaleX(1f)
                    .scaleY(1f)
                    .setDuration(900)
                    .start()
            }
            .start()

        webView.apply {

            alpha = 0f
            translationY = 30f

            settings.javaScriptEnabled = true
            settings.domStorageEnabled = true

            webChromeClient = object : WebChromeClient() {
                override fun onProgressChanged(view: WebView?, newProgress: Int) {

                    progressBar.progress = newProgress

                    if (newProgress < 100) {
                        progressBar.alpha = 1f
                    } else {
                        progressBar.animate().alpha(0f).setDuration(300).start()

                        // 🔥 HIDE LOADING
                        loadingOverlay.animate()
                            .alpha(0f)
                            .setDuration(400)
                            .withEndAction {
                                loadingOverlay.visibility = View.GONE
                            }
                            .start()
                    }
                }
            }

            webViewClient = object : WebViewClient() {
                override fun onPageFinished(view: WebView?, url: String?) {
                    view?.animate()
                        ?.alpha(1f)
                        ?.translationY(0f)
                        ?.setDuration(400)
                        ?.start()
                }
            }

            loadUrl(url)
        }
    }

    override fun onSupportNavigateUp(): Boolean {
        if (webView.canGoBack()) webView.goBack()
        else finish()
        return true
    }

    override fun onBackPressed() {
        if (webView.canGoBack()) webView.goBack()
        else super.onBackPressed()
    }
}