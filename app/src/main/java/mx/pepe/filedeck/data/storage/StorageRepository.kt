package mx.pepe.filedeck.data.storage

import android.content.Context
import android.os.Environment
import android.os.StatFs
import android.os.storage.StorageManager
import android.provider.MediaStore
import androidx.compose.ui.graphics.Color
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import mx.pepe.filedeck.domain.model.StorageSegment
import mx.pepe.filedeck.domain.model.StorageVolume
import java.io.File
import javax.inject.Inject
import javax.inject.Singleton

/** Enumerates storage volumes with real capacity/usage + a media breakdown. */
@Singleton
class StorageRepository @Inject constructor(
    @ApplicationContext private val context: Context,
) {
    suspend fun volumes(): List<StorageVolume> = withContext(Dispatchers.IO) {
        val list = ArrayList<StorageVolume>()
        val primary = Environment.getExternalStorageDirectory()
        if (primary != null && primary.exists()) {
            list += buildVolume("internal", "INT", "Interno", primary, breakdown = true)
        }
        removableRoot()?.let { sd ->
            list += buildVolume("sd", "SD", "Tarjeta SD", sd, breakdown = false)
        }
        list
    }

    private fun buildVolume(
        id: String, tag: String, label: String, root: File, breakdown: Boolean,
    ): StorageVolume {
        val stat = StatFs(root.path)
        val total = stat.blockCountLong * stat.blockSizeLong
        val available = stat.availableBlocksLong * stat.blockSizeLong
        val used = (total - available).coerceAtLeast(0)
        return StorageVolume(
            id = id, tag = tag, label = label, rootPath = root.absolutePath,
            totalBytes = total, usedBytes = used,
            segments = if (breakdown) segments(total, used) else usedOnly(total, used),
        )
    }

    /** Segments as fractions of total capacity, from real MediaStore sums. */
    private fun segments(total: Long, used: Long): List<StorageSegment> {
        if (total <= 0) return emptyList()
        val images = sumMedia(MediaStore.Images.Media.EXTERNAL_CONTENT_URI, MediaStore.Images.Media.SIZE)
        val videos = sumMedia(MediaStore.Video.Media.EXTERNAL_CONTENT_URI, MediaStore.Video.Media.SIZE)
        val audio = sumMedia(MediaStore.Audio.Media.EXTERNAL_CONTENT_URI, MediaStore.Audio.Media.SIZE)
        val other = (used - images - videos - audio).coerceAtLeast(0)
        fun f(b: Long) = (b.toFloat() / total)
        return listOf(
            StorageSegment("Imágenes", f(images), Color(0xFF16A34A)),
            StorageSegment("Vídeos", f(videos), Color(0xFFF97316)),
            StorageSegment("Audio", f(audio), Color(0xFF7C3AED)),
            StorageSegment("Otros", f(other), Color(0xFF0891B2)),
        ).filter { it.fraction > 0.001f }
    }

    private fun usedOnly(total: Long, used: Long): List<StorageSegment> =
        if (total <= 0) emptyList()
        else listOf(StorageSegment("Usado", used.toFloat() / total, Color(0xFF0891B2)))

    private fun sumMedia(uri: android.net.Uri, sizeCol: String): Long {
        var sum = 0L
        runCatching {
            context.contentResolver.query(uri, arrayOf(sizeCol), null, null, null)?.use { c ->
                val idx = c.getColumnIndexOrThrow(sizeCol)
                while (c.moveToNext()) sum += c.getLong(idx)
            }
        }
        return sum
    }

    /** The removable SD root, if any (StorageManager on API 24+). */
    private fun removableRoot(): File? {
        val sm = context.getSystemService(Context.STORAGE_SERVICE) as? StorageManager ?: return null
        return runCatching {
            sm.storageVolumes
                .firstOrNull { it.isRemovable && !it.isPrimary }
                ?.directory
        }.getOrNull()
    }
}
