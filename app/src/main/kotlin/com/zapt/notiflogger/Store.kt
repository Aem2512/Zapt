package com.zapt.notiflogger

import android.content.ContentValues
import android.content.Context
import android.database.Cursor
import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteOpenHelper
import android.net.Uri
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.update
import org.json.JSONArray
import org.json.JSONObject
import java.io.File

/** One logged notification. */
class Entry(
    val id: Long,
    val pkg: String,
    val app: String,
    val title: String,
    val body: String,
    val sub: String,
    val convo: String,
    val time: Long,
    /** [Store.DELETED] or [Store.EDITED] when the sender took the message back or changed it. */
    val tag: Int = 0,
    /** What the message says now (for example "This message was deleted"); [body] keeps the original. */
    val now: String = "",
    /** File names in [Store.pics]: the sender's photo and the notification's picture. */
    val avatar: String = "",
    val pic: String = "",
)

/** An app in the log and how many of its notifications are kept. */
class AppCount(val pkg: String, val app: String, val count: Int)

/**
 * The notification log: plain SQLite on the phone, with an FTS4 index for search. Nothing leaves
 * the phone. Every write bumps [changes], so open pages reload. Call from a background thread.
 */
object Store {
    const val DELETED = 1
    const val EDITED = 2

    private val _changes = MutableStateFlow(0)
    val changes: StateFlow<Int> = _changes

    private var helper: Helper? = null

    private fun db(c: Context): SQLiteDatabase = synchronized(this) {
        (helper ?: Helper(c.applicationContext).also { helper = it }).writableDatabase
    }

    private fun changed() = _changes.update { it + 1 }

    /** Sender photos and notification pictures, kept with the log and deleted with it. */
    fun pics(c: Context): File = File(c.filesDir, "pics").apply { mkdirs() }

    private class Helper(c: Context) : SQLiteOpenHelper(c, "log.db", null, 2) {
        override fun onCreate(db: SQLiteDatabase) {
            db.execSQL(
                "CREATE TABLE n (id INTEGER PRIMARY KEY AUTOINCREMENT, pkg TEXT NOT NULL, app TEXT NOT NULL, " +
                    "title TEXT NOT NULL, body TEXT NOT NULL, sub TEXT NOT NULL, convo TEXT NOT NULL, time INTEGER NOT NULL)",
            )
            db.execSQL("CREATE INDEX n_pkg ON n(pkg)")
            db.execSQL("CREATE INDEX n_time ON n(time)")
            // External-content FTS4 index, kept in step by triggers (SQLite's documented pattern).
            db.execSQL("CREATE VIRTUAL TABLE f USING fts4(content='n', app, title, body, convo, tokenize=unicode61)")
            db.execSQL("CREATE TRIGGER n_bd BEFORE DELETE ON n BEGIN DELETE FROM f WHERE docid = old.id; END")
            db.execSQL(
                "CREATE TRIGGER n_ai AFTER INSERT ON n BEGIN " +
                    "INSERT INTO f(docid, app, title, body, convo) VALUES (new.id, new.app, new.title, new.body, new.convo); END",
            )
            onUpgrade(db, 1, 2)
        }

        override fun onUpgrade(db: SQLiteDatabase, oldVersion: Int, newVersion: Int) {
            if (oldVersion < 2) {
                // 1.2.0: deleted and edited messages, sender photos and pictures.
                db.execSQL("ALTER TABLE n ADD COLUMN mkey TEXT NOT NULL DEFAULT ''")
                db.execSQL("ALTER TABLE n ADD COLUMN tag INTEGER NOT NULL DEFAULT 0")
                db.execSQL("ALTER TABLE n ADD COLUMN now TEXT NOT NULL DEFAULT ''")
                db.execSQL("ALTER TABLE n ADD COLUMN avatar TEXT NOT NULL DEFAULT ''")
                db.execSQL("ALTER TABLE n ADD COLUMN pic TEXT NOT NULL DEFAULT ''")
                db.execSQL("CREATE INDEX n_mkey ON n(mkey)")
            }
        }
    }

    private fun Cursor.entries(): List<Entry> = use {
        val out = ArrayList<Entry>(count)
        while (moveToNext()) {
            out += Entry(
                getLong(0), getString(1), getString(2), getString(3), getString(4), getString(5), getString(6), getLong(7),
                getInt(8), getString(9), getString(10), getString(11),
            )
        }
        out
    }

    private const val COLS = "n.id, n.pkg, n.app, n.title, n.body, n.sub, n.convo, n.time, n.tag, n.now, n.avatar, n.pic"

    /** "ali mes" becomes "ali* mes*": every word, as a prefix. Null when there is nothing to search. */
    private fun match(query: String): String? {
        val words = query.trim().split(Regex("\\s+"))
            .map { it.replace(Regex("[^\\p{L}\\p{N}_]"), "") }
            .filter { it.isNotEmpty() }
        return if (words.isEmpty()) null else words.joinToString(" ") { "$it*" }
    }

    /** The newest notifications, optionally searched and limited to one app. */
    fun list(c: Context, query: String, pkg: String?, limit: Int = 600): List<Entry> {
        val m = match(query)
        val args = ArrayList<String>()
        val sql = StringBuilder("SELECT $COLS FROM n")
        val where = ArrayList<String>()
        if (m != null) {
            sql.append(" JOIN f ON n.id = f.docid")
            where += "f MATCH ?"
            args += m
        }
        if (pkg != null) {
            where += "n.pkg = ?"
            args += pkg
        }
        if (where.isNotEmpty()) sql.append(" WHERE ").append(where.joinToString(" AND "))
        sql.append(" ORDER BY n.time DESC LIMIT $limit")
        return try {
            db(c).rawQuery(sql.toString(), args.toTypedArray()).entries()
        } catch (_: Exception) {
            emptyList()
        }
    }

