"""Export the project source code to a MySQL/MariaDB dump for phpMyAdmin.

Usage:
    python tools/export_code_to_mysql.py

Output:
    database/project_code.sql

Import it in phpMyAdmin: select a database -> Import -> choose the file -> Go.
"""

from __future__ import annotations

import sys
import time
from pathlib import Path

from export_code_to_db import ROOT, collect_rows

OUT_PATH = ROOT / "database" / "project_code.sql"


def sql_string(value: str) -> str:
    """Quote a Python string as a MySQL string literal."""
    escaped = (
        value.replace("\\", "\\\\")
        .replace("'", "\\'")
        .replace("\x00", "\\0")
        .replace("\n", "\\n")
        .replace("\r", "\\r")
        .replace("\x1a", "\\Z")
    )
    return "'" + escaped + "'"


def build_sql() -> int:
    rows = collect_rows()
    now = time.strftime("%Y-%m-%d %H:%M:%S")
    total_lines = sum(r[5] for r in rows)
    total_bytes = sum(r[4] for r in rows)

    out: list[str] = []
    out.append("-- Project source code export for phpMyAdmin (MySQL / MariaDB)")
    out.append(f"-- Project: {ROOT.name}")
    out.append(f"-- Generated: {now}")
    out.append(f"-- Files: {len(rows)} | Lines: {total_lines} | Bytes: {total_bytes}")
    out.append("--")
    out.append("-- How to import:")
    out.append("--   1. Open phpMyAdmin.")
    out.append("--   2. Create or select a database (e.g. class_schedule_reminder).")
    out.append("--   3. Open the Import tab, choose this file, then click Go.")
    out.append("--")
    out.append("-- To let the script create the database itself, uncomment the next two lines:")
    out.append("-- CREATE DATABASE IF NOT EXISTS `class_schedule_reminder`")
    out.append("--   DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;")
    out.append("-- USE `class_schedule_reminder`;")
    out.append("")
    out.append("SET NAMES utf8mb4;")
    out.append("SET SESSION sql_mode = 'NO_ENGINE_SUBSTITUTION';")
    out.append("SET FOREIGN_KEY_CHECKS = 0;")
    out.append("")
    out.append("DROP VIEW IF EXISTS `source_summary`;")
    out.append("DROP TABLE IF EXISTS `source_files`;")
    out.append("DROP TABLE IF EXISTS `project_info`;")
    out.append("")
    out.append(
        """CREATE TABLE `project_info` (
  `key`   VARCHAR(64) NOT NULL,
  `value` TEXT        NOT NULL,
  PRIMARY KEY (`key`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;"""
    )
    out.append("")
    out.append(
        """CREATE TABLE `source_files` (
  `id`         INT UNSIGNED NOT NULL AUTO_INCREMENT,
  `path`       VARCHAR(512) NOT NULL,
  `file_name`  VARCHAR(255) NOT NULL,
  `extension`  VARCHAR(32)  NOT NULL,
  `language`   VARCHAR(64)  NOT NULL,
  `size_bytes` INT UNSIGNED NOT NULL,
  `line_count` INT UNSIGNED NOT NULL,
  `sha256`     CHAR(64)     NOT NULL,
  `saved_at`   INT UNSIGNED NOT NULL,
  `content`    LONGTEXT     NOT NULL,
  PRIMARY KEY (`id`),
  UNIQUE KEY `uq_source_files_path` (`path`),
  KEY `idx_source_files_language` (`language`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;"""
    )
    out.append("")
    out.append(
        """CREATE OR REPLACE VIEW `source_summary` AS
SELECT `language`,
       COUNT(*)        AS `file_count`,
       SUM(`line_count`) AS `total_lines`,
       SUM(`size_bytes`) AS `total_bytes`
FROM `source_files`
GROUP BY `language`
ORDER BY `file_count` DESC;"""
    )
    out.append("")

    info = [
        ("project_name", ROOT.name),
        ("generated_at", now),
        ("file_count", str(len(rows))),
        ("total_lines", str(total_lines)),
        ("total_bytes", str(total_bytes)),
        ("schema_version", "1"),
    ]
    out.append("INSERT INTO `project_info` (`key`, `value`) VALUES")
    out.append(",\n".join(f"  ({sql_string(k)}, {sql_string(v)})" for k, v in info) + ";")
    out.append("")

    for rel, name, ext, language, size, lines, sha, saved_at, content in rows:
        out.append(
            "INSERT INTO `source_files` "
            "(`path`, `file_name`, `extension`, `language`, `size_bytes`, "
            "`line_count`, `sha256`, `saved_at`, `content`) VALUES ("
            f"{sql_string(rel)}, {sql_string(name)}, {sql_string(ext)}, "
            f"{sql_string(language)}, {size}, {lines}, {sql_string(sha)}, "
            f"{saved_at}, {sql_string(content)});"
        )
        out.append("")

    out.append("SET FOREIGN_KEY_CHECKS = 1;")
    out.append("")

    OUT_PATH.parent.mkdir(parents=True, exist_ok=True)
    OUT_PATH.write_text("\n".join(out), encoding="utf-8")
    return len(rows)


def main() -> int:
    count = build_sql()
    size = OUT_PATH.stat().st_size
    print(f"Saved {count} files to {OUT_PATH.relative_to(ROOT)} ({size:,} bytes)")
    return 0


if __name__ == "__main__":
    sys.exit(main())
