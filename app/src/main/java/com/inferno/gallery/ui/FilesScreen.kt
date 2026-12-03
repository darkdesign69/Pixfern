package com.inferno.gallery.ui

import android.content.Intent
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.fragment.compose.AndroidFragment
import me.zhanghai.android.files.filelist.FileListFragment
import me.zhanghai.android.files.util.putArgs

/**
 * Files tab: Material Files' browser hosted as a fragment inside the Compose nav graph, so the
 * dock stays on screen. MainActivity must stay an AppCompatActivity with a Theme.MaterialFiles-based theme.
 * shortcut: the open folder resets when you leave the tab; keep the fragment alive if that bothers you.
 */
@Composable
fun FilesScreen(contentPadding: PaddingValues, modifier: Modifier = Modifier) {
    val args = remember { android.os.Bundle().putArgs(FileListFragment.Args(Intent(Intent.ACTION_MAIN))) }
    AndroidFragment<FileListFragment>(
        modifier = modifier
            .fillMaxSize()
            .padding(bottom = contentPadding.calculateBottomPadding()),
        arguments = args
    )
}
