package com.melvin.downloader

import android.Manifest
import android.os.Build
import android.os.Bundle
import androidx.activity.OnBackPressedCallback
import androidx.appcompat.app.AppCompatActivity
import androidx.core.app.ActivityCompat
import com.google.android.material.bottomnavigation.BottomNavigationView

class MainActivity : AppCompatActivity() {
    private val downloads = DownloadsFragment()
    private val browser = BrowserFragment()
    private lateinit var nav: BottomNavigationView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(null)
        setContentView(R.layout.activity_main)
        if (Build.VERSION.SDK_INT >= 33)
            ActivityCompat.requestPermissions(this, arrayOf(Manifest.permission.POST_NOTIFICATIONS), 1)
        supportFragmentManager.beginTransaction()
            .add(R.id.container, browser).hide(browser)
            .add(R.id.container, downloads).commit()
        nav = findViewById(R.id.bottom_nav)
        nav.setOnItemSelectedListener {
            show(it.itemId == R.id.nav_browser)
            true
        }
        onBackPressedDispatcher.addCallback(this, object : OnBackPressedCallback(true) {
            override fun handleOnBackPressed() {
                if (browser.isVisible && browser.goBack()) return
                finish()
            }
        })
    }

    private fun show(b: Boolean) {
        supportFragmentManager.beginTransaction().apply {
            if (b) { hide(downloads); show(browser) } else { hide(browser); show(downloads) }
        }.commit()
    }

    fun showDownloads() { nav.selectedItemId = R.id.nav_downloads }
}
