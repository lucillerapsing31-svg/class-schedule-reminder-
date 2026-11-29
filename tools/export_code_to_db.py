"""Store every source/config file of this project in a SQLite database.

Usage (from anywhere):
    python tools/export_code_to_db.py

Output:
    database/project_code.db

The database contains:
    project_info  - key/value metadata about the export
    source_files  - one row per project file (path, language, hash, full text)
    source_fts    - full-text search index over the file contents (if FTS5 exists)
    source_summary - view with file/line counts per language
"""

from __future__ import annotations

import hashlib
import os
import sqlite3
import sys
import time
from pathlib import Path

ROOT = Path(__file__).resolve().parent.parent
DB_PATH = ROOT / "database" / "project_code.db"

SKIP_DIRS = {
    ".git", ".gradle", ".idea", ".kotlin", "build", "captures",
    ".cxx", ".externalNativeBuild", "node_modules", "__pycache__",
    "database",
}

# Files without an extension that still count as project source.
EXTRA_FILES = {"gradlew", ".gitignore"}

TEXT_EXTENSIONS = {
    ".kt", ".kts", ".java", ".xml", ".gradle", ".properties", ".toml",
    ".pro", ".json", ".md", ".txt", ".yml", ".yaml", ".bat", ".sh", ".py",
}

LANGUAGES = {
    ".kt": "Kotlin",
    ".kts": "Kotlin Script",
    ".java": "Java",
    ".xml": "XML",
    ".gradle": "Gradle",
    ".properties": "Properties",
    ".toml": "TOML",
    ".pro": "ProGuard",
    ".json": "JSON",
    ".md": "Markdown",
    ".txt": "Text",
    ".yml": "YAML",
    ".yaml": "YAML",
    ".bat": "Batch",
    ".sh": "Shell",
    ".py": "Python",
    "gradlew": "Shell",
    ".gitignore": "Git Ignore",
}

# Machine-specific file that should not be captured.
SKIP_FILES = {"local.properties"}


def iter_project_files() -> list[Path]:
    files: list[Path] = []
    for dirpath, dirnames, filenames in os.walk(ROOT):
        dirnames[:] = sorted(d for d in dirnames if d not in SKIP_DIRS)
        for name in sorted(filenames):
            if name in SKIP_FILES:
                continue
            path = Path(dirpath) / name
            if name in EXTRA_FILES or path.suffix.lower() in TEXT_EXTENSIONS:
                files.append(path)
    return files


def read_text(path: Path) -> str | None:
    try:
        return path.read_text(encoding="utf-8-sig")
    except UnicodeDecodeError:
        try:
            return path.read_text(encoding="utf-8", errors="replace")
        except OSError:
            return None
    except OSError:
        return None


def collect_rows() -> list[tuple]:
    rows = []
    for path in iter_project_files():
        content = read_text(path)
        if content is None:
            continue
        rel = path.relative_to(ROOT).as_posix()
        suffix = path.suffix.lower()
        language = LANGUAGES.get(path.name) or LANGUAGES.get(suffix, suffix.lstrip(".").upper() or "Text")
        rows.append((
            rel,
            path.name,
            suffix,
            language,
            len(content.encode("utf-8")),
            content.count("\n") + (1 if content and not content.endswith("\n") else 0),
            hashlib.sha256(content.encode("utf-8")).hexdigest(),
            int(time.time()),
            content,
        ))
    return rows


def build_database() -> int:
    DB_PATH.parent.mkdir(parents=True, exist_ok=True)
    if DB_PATH.exists():
        DB_PATH.unlink()

    rows = collect_rows()

    now = int(time.time())
    con = sqlite3.connect(DB_PATH)
    try:
        con.executescript(
            """
            PRAGMA journal_mode = DELETE;
            PRAGMA foreign_keys = ON;

            CREATE TABLE project_info (
                key   TEXT PRIMARY KEY,
                value TEXT NOT NULL
            );

            CREATE TABLE source_files (
                id          INTEGER PRIMARY KEY AUTOINCREMENT,
                path        TEXT NOT NULL UNIQUE,
                file_name   TEXT NOT NULL,
                extension   TEXT NOT NULL,
                language    TEXT NOT NULL,
                size_bytes  INTEGER NOT NULL,
                line_count  INTEGER NOT NULL,
                sha256      TEXT NOT NULL,
                saved_at    INTEGER NOT NULL,
                content     TEXT NOT NULL
            );

            CREATE INDEX idx_source_files_language ON source_files(language);
            CREATE INDEX idx_source_files_path ON source_files(path);

            CREATE VIEW source_summary AS
                SELECT language,
                       COUNT(*)            AS file_count,
                       SUM(line_count)     AS total_lines,
                       SUM(size_bytes)     AS total_bytes
                FROM source_files
                GROUP BY language
                ORDER BY file_count DESC;
            """
        )

        con.executemany(
            """
            INSERT INTO source_files
                (path, file_name, extension, language, size_bytes, line_count,
                 sha256, saved_at, content)
            VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)
            """,
            rows,
        )

        total_lines = sum(r[5] for r in rows)
        total_bytes = sum(r[4] for r in rows)
        info = {
            "project_name": ROOT.name,
            "generated_at": time.strftime("%Y-%m-%d %H:%M:%S"),
            "generated_at_epoch": str(now),
            "file_count": str(len(rows)),
            "total_lines": str(total_lines),
            "total_bytes": str(total_bytes),
            "schema_version": "1",
        }
        con.executemany("INSERT INTO project_info(key, value) VALUES (?, ?)", info.items())

        # Optional full-text index, so code can be searched with SQL.
        try:
            con.executescript(
                """
                CREATE VIRTUAL TABLE source_fts USING fts5(
                    path, language, content,
                    content='source_files', content_rowid='id'
                );
                INSERT INTO source_fts(rowid, path, language, content)
                    SELECT id, path, language, content FROM source_files;
                """
            )
        except sqlite3.OperationalError:
            pass  # SQLite build without FTS5; the main table still works.

        con.commit()
        return len(rows)
    finally:
        con.close()


def main() -> int:
    count = build_database()
    size = DB_PATH.stat().st_size
    print(f"Saved {count} files to {DB_PATH.relative_to(ROOT)} ({size:,} bytes)")
    return 0


if __name__ == "__main__":
    sys.exit(main())
