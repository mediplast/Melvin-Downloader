package com.melvin.downloader

object AdBlocker {
    var enabled = true
    private val domains = listOf(
        "doubleclick.net", "googlesyndication.com", "googleadservices.com", "google-analytics.com",
        "googletagmanager.com", "adservice.google.com", "adnxs.com", "taboola.com", "outbrain.com",
        "popads.net", "propellerads.com", "exoclick.com", "juicyads.com", "adsterra.com", "mgid.com",
        "revcontent.com", "pubmatic.com", "rubiconproject.com", "openx.net", "criteo.com", "scorecardresearch.com",
        "moatads.com", "amazon-adsystem.com", "adform.net", "ads.yahoo.com",
        "hotjar.com", "zedo.com", "smartadserver.com", "onclickads.net", "clickadu.com", "hilltopads.net"
    )
    fun isBlocked(url: String): Boolean {
        if (!enabled) return false
        val host = android.net.Uri.parse(url).host ?: return false
        return domains.any { host == it || host.endsWith(".$it") }
    }
}