    fun get(c: Context, id: Long): Entry? =
        db(c).rawQuery("SELECT $COLS FROM n WHERE n.id = ?", arrayOf(id.toString())).entries().firstOrNull()

    /** Every app in the log, most notifications first. */
    fun apps(c: Context): List<AppCount> =
        db(c).rawQuery("SELECT pkg, MAX(app), COUNT(*) AS k FROM n GROUP BY pkg ORDER BY k DESC", null).use {
            val out = ArrayList<AppCount>()
            while (it.moveToNext()) out += AppCount(it.getString(0), it.getString(1), it.getInt(2))
            out
        }

    fun count(c: Context): Int =
        db(c).rawQuery("SELECT COUNT(*) FROM n", null).use { if (it.moveToFirst()) it.getInt(0) else 0 }

    /** The same text from the same app within the last [windowMs]: an update, not a new notification. */
    fun isRepeat(c: Context, pkg: String, title: String, body: String, time: Long, windowMs: Long): Boolean =
        db(c).rawQuery(
            "SELECT 1 FROM n WHERE pkg = ? AND title = ? AND body = ? AND time >= ? LIMIT 1",
            arrayOf(pkg, title, body, (time - windowMs).toString()),
        ).use { it.moveToFirst() }

    /** A chat message already in the log: its id, what it said and its tag. */
    class Known(val id: Long, val body: String, val now: String, val tag: Int)

    fun byKey(c: Context, mkey: String): Known? =
        db(c).rawQuery("SELECT id, body, now, tag FROM n WHERE mkey = ? ORDER BY id DESC LIMIT 1", arrayOf(mkey)).use {
            if (it.moveToFirst()) Known(it.getLong(0), it.getString(1), it.getString(2), it.getInt(3)) else null
        }

    fun add(
        c: Context, pkg: String, app: String, title: String, body: String, sub: String, convo: String, time: Long,
        mkey: String = "", avatar: String = "", pic: String = "",
    ) {
        val v = ContentValues().apply {
            put("pkg", pkg); put("app", app); put("title", title); put("body", body)
            put("sub", sub); put("convo", convo); put("time", time)
            put("mkey", mkey); put("avatar", avatar); put("pic", pic)
        }
        db(c).insert("n", null, v)
        changed()
    }

    /** The sender took the message back ([DELETED]) or changed it ([EDITED]); the original stays in body. */
    fun retag(c: Context, id: Long, tag: Int, now: String) {
        val v = ContentValues().apply { put("tag", tag); put("now", now) }
        db(c).update("n", v, "id = ?", arrayOf(id.toString()))
        changed()
    }

    fun delete(c: Context, id: Long) = delete(c, listOf(id))

    fun delete(c: Context, ids: Collection<Long>) {
        if (ids.isEmpty()) return
        val d = db(c)
        d.beginTransaction()
        try {
            for (id in ids) d.delete("n", "id = ?", arrayOf(id.toString()))
            d.setTransactionSuccessful()
        } finally {
            d.endTransaction()
        }
        sweep(c)
        changed()
    }

    fun deleteApp(c: Context, pkg: String) {
        db(c).delete("n", "pkg = ?", arrayOf(pkg))
        sweep(c)
        changed()
    }

    fun deleteOlder(c: Context, cutoff: Long) {
        if (db(c).delete("n", "time < ?", arrayOf(cutoff.toString())) > 0) {
            sweep(c)
            changed()
        }
    }

    fun clear(c: Context) {
        val d = db(c)
        d.beginTransaction()
        try {
            d.delete("n", null, null)
            d.execSQL("INSERT INTO f(f) VALUES('rebuild')")
            d.setTransactionSuccessful()
        } finally {
            d.endTransaction()
        }
        sweep(c)
        changed()
    }

    /** Deletes the photos and pictures no notification in the log uses any more. */
    private fun sweep(c: Context) {
        val used = HashSet<String>()
        db(c).rawQuery("SELECT avatar FROM n WHERE avatar != '' UNION SELECT pic FROM n WHERE pic != ''", null).use {
            while (it.moveToNext()) used += it.getString(0)
        }
        pics(c).listFiles()?.forEach { if (it.name !in used && System.currentTimeMillis() - it.lastModified() > 60_000) it.delete() }
    }

    /** Writes the whole log as JSON to a file you picked. Returns how many, or -1. */
    fun export(c: Context, uri: Uri): Int = try {
        val all = list(c, "", null, Int.MAX_VALUE)
        val arr = JSONArray()
        for (e in all) {
            val o = JSONObject()
                .put("app", e.app).put("package", e.pkg).put("title", e.title).put("text", e.body)
                .put("subText", e.sub).put("conversation", e.convo).put("time", e.time)
            if (e.tag == DELETED) o.put("deleted", true)
            if (e.tag == EDITED) o.put("editedTo", e.now)
            arr.put(o)
        }
        val root = JSONObject().put("app", "zapt").put("version", 1).put("notifications", arr)
        if (c.contentResolver.openOutputStream(uri, "wt")?.use { it.write(root.toString(2).toByteArray()) } != null) all.size else -1
    } catch (_: Throwable) {
        -1
    }
}
