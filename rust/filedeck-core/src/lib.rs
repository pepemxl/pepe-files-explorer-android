//! filedeck-core — native indexing/search engine for the FileDeck Android app.
//!
//! Exposed to Kotlin through UniFFI (proc-macro scaffolding). The public surface
//! is the [`Indexer`] object plus the [`model`] value types.

mod db;
mod indexer;
mod model;

pub use indexer::Indexer;
pub use model::{FileEntry, IndexError, IndexStats};

uniffi::setup_scaffolding!();

#[cfg(test)]
mod tests {
    use super::*;
    use std::fs;

    fn seed(dir: &std::path::Path) {
        fs::create_dir_all(dir.join("DCIM/Camera")).unwrap();
        fs::create_dir_all(dir.join("Download")).unwrap();
        fs::create_dir_all(dir.join("Bluetooth")).unwrap();
        fs::write(dir.join("DCIM/Camera/IMG_2847.jpg"), b"x").unwrap();
        fs::write(dir.join("DCIM/Camera/VID_20260702.mp4"), b"xy").unwrap();
        fs::write(dir.join("Download/Contrato_2026.pdf"), b"pdf").unwrap();
        fs::write(dir.join("Download/nova_launcher.apk"), b"apk").unwrap();
        fs::write(dir.join("Bluetooth/recibido_boda.jpg"), b"bt").unwrap();
    }

    #[test]
    fn index_search_and_recents() {
        let tmp = tempfile::tempdir().unwrap();
        seed(tmp.path());
        // Index db lives outside the walked root (mirrors app-private storage).
        let dbdir = tempfile::tempdir().unwrap();
        let db = dbdir.path().join("index.db");

        let ix = Indexer::new(db.to_string_lossy().to_string()).unwrap();
        let stats = ix.reindex(vec![tmp.path().to_string_lossy().to_string()]).unwrap();
        assert_eq!(stats.files, 5, "should index 5 files");
        assert!(stats.dirs >= 3);

        // Full-text prefix search on a fragment of the name.
        let hits = ix.search("2847".into(), 20).unwrap();
        assert_eq!(hits.len(), 1);
        assert_eq!(hits[0].name, "IMG_2847.jpg");
        assert_eq!(hits[0].kind, "img");

        // Category buckets: path override for Bluetooth/Download, extension otherwise.
        let apk = ix.search("nova".into(), 20).unwrap();
        assert_eq!(apk[0].category, "descargas"); // in /Download → descargas
        let bt = ix.search("boda".into(), 20).unwrap();
        assert_eq!(bt[0].category, "bluetooth");

        // Recents filtered by category.
        let imgs = ix.recents("imagenes".into(), 50).unwrap();
        assert!(imgs.iter().all(|e| e.category == "imagenes"));
        // IMG in DCIM is 'imagenes'; the Bluetooth jpg is bucketed as 'bluetooth'.
        assert_eq!(imgs.len(), 1);

        let all = ix.recents("todos".into(), 50).unwrap();
        assert_eq!(all.len(), 5);
        assert!(all.iter().all(|e| e.kind != "dir"));

        assert_eq!(ix.count().unwrap(), stats.files + stats.dirs);
    }

    #[test]
    fn empty_query_returns_nothing() {
        let tmp = tempfile::tempdir().unwrap();
        seed(tmp.path());
        let dbdir = tempfile::tempdir().unwrap();
        let db = dbdir.path().join("index.db");
        let ix = Indexer::new(db.to_string_lossy().to_string()).unwrap();
        ix.reindex(vec![tmp.path().to_string_lossy().to_string()]).unwrap();
        assert!(ix.search("   ".into(), 10).unwrap().is_empty());
    }
}
