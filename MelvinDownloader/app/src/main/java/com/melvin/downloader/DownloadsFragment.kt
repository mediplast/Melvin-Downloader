package com.melvin.downloader

import android.app.DownloadManager
import android.content.Context
import android.content.Intent
import android.os.*
import android.text.format.Formatter
import android.view.*
import android.widget.*
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView

data class Item(val id: Long, val title: String, val status: Int, val done: Long, val total: Long, val mime: String?)

class DownloadsFragment : Fragment() {
    private val items = mutableListOf<Item>()
    private val handler = Handler(Looper.getMainLooper())
    private lateinit var dm: DownloadManager
    private lateinit var empty: TextView
    private val listAdapter = Adapter()

    private val poll = object : Runnable {
        override fun run() { refresh(); handler.postDelayed(this, 1000) }
    }

    override fun onCreateView(i: LayoutInflater, c: ViewGroup?, s: Bundle?): View {
        val v = i.inflate(R.layout.fragment_downloads, c, false)
        dm = requireContext().getSystemService(Context.DOWNLOAD_SERVICE) as DownloadManager
        empty = v.findViewById(R.id.empty)
        v.findViewById<RecyclerView>(R.id.list).apply {
            layoutManager = LinearLayoutManager(context); adapter = listAdapter
        }
        val input = v.findViewById<EditText>(R.id.urlInput)
        v.findViewById<View>(R.id.addBtn).setOnClickListener {
            val u = input.text.toString().trim()
            if (u.startsWith("http")) { Downloader.enqueue(requireContext(), u); input.setText("") }
            else Toast.makeText(context, "Enter a valid http(s) link", Toast.LENGTH_SHORT).show()
        }
        return v
    }

    override fun onResume() { super.onResume(); handler.post(poll) }
    override fun onPause() { super.onPause(); handler.removeCallbacks(poll) }
    override fun onHiddenChanged(hidden: Boolean) {
        super.onHiddenChanged(hidden)
        handler.removeCallbacks(poll); if (!hidden) handler.post(poll)
    }

    private fun refresh() {
        val list = mutableListOf<Item>()
        dm.query(DownloadManager.Query()).use { c ->
            while (c.moveToNext()) list.add(Item(
                c.getLong(c.getColumnIndexOrThrow(DownloadManager.COLUMN_ID)),
                c.getString(c.getColumnIndexOrThrow(DownloadManager.COLUMN_TITLE)) ?: "file",
                c.getInt(c.getColumnIndexOrThrow(DownloadManager.COLUMN_STATUS)),
                c.getLong(c.getColumnIndexOrThrow(DownloadManager.COLUMN_BYTES_DOWNLOADED_SO_FAR)),
                c.getLong(c.getColumnIndexOrThrow(DownloadManager.COLUMN_TOTAL_SIZE_BYTES)),
                c.getString(c.getColumnIndexOrThrow(DownloadManager.COLUMN_MEDIA_TYPE))))
        }
        items.clear(); items.addAll(list.reversed())
        empty.visibility = if (items.isEmpty()) View.VISIBLE else View.GONE
        listAdapter.notifyDataSetChanged()
    }

    inner class Adapter : RecyclerView.Adapter<Adapter.VH>() {
        inner class VH(v: View) : RecyclerView.ViewHolder(v) {
            val title: TextView = v.findViewById(R.id.title); val status: TextView = v.findViewById(R.id.status)
            val bar: ProgressBar = v.findViewById(R.id.progress)
            val open: View = v.findViewById(R.id.openBtn); val del: View = v.findViewById(R.id.delBtn)
        }
        override fun onCreateViewHolder(p: ViewGroup, t: Int) = VH(LayoutInflater.from(p.context).inflate(R.layout.item_download, p, false))
        override fun getItemCount() = items.size
        override fun onBindViewHolder(h: VH, pos: Int) {
            val d = items[pos]; val ctx = h.itemView.context
            h.title.text = d.title
            val pct = if (d.total > 0) (d.done * 100 / d.total).toInt() else 0
            h.bar.progress = if (d.status == DownloadManager.STATUS_SUCCESSFUL) 100 else pct
            val size = Formatter.formatFileSize(ctx, d.done) + if (d.total > 0) " / " + Formatter.formatFileSize(ctx, d.total) else ""
            h.status.text = when (d.status) {
                DownloadManager.STATUS_SUCCESSFUL -> "Completed • $size"
                DownloadManager.STATUS_FAILED -> "Failed"
                DownloadManager.STATUS_PAUSED -> "Paused • $size"
                DownloadManager.STATUS_PENDING -> "Waiting…"
                else -> "Downloading $pct% • $size"
            }
            h.open.visibility = if (d.status == DownloadManager.STATUS_SUCCESSFUL) View.VISIBLE else View.GONE
            h.open.setOnClickListener {
                val uri = dm.getUriForDownloadedFile(d.id)
                try {
                    ctx.startActivity(Intent(Intent.ACTION_VIEW).setDataAndType(uri, d.mime ?: "*/*").addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION or Intent.FLAG_ACTIVITY_NEW_TASK))
                } catch (e: Exception) { Toast.makeText(ctx, "No app can open this file", Toast.LENGTH_SHORT).show() }
            }
            h.del.setOnClickListener { dm.remove(d.id); refresh() }
        }
    }
}
