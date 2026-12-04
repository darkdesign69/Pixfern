package me.zhanghai.android.files.apps

import android.content.ContentUris
import android.content.Intent
import android.content.pm.ApplicationInfo
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.provider.MediaStore
import android.provider.Settings
import android.text.format.Formatter
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageButton
import android.widget.ImageView
import android.widget.PopupMenu
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.widget.Toolbar
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import coil.dispose
import coil.load
import com.google.android.material.tabs.TabLayout
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import me.zhanghai.android.files.R
import me.zhanghai.android.files.app.AppActivity
import java.io.File

/** Pixfern: Apps screen with Installed apps / System apps / APK install files tabs. */
class AppsActivity : AppActivity() {
    private lateinit var tabs: TabLayout
    private lateinit var recyclerView: RecyclerView
    private lateinit var progress: View
    private lateinit var empty: View
    private val adapter = RowAdapter(::onRowClick, ::onRowMore)

    private var installed = emptyList<Row>()
    private var system = emptyList<Row>()
    private var apks = emptyList<Row>()
    private var loaded = false

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.apps_activity)
        val toolbar = findViewById<Toolbar>(R.id.toolbar)
        setSupportActionBar(toolbar)
        supportActionBar?.setDisplayHomeAsUpEnabled(true)
        setTitle(R.string.navigation_apps)

        tabs = findViewById(R.id.tabs)
        recyclerView = findViewById(R.id.recycler_view)
        progress = findViewById(R.id.progress)
        empty = findViewById(R.id.empty)
        recyclerView.adapter = adapter

        tabs.addTab(tabs.newTab().setText(R.string.apps_tab_installed))
        tabs.addTab(tabs.newTab().setText(R.string.apps_tab_system))
        tabs.addTab(tabs.newTab().setText(R.string.apps_tab_apks))
        tabs.addOnTabSelectedListener(object : TabLayout.OnTabSelectedListener {
            override fun onTabSelected(tab: TabLayout.Tab) = showTab()
            override fun onTabUnselected(tab: TabLayout.Tab) {}
            override fun onTabReselected(tab: TabLayout.Tab) {}
        })
        tabs.getTabAt(savedInstanceState?.getInt(STATE_TAB) ?: 0)?.select()
        load()
    }

    override fun onSaveInstanceState(outState: Bundle) {
        super.onSaveInstanceState(outState)
        outState.putInt(STATE_TAB, tabs.selectedTabPosition)
    }

    override fun onRestart() {
        super.onRestart()
        load() // an app may have been uninstalled or an APK installed
    }

    private fun load() {
        if (!loaded) progress.visibility = View.VISIBLE
        lifecycleScope.launch {
            val (user, sys) = withContext(Dispatchers.IO) { loadApps() }
            val files = withContext(Dispatchers.IO) { loadApks() }
            installed = user
            system = sys
            apks = files
            loaded = true
            progress.visibility = View.GONE
            showTab()
        }
    }

    private fun showTab() {
        val rows = when (tabs.selectedTabPosition) {
            1 -> system
            2 -> apks
            else -> installed
        }
        adapter.submitList(rows)
        empty.visibility = if (loaded && rows.isEmpty()) View.VISIBLE else View.GONE
    }

    private fun loadApps(): Pair<List<Row>, List<Row>> {
        val pm = packageManager
        val infos = if (Build.VERSION.SDK_INT >= 33) {
            pm.getInstalledApplications(PackageManager.ApplicationInfoFlags.of(0))
        } else {
            @Suppress("DEPRECATION")
            pm.getInstalledApplications(0)
        }
        val rows = infos.map { info ->
            Row(
                key = info.packageName,
                title = pm.getApplicationLabel(info).toString(),
                subtitle = Formatter.formatFileSize(this, File(info.sourceDir).length()) +
                    " • " + info.packageName,
                info = info,
                isSystem = info.flags and ApplicationInfo.FLAG_SYSTEM != 0
            )
        }.sortedBy { it.title.lowercase() }
        val (sys, user) = rows.partition { it.isSystem }
        return user to sys
    }

    private fun loadApks(): List<Row> {
        val result = mutableListOf<Row>()
        val base = MediaStore.Files.getContentUri("external")
        @Suppress("DEPRECATION")
        val projection = arrayOf(
            MediaStore.Files.FileColumns._ID,
            MediaStore.Files.FileColumns.DISPLAY_NAME,
            MediaStore.Files.FileColumns.SIZE,
            MediaStore.Files.FileColumns.DATA
        )
        val selection = "${MediaStore.Files.FileColumns.MIME_TYPE} = ? OR " +
            "${MediaStore.Files.FileColumns.DISPLAY_NAME} LIKE ?"
        val args = arrayOf("application/vnd.android.package-archive", "%.apk")
        try {
            contentResolver.query(
                base, projection, selection, args,
                "${MediaStore.Files.FileColumns.DATE_MODIFIED} DESC"
            )?.use { c ->
                while (c.moveToNext()) {
                    val size = c.getLong(2)
                    if (size <= 0) continue
                    val path = c.getString(3).orEmpty()
                    result += Row(
                        key = "apk:" + c.getLong(0),
                        title = c.getString(1) ?: File(path).name,
                        subtitle = Formatter.formatFileSize(this, size) + " • " +
                            (File(path).parent ?: ""),
                        apkUri = ContentUris.withAppendedId(base, c.getLong(0))
                    )
                }
            }
        } catch (e: Exception) {
            // No access to MediaStore files: show an empty list.
        }
        return result
    }

    private fun onRowClick(row: Row) {
        if (row.apkUri != null) install(row.apkUri) else appInfo(row)
    }

    private fun onRowMore(row: Row, anchor: View) {
        val menu = PopupMenu(this, anchor)
        if (row.apkUri != null) {
            menu.menu.add(0, ID_INSTALL, 0, R.string.apps_install)
        } else {
            if (packageManager.getLaunchIntentForPackage(row.info!!.packageName) != null) {
                menu.menu.add(0, ID_OPEN, 0, R.string.apps_open)
            }
            menu.menu.add(0, ID_INFO, 1, R.string.apps_info)
            if (!row.isSystem) menu.menu.add(0, ID_UNINSTALL, 2, R.string.apps_uninstall)
        }
        menu.setOnMenuItemClickListener {
            when (it.itemId) {
                ID_INSTALL -> install(row.apkUri!!)
                ID_OPEN -> start(packageManager.getLaunchIntentForPackage(row.info!!.packageName))
                ID_INFO -> appInfo(row)
                ID_UNINSTALL -> start(
                    Intent(Intent.ACTION_DELETE, Uri.parse("package:${row.info!!.packageName}"))
                )
            }
            true
        }
        menu.show()
    }

    private fun appInfo(row: Row) {
        start(
            Intent(
                Settings.ACTION_APPLICATION_DETAILS_SETTINGS,
                Uri.parse("package:${row.info!!.packageName}")
            )
        )
    }

    private fun install(uri: Uri) {
        start(
            Intent(Intent.ACTION_VIEW)
                .setDataAndType(uri, "application/vnd.android.package-archive")
                .addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        )
    }

    private fun start(intent: Intent?) {
        try {
            startActivity(intent ?: return)
        } catch (e: Exception) {
            Toast.makeText(this, R.string.apps_cannot_open, Toast.LENGTH_SHORT).show()
        }
    }

    data class Row(
        val key: String,
        val title: String,
        val subtitle: String,
        val info: ApplicationInfo? = null,
        val apkUri: Uri? = null,
        val isSystem: Boolean = false
    )

    private class RowAdapter(
        private val onClick: (Row) -> Unit,
        private val onMore: (Row, View) -> Unit
    ) : ListAdapter<Row, RowAdapter.Holder>(object : DiffUtil.ItemCallback<Row>() {
        override fun areItemsTheSame(a: Row, b: Row) = a.key == b.key
        override fun areContentsTheSame(a: Row, b: Row) = a.title == b.title && a.subtitle == b.subtitle
    }) {
        class Holder(view: View) : RecyclerView.ViewHolder(view) {
            val icon: ImageView = view.findViewById(R.id.icon)
            val title: TextView = view.findViewById(R.id.title)
            val subtitle: TextView = view.findViewById(R.id.subtitle)
            val more: ImageButton = view.findViewById(R.id.more)
        }

        override fun onCreateViewHolder(parent: ViewGroup, viewType: Int) =
            Holder(LayoutInflater.from(parent.context).inflate(R.layout.apps_item, parent, false))

        override fun onBindViewHolder(holder: Holder, position: Int) {
            val row = getItem(position)
            holder.title.text = row.title
            holder.subtitle.text = row.subtitle
            holder.icon.dispose()
            if (row.info != null) {
                holder.icon.clearColorFilter()
                holder.icon.load(row.info)
            } else {
                holder.icon.setImageResource(R.drawable.apps_icon_white_24dp)
                holder.icon.setColorFilter(holder.title.currentTextColor)
            }
            holder.itemView.setOnClickListener { onClick(row) }
            holder.more.setOnClickListener { onMore(row, it) }
        }
    }

    private companion object {
        const val STATE_TAB = "tab"
        const val ID_OPEN = 1
        const val ID_INFO = 2
        const val ID_UNINSTALL = 3
        const val ID_INSTALL = 4
    }
}
