//! SQLite FTS5 index. One virtual table holds every entry; `name`/`path` are
//! full-text indexed, the rest are UNINDEXED payload columns.

use rusqlite::Connection;

use crate::model::{FileEntry, IndexError};

pub fn open(db_path: &str) -> Result<Connection, IndexError> {
    let conn = Connection::open(db_path)?;
    conn.pragma_update(None, "journal_mode", "WAL")?;
    conn.pragma_update(None, "synchronous", "NORMAL")?;
    conn.execute_batch(
        r#"
        CREATE VIRTUAL TABLE IF NOT EXISTS files USING fts5(
            name,
            path,
            kind      UNINDEXED,
            category  UNINDEXED,
            size      UNINDEXED,
            mtime     UNINDEXED,
            tokenize = 'unicode61 remove_diacritics 2'
        );
        "#,
    )?;
    Ok(conn)
}

pub fn clear(conn: &Connection) -> Result<(), IndexError> {
    conn.execute("DELETE FROM files", [])?;
    Ok(())
}

/// Bulk insert inside a single transaction — the hot path after the parallel walk.
pub fn insert_batch(conn: &mut Connection, entries: &[FileEntry]) -> Result<(), IndexError> {
    let tx = conn.transaction()?;
    {
        let mut stmt = tx.prepare(
            "INSERT INTO files(name, path, kind, category, size, mtime) \
             VALUES (?1, ?2, ?3, ?4, ?5, ?6)",
        )?;
        for e in entries {
            stmt.execute(rusqlite::params![
                e.name,
                e.path,
                e.kind,
                e.category,
                e.size as i64,
                e.mtime
            ])?;
        }
    }
    tx.commit()?;
    Ok(())
}

fn row_to_entry(row: &rusqlite::Row) -> rusqlite::Result<FileEntry> {
    Ok(FileEntry {
        name: row.get(0)?,
        path: row.get(1)?,
        kind: row.get(2)?,
        category: row.get(3)?,
        size: row.get::<_, i64>(4)? as u64,
        mtime: row.get(5)?,
    })
}

/// Turn a raw user query into an FTS5 prefix query: each whitespace token becomes
/// `token*`, quoted to survive punctuation. Empty input yields None.
fn to_fts_query(raw: &str) -> Option<String> {
    let tokens: Vec<String> = raw
        .split_whitespace()
        .map(|t| t.replace('"', ""))
        .filter(|t| !t.is_empty())
        .map(|t| format!("\"{t}\"*"))
        .collect();
    if tokens.is_empty() {
        None
    } else {
        Some(tokens.join(" "))
    }
}

pub fn search(
    conn: &Connection,
    query: &str,
    limit: u32,
) -> Result<Vec<FileEntry>, IndexError> {
    let Some(fts) = to_fts_query(query) else {
        return Ok(Vec::new());
    };
    let mut stmt = conn.prepare(
        "SELECT name, path, kind, category, size, mtime FROM files \
         WHERE files MATCH ?1 ORDER BY rank LIMIT ?2",
    )?;
    let rows = stmt.query_map(rusqlite::params![fts, limit], row_to_entry)?;
    Ok(rows.collect::<rusqlite::Result<Vec<_>>>()?)
}

pub fn recents(
    conn: &Connection,
    category: &str,
    limit: u32,
) -> Result<Vec<FileEntry>, IndexError> {
    let mut entries = if category.is_empty() || category == "todos" {
        let mut stmt = conn.prepare(
            "SELECT name, path, kind, category, size, mtime FROM files \
             WHERE kind != 'dir' ORDER BY mtime DESC LIMIT ?1",
        )?;
        let rows = stmt.query_map(rusqlite::params![limit], row_to_entry)?;
        rows.collect::<rusqlite::Result<Vec<_>>>()?
    } else {
        let mut stmt = conn.prepare(
            "SELECT name, path, kind, category, size, mtime FROM files \
             WHERE category = ?1 AND kind != 'dir' ORDER BY mtime DESC LIMIT ?2",
        )?;
        let rows = stmt.query_map(rusqlite::params![category, limit], row_to_entry)?;
        rows.collect::<rusqlite::Result<Vec<_>>>()?
    };
    entries.shrink_to_fit();
    Ok(entries)
}

pub fn count(conn: &Connection) -> Result<u64, IndexError> {
    let n: i64 = conn.query_row("SELECT count(*) FROM files", [], |r| r.get(0))?;
    Ok(n as u64)
}
