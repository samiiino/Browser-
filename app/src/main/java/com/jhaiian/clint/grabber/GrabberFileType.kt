package com.jhaiian.clint.grabber

import android.content.SharedPreferences
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Android
import androidx.compose.material.icons.rounded.Category
import androidx.compose.material.icons.rounded.CloudDownload
import androidx.compose.material.icons.rounded.Description
import androidx.compose.material.icons.rounded.FolderZip
import androidx.compose.material.icons.rounded.Image
import androidx.compose.material.icons.rounded.MusicNote
import androidx.compose.material.icons.rounded.SelectAll
import androidx.compose.material.icons.rounded.Subtitles
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material.icons.rounded.Videocam
import androidx.compose.ui.graphics.vector.ImageVector
import com.jhaiian.clint.R
import com.jhaiian.clint.downloads.DownloadCategories
import com.jhaiian.clint.downloads.LibraryViewMode
import com.jhaiian.clint.util.BoolPref
import com.jhaiian.clint.util.IntPref
import com.jhaiian.clint.util.StringPref
import com.jhaiian.clint.util.get
import com.jhaiian.clint.util.set

private val SUBTITLE_EXTENSIONS = setOf("srt", "vtt", "ass", "sub", "ssa", "sbv", "smi")

internal enum class GrabberFileType(val id: String, val extensions: Set<String>, val defaultEnabled: Boolean) {
    VIDEO("video", DownloadCategories.VIDEO_EXTENSIONS - SUBTITLE_EXTENSIONS, true),
    SUBTITLE("subtitle", SUBTITLE_EXTENSIONS, true),
    AUDIO("audio", DownloadCategories.AUDIO_EXTENSIONS, true),
    IMAGE("image", DownloadCategories.IMAGE_EXTENSIONS, true),
    DOCUMENT("document", DownloadCategories.DOCUMENT_EXTENSIONS, true),
    COMPRESSED("compressed", DownloadCategories.ARCHIVE_EXTENSIONS, true),
    PROGRAM("program", DownloadCategories.APP_EXTENSIONS, true),
    TORRENT("torrent", setOf("torrent"), false),
    OTHER("other", emptySet(), false),
    ALL("all", emptySet(), false),
    CUSTOM("custom", emptySet(), false);

    companion object {
        val GROUP_ORDER: List<GrabberFileType> = listOf(
            VIDEO, SUBTITLE, AUDIO, IMAGE, DOCUMENT, COMPRESSED, PROGRAM, TORRENT, CUSTOM, OTHER
        )

        fun fromId(id: String): GrabberFileType? = entries.firstOrNull { it.id == id }

        fun forExtension(extension: String): GrabberFileType? =
            entries.firstOrNull { extension in it.extensions }
    }
}

internal fun GrabberFileType.icon(): ImageVector = when (this) {
    GrabberFileType.VIDEO -> Icons.Rounded.Videocam
    GrabberFileType.SUBTITLE -> Icons.Rounded.Subtitles
    GrabberFileType.AUDIO -> Icons.Rounded.MusicNote
    GrabberFileType.IMAGE -> Icons.Rounded.Image
    GrabberFileType.DOCUMENT -> Icons.Rounded.Description
    GrabberFileType.COMPRESSED -> Icons.Rounded.FolderZip
    GrabberFileType.PROGRAM -> Icons.Rounded.Android
    GrabberFileType.TORRENT -> Icons.Rounded.CloudDownload
    GrabberFileType.OTHER -> Icons.Rounded.Category
    GrabberFileType.ALL -> Icons.Rounded.SelectAll
    GrabberFileType.CUSTOM -> Icons.Rounded.Tune
}

internal fun GrabberFileType.labelRes(): Int = when (this) {
    GrabberFileType.VIDEO -> R.string.downloads_type_video
    GrabberFileType.SUBTITLE -> R.string.video_player_subtitles
    GrabberFileType.AUDIO -> R.string.downloads_type_audio
    GrabberFileType.IMAGE -> R.string.downloads_type_image
    GrabberFileType.DOCUMENT -> R.string.downloads_type_document
    GrabberFileType.COMPRESSED -> R.string.downloads_type_archive
    GrabberFileType.PROGRAM -> R.string.downloads_type_app
    GrabberFileType.TORRENT -> R.string.grabber_type_torrent
    GrabberFileType.OTHER -> R.string.grabber_group_other
    GrabberFileType.ALL -> R.string.grabber_type_all
    GrabberFileType.CUSTOM -> R.string.grabber_type_custom
}

internal fun parseGrabberExtensions(raw: String): Set<String> =
    raw.split(',', ';', ' ', '\n', '\t')
        .map { it.trim().removePrefix(".").lowercase() }
        .filter { it.isNotEmpty() }
        .toSet()

internal object GrabberPrefs {
    val DEPTH = IntPref("grabber_depth", 1)
    val FULL_NAMES = BoolPref("grabber_full_names", false)
    val GROUP_BY_TYPE = BoolPref("grabber_group_by_type", true)
    val HIDE_DOWNLOADED = BoolPref("grabber_hide_downloaded", false)
    val VIEW_MODE = StringPref("grabber_view_mode", LibraryViewMode.LIST_SMALL.key)
    val CUSTOM_EXTENSIONS = StringPref("grabber_custom_extensions", "")
    val TYPES = StringPref(
        "grabber_types",
        GrabberFileType.entries.filter { it.defaultEnabled }.joinToString(",") { it.id }
    )

    const val MIN_DEPTH = 1
    const val MAX_DEPTH = 3

    fun readTypes(prefs: SharedPreferences): Set<GrabberFileType> =
        prefs[TYPES].split(',').mapNotNull { GrabberFileType.fromId(it) }.toSet()

    fun writeTypes(prefs: SharedPreferences, types: Set<GrabberFileType>) {
        prefs[TYPES] = types.joinToString(",") { it.id }
    }
}
