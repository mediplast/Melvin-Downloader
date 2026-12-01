package com.melvin.downloader

import android.app.DownloadManager
import android.content.Context
import android.net.Uri
import android.os.Environment
import android.webkit.CookieManager
import android.webkit.URLUtil

object Downloader {
    fun enqueue(ctx: Context, url: String, ua: String? = null, mime: String? = null, cd: String? = null): Long {
        val name = URLUtil.guessFileName(url, cd, mime)
        val req = DownloadManager.Request(Uri.parse(url))
            .setTitle(name)
            .setNotificationVisibility(DownloadManager.Request.VISIBILITY_VISIBLE_NOTIFY_COMPLETED)
            .setDestinationInExternalPublicDir(Environment.DIRECTORY_DOWNLOADS, "MelvinDownloader/$name")
        ua?.let { req.addRequestHeader("User-Agent", it) }
        CookieManager.getInstance().getCookie(url)?.let { req.addRequestHeader("Cookie", it) }
        mime?.let { req.setMimeType(it) }
        return (ctx.getSystemService(Context.DOWNLOAD_SERVICE) as DownloadManager).enqueue(req)
    }
}
