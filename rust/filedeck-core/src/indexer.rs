//! The `Indexer` UniFFI object: parallel filesystem walk + FTS5 index queries.
//! This is the CPU/IO-intensive core deliberately kept in native Rust.

use std::sync::Mutex;
use std::time::{Instant, SystemTime, UNIX_EPOCH};

use rayon::prelude::*;
use rusqlite::Connection;
use walkdir::WalkDir;

use crate::db;
use crate::model::{classify, FileEntry, IndexError, IndexStats};

#[derive(uniffi::Object)]
pub struct Indexer {
    conn: Mutex<Connection>,
}

#[uniffi::export]
impl Indexer {
    /// Open (or create) the index database at `db_path`.
    #[uniffi::constructor]
    pub fn new(db_path: String) -> Result<std::sync::Arc<Self>, IndexError> {
        let conn = db::open(&db_path)?;
        Ok(std::sync::Arc::new(Self {
            conn: Mutex::new(conn),
        }))
    }

    /// Walk every root, rebuild the index from scratch. Directories are recorded
    /// too (kind = "dir") so directory search works, but excluded from recents.
    pub fn reindex(&self, roots: Vec<String>) -> Result<IndexStats, IndexError> {
        let start = Instant::now();

        // Phase 1: cheap sequential collection of the entry list (IO-bound directory reads).
        let mut raw: Vec<(String, bool)> = Vec::new();
        for root in &roots {
            for entry in WalkDir::new(root)
                .follow_links(false)
                .into_iter()
                .filter_map(Result::ok)
            {
                let path = entry.path().to_string_lossy().to_string();
                raw.push((path, entry.file_type().is_dir()));
            }
        }

        // Phase 2: parallel stat + classify (the CPU-heavy part → rayon).
        let entries: Vec<FileEntry> = raw
            .par_iter()
            .map(|(path, is_dir)| build_entry(path, *is_dir))
            .collect();

        let dirs = entries.iter().filter(|e| e.kind == "dir").count() as u64;
        let files = entries.len() as u64 - dirs;

        // Phase 3: single-writer batch insert.
        {
            let mut conn = self.conn.lock().unwrap();
            db::clear(&conn)?;
            for chunk in entries.chunks(4096) {
                db::insert_batch(&mut conn, chunk)?;
            }
        }

        Ok(IndexStats {
            files,
            dirs,
            took_ms: start.elapsed().as_millis() as u64,
        })
    }

    /// Full-text prefix search over name + path.
    pub fn search(&self, query: String, limit: u32) -> Result<Vec<FileEntry>, IndexError> {
        let conn = self.conn.lock().unwrap();
        db::search(&conn, &query, limit)
    }

    /// Most recent files in a category ("todos" / "" = all).
    pub fn recents(&self, category: String, limit: u32) -> Result<Vec<FileEntry>, IndexError> {
        let conn = self.conn.lock().unwrap();
        db::recents(&conn, &category, limit)
    }

    pub fn count(&self) -> Result<u64, IndexError> {
        let conn = self.conn.lock().unwrap();
        db::count(&conn)
    }
}

fn build_entry(path: &str, is_dir: bool) -> FileEntry {
    let (kind, category) = classify(path, is_dir);
    let (size, mtime) = std::fs::metadata(path)
        .map(|m| {
            let size = if is_dir { 0 } else { m.len() };
            let mtime = m
                .modified()
                .ok()
                .and_then(|t| t.duration_since(UNIX_EPOCH).ok())
                .map(|d| d.as_millis() as i64)
                .unwrap_or_else(now_millis);
            (size, mtime)
        })
        .unwrap_or((0, now_millis()));

    let name = path
        .rsplit(['/', '\\'])
        .next()
        .unwrap_or(path)
        .to_string();

    FileEntry {
        path: path.to_string(),
        name,
        size,
        mtime,
        kind,
        category,
    }
}

fn now_millis() -> i64 {
    SystemTime::now()
        .duration_since(UNIX_EPOCH)
        .map(|d| d.as_millis() as i64)
        .unwrap_or(0)
}
