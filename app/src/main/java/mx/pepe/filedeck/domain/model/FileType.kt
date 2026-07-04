package mx.pepe.filedeck.domain.model

import androidx.compose.ui.graphics.Color

/**
 * File type badge codes + colors, mirroring the `ico()` map in the design.
 * The [code] is exactly what the Rust core emits as `kind`.
 */
enum class FileType(val code: String, val label: String, val color: Color) {
    IMG("img", "IMG", Color(0xFF16A34A)),
    PNG("png", "PNG", Color(0xFF16A34A)),
    VID("vid", "VID", Color(0xFFF97316)),
    PDF("pdf", "PDF", Color(0xFFDC2626)),
    DOC("doc", "DOC", Color(0xFF2563EB)),
    XLS("xls", "XLS", Color(0xFF059669)),
    MP3("mp3", "MP3", Color(0xFF7C3AED)),
    M4A("m4a", "M4A", Color(0xFF7C3AED)),
    APK("apk", "APK", Color(0xFF0891B2)),
    ZIP("zip", "ZIP", Color(0xFF64748B)),
    TXT("txt", "TXT", Color(0xFF64748B)),
    DIR("dir", "DIR", Color(0xFFEAB308)),
    FILE("file", "FILE", Color(0xFF64748B));

    companion object {
        private val byCode = entries.associateBy { it.code }
        fun fromCode(code: String?): FileType = byCode[code] ?: FILE

        /** Classify by extension for the pure-Kotlin/MediaStore paths (Rust does its own). */
        fun fromExtension(name: String, isDir: Boolean): FileType {
            if (isDir) return DIR
            return when (name.substringAfterLast('.', "").lowercase()) {
                "jpg", "jpeg", "gif", "webp", "heic", "bmp" -> IMG
                "png" -> PNG
                "mp4", "mkv", "mov", "avi", "webm", "3gp" -> VID
                "pdf" -> PDF
                "doc", "docx", "odt", "rtf" -> DOC
                "xls", "xlsx", "ods", "csv" -> XLS
                "mp3", "ogg", "flac", "wav", "aac" -> MP3
                "m4a" -> M4A
                "apk" -> APK
                "zip", "rar", "7z", "tar", "gz" -> ZIP
                "txt", "md", "log", "kdbx" -> TXT
                else -> FILE
            }
        }
    }
}
