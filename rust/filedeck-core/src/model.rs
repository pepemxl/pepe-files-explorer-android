//! Shared value types exported to Kotlin through UniFFI.

/// One indexed filesystem entry. Field names/order match the Kotlin `FileNode`
/// mapper in `data/search/RustFtsSearchEngine.kt`.
#[derive(Debug, Clone, uniffi::Record)]
pub struct FileEntry {
    pub path: String,
    pub name: String,
    pub size: u64,
    /// Unix epoch millis of last modification.
    pub mtime: i64,
    /// Short type code: img, png, vid, pdf, doc, xls, mp3, m4a, apk, zip, txt, dir, file.
    pub kind: String,
    /// Recents bucket: imagenes, videos, documentos, musica, apk, bluetooth, descargas, otros.
    pub category: String,
}

/// Result of a (re)index pass.
#[derive(Debug, Clone, uniffi::Record)]
pub struct IndexStats {
    pub files: u64,
    pub dirs: u64,
    pub took_ms: u64,
}

#[derive(Debug, thiserror::Error, uniffi::Error)]
pub enum IndexError {
    #[error("database error: {msg}")]
    Db { msg: String },
    #[error("io error: {msg}")]
    Io { msg: String },
}

impl From<rusqlite::Error> for IndexError {
    fn from(e: rusqlite::Error) -> Self {
        IndexError::Db { msg: e.to_string() }
    }
}

/// Classify a path into (kind, category) using the extension plus a couple of
/// path-based overrides (Bluetooth / Download) that match the design's buckets.
pub fn classify(path: &str, is_dir: bool) -> (String, String) {
    if is_dir {
        return ("dir".to_string(), "otros".to_string());
    }
    // Normalize separators so path buckets work on both '/' (Android) and '\' (host tests).
    let lower = path.to_ascii_lowercase().replace('\\', "/");
    let ext = lower.rsplit('.').next().unwrap_or("");

    let kind = match ext {
        "jpg" | "jpeg" | "gif" | "webp" | "heic" | "bmp" => "img",
        "png" => "png",
        "mp4" | "mkv" | "mov" | "avi" | "webm" | "3gp" => "vid",
        "pdf" => "pdf",
        "doc" | "docx" | "odt" | "rtf" => "doc",
        "xls" | "xlsx" | "ods" | "csv" => "xls",
        "mp3" | "ogg" | "flac" | "wav" | "aac" => "mp3",
        "m4a" => "m4a",
        "apk" => "apk",
        "zip" | "rar" | "7z" | "tar" | "gz" => "zip",
        "txt" | "md" | "log" | "kdbx" => "txt",
        _ => "file",
    };

    // Path-based buckets take precedence over the extension bucket.
    let category = if lower.contains("/bluetooth") {
        "bluetooth"
    } else if lower.contains("/download") {
        "descargas"
    } else {
        match kind {
            "img" | "png" => "imagenes",
            "vid" => "videos",
            "pdf" | "doc" | "xls" | "txt" => "documentos",
            "mp3" | "m4a" => "musica",
            "apk" => "apk",
            _ => "otros",
        }
    };

    (kind.to_string(), category.to_string())
}
