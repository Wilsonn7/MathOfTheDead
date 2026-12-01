package com.example.mobiletechnologysolution.db

import android.content.ContentValues
import android.content.Context
import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteOpenHelper
import com.badlogic.gdx.Gdx
import com.example.mobiletechnologysolution.utils.ShareCodeGenerator
import java.util.concurrent.Executors

/**
 * Thread-safe SQLite Open Helper implementing UserRepository, QuestionRepository, CustomLevelRepository,
 * and ProgressRepository with Foreign Key Cascade Constraints, Schema Migrations, and Background Thread Execution.
 * Automatically triggers background Cloud Synchronization to Supabase via SupabaseApiHelper.
 */
class AppDatabaseHelper(context: Context) : SQLiteOpenHelper(
    context.applicationContext,
    DATABASE_NAME,
    null,
    DATABASE_VERSION
), UserRepository, QuestionRepository, CustomLevelRepository, ProgressRepository {

    companion object {
        const val DATABASE_NAME = "mathofthedead.db"
        const val DATABASE_VERSION = 5

        private const val TABLE_USERS = "users"
        private const val TABLE_QUESTIONS = "questions"
        private const val TABLE_CUSTOM_LEVELS = "custom_levels"
        private const val TABLE_LEVEL_QUESTIONS = "level_questions"
        private const val TABLE_PROGRESS = "progress"
    }

    private val executor = Executors.newSingleThreadExecutor()
    private var currentUser: UserEntity? = null

    override fun onConfigure(db: SQLiteDatabase) {
        super.onConfigure(db)
        db.setForeignKeyConstraintsEnabled(true)
    }

    override fun onCreate(db: SQLiteDatabase) {
        // 1. Users Table with NOCASE Collation
        db.execSQL("""
            CREATE TABLE $TABLE_USERS (
                id INTEGER PRIMARY KEY AUTOINCREMENT,
                username TEXT UNIQUE NOT NULL COLLATE NOCASE,
                password_hash TEXT NOT NULL,
                salt TEXT NOT NULL,
                created_at INTEGER NOT NULL,
                cloud_id INTEGER DEFAULT 0
            )
        """.trimIndent())

        // 2. Questions Table
        db.execSQL("""
            CREATE TABLE $TABLE_QUESTIONS (
                id INTEGER PRIMARY KEY AUTOINCREMENT,
                owner_id INTEGER NOT NULL,
                text TEXT NOT NULL,
                answer INTEGER NOT NULL,
                created_at INTEGER NOT NULL,
                updated_at INTEGER NOT NULL,
                cloud_id INTEGER DEFAULT 0,
                FOREIGN KEY(owner_id) REFERENCES $TABLE_USERS(id) ON DELETE CASCADE
            )
        """.trimIndent())
        db.execSQL("CREATE INDEX idx_questions_owner ON $TABLE_QUESTIONS(owner_id)")

        // 3. Custom Levels Table
        db.execSQL("""
            CREATE TABLE $TABLE_CUSTOM_LEVELS (
                id INTEGER PRIMARY KEY AUTOINCREMENT,
                owner_id INTEGER NOT NULL,
                title TEXT NOT NULL,
                name TEXT,
                seed INTEGER NOT NULL,
                theme_level INTEGER NOT NULL DEFAULT 1,
                map_level INTEGER NOT NULL DEFAULT 1,
                share_code TEXT,
                creator_username TEXT DEFAULT '',
                is_read_only INTEGER DEFAULT 0,
                best_score INTEGER DEFAULT 0,
                created_at INTEGER NOT NULL,
                FOREIGN KEY(owner_id) REFERENCES $TABLE_USERS(id) ON DELETE CASCADE
            )
        """.trimIndent())
        db.execSQL("CREATE INDEX idx_custom_levels_owner ON $TABLE_CUSTOM_LEVELS(owner_id)")
        db.execSQL("CREATE INDEX idx_custom_levels_code ON $TABLE_CUSTOM_LEVELS(share_code)")

        // 4. Level Questions Junction Table
        db.execSQL("""
            CREATE TABLE $TABLE_LEVEL_QUESTIONS (
                level_id INTEGER NOT NULL,
                question_id INTEGER NOT NULL,
                position INTEGER NOT NULL,
                PRIMARY KEY(level_id, question_id),
                FOREIGN KEY(level_id) REFERENCES $TABLE_CUSTOM_LEVELS(id) ON DELETE CASCADE,
                FOREIGN KEY(question_id) REFERENCES $TABLE_QUESTIONS(id) ON DELETE CASCADE
            )
        """.trimIndent())

        // 5. Progress Table
        db.execSQL("""
            CREATE TABLE $TABLE_PROGRESS (
                user_id INTEGER NOT NULL,
                level INTEGER NOT NULL,
                stars INTEGER NOT NULL,
                best_score INTEGER NOT NULL,
                best_time INTEGER NOT NULL,
                PRIMARY KEY(user_id, level),
                FOREIGN KEY(user_id) REFERENCES $TABLE_USERS(id) ON DELETE CASCADE
            )
        """.trimIndent())
    }

    override fun onUpgrade(db: SQLiteDatabase, oldVersion: Int, newVersion: Int) {
        if (oldVersion < 2) {
            try {
                db.execSQL("ALTER TABLE $TABLE_CUSTOM_LEVELS ADD COLUMN theme_level INTEGER NOT NULL DEFAULT 1;")
            } catch (_: Throwable) {
            }
        }
        if (oldVersion < 3) {
            try {
                db.execSQL("ALTER TABLE $TABLE_CUSTOM_LEVELS ADD COLUMN share_code TEXT;")
                db.execSQL("ALTER TABLE $TABLE_CUSTOM_LEVELS ADD COLUMN name TEXT;")
                db.execSQL("ALTER TABLE $TABLE_CUSTOM_LEVELS ADD COLUMN map_level INTEGER DEFAULT 1;")
                db.execSQL("ALTER TABLE $TABLE_CUSTOM_LEVELS ADD COLUMN creator_username TEXT DEFAULT '';")
                db.execSQL("ALTER TABLE $TABLE_CUSTOM_LEVELS ADD COLUMN is_read_only INTEGER DEFAULT 0;")
            } catch (_: Throwable) {
            }
        }
        if (oldVersion < 4) {
            try {
                db.execSQL("ALTER TABLE $TABLE_QUESTIONS ADD COLUMN cloud_id INTEGER DEFAULT 0;")
            } catch (_: Throwable) {
            }
        }
        if (oldVersion < 5) {
            try {
                db.execSQL("ALTER TABLE $TABLE_USERS ADD COLUMN cloud_id INTEGER DEFAULT 0;")
            } catch (_: Throwable) {
            }
        }
    }

    private fun postToUI(runnable: () -> Unit) {
        try {
            Gdx.app.postRunnable(runnable)
        } catch (_: Throwable) {
            runnable()
        }
    }

    fun updateUserCloudId(userId: Long, cloudId: Long) {
        executor.execute {
            try {
                val db = writableDatabase
                val values = ContentValues().apply {
                    put("cloud_id", cloudId)
                }
                db.update(TABLE_USERS, values, "id = ?", arrayOf(userId.toString()))

                if (currentUser?.id == userId) {
                    currentUser = currentUser?.copy(cloudId = cloudId)
                }
                Gdx.app?.log("Database", "Updated user_id=$userId local SQLite cloud_id=$cloudId")
            } catch (e: Throwable) {
                Gdx.app?.error("Database", "Error updating cloud_id: ${e.localizedMessage}")
            }
        }
    }

    // --- USER REPOSITORY IMPLEMENTATION ---

    override fun getCurrentUser(): UserEntity? = currentUser

    override fun logout() {
        currentUser = null
        val prefs = Gdx.app.getPreferences("math_of_the_dead_user_session")
        prefs.remove("last_user_id")
        prefs.flush()
    }

    override fun getAutoLoginUser(callback: (UserEntity?) -> Unit) {
        executor.execute {
            try {
                val prefs = Gdx.app.getPreferences("math_of_the_dead_user_session")
                val lastUserId = prefs.getLong("last_user_id", -1L)
                var user: UserEntity? = null

                if (lastUserId != -1L) {
                    val db = readableDatabase
                    val cursor = db.rawQuery("SELECT * FROM $TABLE_USERS WHERE id = ?", arrayOf(lastUserId.toString()))
                    if (cursor.moveToFirst()) {
                        val cloudIdColIdx = cursor.getColumnIndex("cloud_id")
                        val cloudIdVal = if (cloudIdColIdx != -1) cursor.getLong(cloudIdColIdx) else 0L

                        user = UserEntity(
                            id = cursor.getLong(cursor.getColumnIndexOrThrow("id")),
                            username = cursor.getString(cursor.getColumnIndexOrThrow("username")),
                            passwordHash = cursor.getString(cursor.getColumnIndexOrThrow("password_hash")),
                            salt = cursor.getString(cursor.getColumnIndexOrThrow("salt")),
                            createdAt = cursor.getLong(cursor.getColumnIndexOrThrow("created_at")),
                            cloudId = cloudIdVal
                        )
                        currentUser = user

                        // Self-healing migration: if user has no cloud_id, sync user to cloud to obtain cloud_id
                        if (cloudIdVal <= 0L) {
                            SupabaseApiHelper.syncUser(user) { _, _, cloudId ->
                                if (cloudId != null && cloudId > 0L) {
                                    updateUserCloudId(user.id, cloudId)
                                }
                            }
                        }
                    }
                    cursor.close()
                }

                postToUI { callback(user) }
            } catch (e: Throwable) {
                Gdx.app.error("Database", "Error in getAutoLoginUser: ${e.localizedMessage}", e)
                postToUI { callback(null) }
            }
        }
    }

    override fun register(username: String, password: String, callback: (Boolean, String, UserEntity?) -> Unit) {
        executor.execute {
            try {
                val rawUser = username.trim()
                val p = password.trim()
                val normalizedUser = rawUser.lowercase()

                if (rawUser.length !in 3..16) {
                    postToUI { callback(false, "Username harus 3-16 karakter!", null) }
                    return@execute
                }
                if (p.length < 6) {
                    postToUI { callback(false, "Password minimal 6 karakter!", null) }
                    return@execute
                }

                val db = writableDatabase

                val checkCursor = db.rawQuery("SELECT id FROM $TABLE_USERS WHERE LOWER(username) = ?", arrayOf(normalizedUser))
                if (checkCursor.moveToFirst()) {
                    checkCursor.close()
                    postToUI { callback(false, "Username '$rawUser' sudah terdaftar!", null) }
                    return@execute
                }
                checkCursor.close()

                val salt = PasswordHasher.generateSalt()
                val hash = PasswordHasher.hashPassword(p, salt)
                val now = System.currentTimeMillis()

                val values = ContentValues().apply {
                    put("username", normalizedUser)
                    put("password_hash", hash)
                    put("salt", salt)
                    put("created_at", now)
                    put("cloud_id", 0)
                }

                val id = db.insertOrThrow(TABLE_USERS, null, values)
                val newUser = UserEntity(id, normalizedUser, hash, salt, now, 0L)
                currentUser = newUser

                val prefs = Gdx.app.getPreferences("math_of_the_dead_user_session")
                prefs.putLong("last_user_id", id)
                prefs.flush()

                // Upload user to Supabase and store cloud_id
                SupabaseApiHelper.syncUser(newUser) { _, _, cloudId ->
                    if (cloudId != null && cloudId > 0L) {
                        updateUserCloudId(id, cloudId)
                    }
                }

                postToUI { callback(true, "Registrasi sukses!", newUser) }
            } catch (e: Throwable) {
                postToUI { callback(false, "Username '$username' sudah terdaftar!", null) }
            }
        }
    }

    override fun login(username: String, password: String, callback: (Boolean, String, UserEntity?) -> Unit) {
        executor.execute {
            try {
                val rawUser = username.trim()
                val p = password.trim()
                val normalizedUser = rawUser.lowercase()

                val db = readableDatabase
                val cursor = db.rawQuery("SELECT * FROM $TABLE_USERS WHERE LOWER(username) = ?", arrayOf(normalizedUser))

                if (!cursor.moveToFirst()) {
                    cursor.close()
                    postToUI { callback(false, "Username tidak ditemukan!", null) }
                    return@execute
                }

                val id = cursor.getLong(cursor.getColumnIndexOrThrow("id"))
                val storedUsername = cursor.getString(cursor.getColumnIndexOrThrow("username"))
                val storedHash = cursor.getString(cursor.getColumnIndexOrThrow("password_hash"))
                val storedSalt = cursor.getString(cursor.getColumnIndexOrThrow("salt"))
                val createdAt = cursor.getLong(cursor.getColumnIndexOrThrow("created_at"))
                val cloudIdColIdx = cursor.getColumnIndex("cloud_id")
                val cloudIdVal = if (cloudIdColIdx != -1) cursor.getLong(cloudIdColIdx) else 0L
                cursor.close()

                val isMatch = PasswordHasher.verifyPassword(p, storedSalt, storedHash)
                if (isMatch) {
                    val user = UserEntity(id, storedUsername, storedHash, storedSalt, createdAt, cloudIdVal)
                    currentUser = user

                    val prefs = Gdx.app.getPreferences("math_of_the_dead_user_session")
                    prefs.putLong("last_user_id", id)
                    prefs.flush()

                    // Self-healing migration: if user has no cloud_id, sync user to cloud to obtain cloud_id
                    if (cloudIdVal <= 0L) {
                        SupabaseApiHelper.syncUser(user) { _, _, cloudId ->
                            if (cloudId != null && cloudId > 0L) {
                                updateUserCloudId(id, cloudId)
                            }
                        }
                    }

                    postToUI { callback(true, "Selamat datang, $storedUsername!", user) }
                } else {
                    postToUI { callback(false, "Password salah!", null) }
                }
            } catch (e: Throwable) {
                Gdx.app.error("Database", "Error in login: ${e.localizedMessage}", e)
                postToUI { callback(false, "Error login!", null) }
            }
        }
    }

    // --- QUESTION REPOSITORY IMPLEMENTATION ---

    override fun getQuestionsForUser(ownerId: Long, query: String, callback: (List<QuestionEntity>) -> Unit) {
        executor.execute {
            try {
                val db = readableDatabase
                val list = mutableListOf<QuestionEntity>()
                val qTrim = query.trim()

                val sql = if (qTrim.isEmpty()) {
                    "SELECT * FROM $TABLE_QUESTIONS WHERE owner_id = ? ORDER BY created_at DESC"
                } else {
                    "SELECT * FROM $TABLE_QUESTIONS WHERE owner_id = ? AND text LIKE ? ORDER BY created_at DESC"
                }
                val args = if (qTrim.isEmpty()) arrayOf(ownerId.toString()) else arrayOf(ownerId.toString(), "%$qTrim%")

                val cursor = db.rawQuery(sql, args)
                val cloudIdColIdx = cursor.getColumnIndex("cloud_id")
                while (cursor.moveToNext()) {
                    val cloudIdVal = if (cloudIdColIdx != -1) cursor.getLong(cloudIdColIdx) else 0L
                    list.add(QuestionEntity(
                        id = cursor.getLong(cursor.getColumnIndexOrThrow("id")),
                        ownerId = cursor.getLong(cursor.getColumnIndexOrThrow("owner_id")),
                        text = cursor.getString(cursor.getColumnIndexOrThrow("text")),
                        answer = cursor.getInt(cursor.getColumnIndexOrThrow("answer")),
                        createdAt = cursor.getLong(cursor.getColumnIndexOrThrow("created_at")),
                        updatedAt = cursor.getLong(cursor.getColumnIndexOrThrow("updated_at")),
                        cloudId = cloudIdVal
                    ))
                }
                cursor.close()

                postToUI { callback(list) }
            } catch (e: Throwable) {
                Gdx.app.error("Database", "Error in getQuestionsForUser: ${e.localizedMessage}", e)
                postToUI { callback(emptyList()) }
            }
        }
    }

    override fun insertQuestion(ownerId: Long, text: String, answer: Int, callback: (Boolean, String, Long) -> Unit) {
        executor.execute {
            try {
                val db = writableDatabase
                val t = text.trim()
                val now = System.currentTimeMillis()

                val checkCursor = db.rawQuery("SELECT id FROM $TABLE_QUESTIONS WHERE owner_id = ? AND text = ?", arrayOf(ownerId.toString(), t))
                if (checkCursor.moveToFirst()) {
                    checkCursor.close()
                    postToUI { callback(false, "Soal '$t' sudah ada di Bank Soal!", -1L) }
                    return@execute
                }
                checkCursor.close()

                val values = ContentValues().apply {
                    put("owner_id", ownerId)
                    put("text", t)
                    put("answer", answer)
                    put("created_at", now)
                    put("updated_at", now)
                    put("cloud_id", 0)
                }

                val id = db.insert(TABLE_QUESTIONS, null, values)
                if (id != -1L) {
                    val newQ = QuestionEntity(id, ownerId, t, answer, now, now)
                    SupabaseApiHelper.syncQuestion(newQ)
                    postToUI { callback(true, "Soal berhasil disimpan!", id) }
                } else {
                    postToUI { callback(false, "Gagal menyimpan soal!", -1L) }
                }
            } catch (e: Throwable) {
                Gdx.app.error("Database", "Error in insertQuestion: ${e.localizedMessage}", e)
                postToUI { callback(false, "Gagal menyimpan soal!", -1L) }
            }
        }
    }

    override fun updateQuestion(questionId: Long, ownerId: Long, text: String, answer: Int, callback: (Boolean, String) -> Unit) {
        executor.execute {
            try {
                val db = writableDatabase
                val t = text.trim()
                val now = System.currentTimeMillis()

                val values = ContentValues().apply {
                    put("text", t)
                    put("answer", answer)
                    put("updated_at", now)
                }

                val rows = db.update(TABLE_QUESTIONS, values, "id = ? AND owner_id = ?", arrayOf(questionId.toString(), ownerId.toString()))
                if (rows > 0) {
                    val updatedQ = QuestionEntity(questionId, ownerId, t, answer, now, now)
                    SupabaseApiHelper.syncQuestion(updatedQ)
                    postToUI { callback(true, "Soal berhasil diperbarui!") }
                } else {
                    postToUI { callback(false, "Gagal memperbarui soal!") }
                }
            } catch (e: Throwable) {
                Gdx.app.error("Database", "Error in updateQuestion: ${e.localizedMessage}", e)
                postToUI { callback(false, "Gagal memperbarui soal!") }
            }
        }
    }

    override fun deleteQuestion(questionId: Long, ownerId: Long, callback: (Boolean, String) -> Unit) {
        executor.execute {
            try {
                val db = writableDatabase
                val rows = db.delete(TABLE_QUESTIONS, "id = ? AND owner_id = ?", arrayOf(questionId.toString(), ownerId.toString()))
                if (rows > 0) {
                    SupabaseApiHelper.deleteQuestionRemote(questionId)
                    postToUI { callback(true, "Soal berhasil dihapus!") }
                } else {
                    postToUI { callback(false, "Gagal menghapus soal!") }
                }
            } catch (e: Throwable) {
                Gdx.app.error("Database", "Error in deleteQuestion: ${e.localizedMessage}", e)
                postToUI { callback(false, "Gagal menghapus soal!") }
            }
        }
    }

    // --- CUSTOM LEVEL REPOSITORY IMPLEMENTATION ---

    override fun getCustomLevelsForUser(ownerId: Long, callback: (List<CustomLevelEntity>) -> Unit) {
        executor.execute {
            try {
                val db = readableDatabase
                val list = mutableListOf<CustomLevelEntity>()

                val cursor = db.rawQuery("""
                    SELECT c.*, COUNT(lq.question_id) as q_count
                    FROM $TABLE_CUSTOM_LEVELS c
                    LEFT JOIN $TABLE_LEVEL_QUESTIONS lq ON c.id = lq.level_id
                    WHERE c.owner_id = ?
                    GROUP BY c.id
                    ORDER BY c.created_at DESC
                """.trimIndent(), arrayOf(ownerId.toString()))

                val themeColIdx = cursor.getColumnIndex("theme_level")
                val shareCodeColIdx = cursor.getColumnIndex("share_code")
                val creatorColIdx = cursor.getColumnIndex("creator_username")
                val readOnlyColIdx = cursor.getColumnIndex("is_read_only")

                while (cursor.moveToNext()) {
                    val themeVal = if (themeColIdx != -1) cursor.getInt(themeColIdx).coerceIn(1, 10) else 1
                    val codeVal = if (shareCodeColIdx != -1) cursor.getString(shareCodeColIdx) ?: "" else ""
                    val creatorVal = if (creatorColIdx != -1) cursor.getString(creatorColIdx) ?: "" else ""
                    val readOnlyVal = if (readOnlyColIdx != -1) cursor.getInt(readOnlyColIdx) == 1 else false

                    list.add(CustomLevelEntity(
                        id = cursor.getLong(cursor.getColumnIndexOrThrow("id")),
                        ownerId = cursor.getLong(cursor.getColumnIndexOrThrow("owner_id")),
                        title = cursor.getString(cursor.getColumnIndexOrThrow("title")),
                        seed = cursor.getLong(cursor.getColumnIndexOrThrow("seed")),
                        bestScore = cursor.getInt(cursor.getColumnIndexOrThrow("best_score")),
                        createdAt = cursor.getLong(cursor.getColumnIndexOrThrow("created_at")),
                        questionCount = cursor.getInt(cursor.getColumnIndexOrThrow("q_count")),
                        themeLevel = themeVal,
                        shareCode = codeVal,
                        creatorUsername = creatorVal,
                        isReadOnly = readOnlyVal
                    ))
                }
                cursor.close()

                postToUI { callback(list) }
            } catch (e: Throwable) {
                Gdx.app.error("Database", "Error in getCustomLevelsForUser: ${e.localizedMessage}", e)
                postToUI { callback(emptyList()) }
            }
        }
    }

    override fun createCustomLevel(
        ownerId: Long,
        title: String,
        themeLevel: Int,
        questionIds: List<Long>,
        shareCode: String,
        callback: (Boolean, String, Long) -> Unit
    ) {
        executor.execute {
            if (questionIds.size !in 1..30) {
                postToUI { callback(false, "Level kustom harus berisi 1 - 30 soal!", -1L) }
                return@execute
            }

            val db = writableDatabase
            db.beginTransaction()
            try {
                val seed = System.currentTimeMillis()
                val now = System.currentTimeMillis()
                val finalCode = if (shareCode.trim().length == 6) shareCode.trim().uppercase() else ShareCodeGenerator.generate()

                val values = ContentValues().apply {
                    put("owner_id", ownerId)
                    put("title", title.trim())
                    put("name", title.trim())
                    put("seed", seed)
                    put("theme_level", themeLevel.coerceIn(1, 10))
                    put("map_level", themeLevel.coerceIn(1, 10))
                    put("share_code", finalCode)
                    put("creator_username", currentUser?.username ?: "")
                    put("is_read_only", 0)
                    put("best_score", 0)
                    put("created_at", now)
                }

                val levelId = db.insertOrThrow(TABLE_CUSTOM_LEVELS, null, values)

                for ((idx, qId) in questionIds.withIndex()) {
                    val qVal = ContentValues().apply {
                        put("level_id", levelId)
                        put("question_id", qId)
                        put("position", idx)
                    }
                    db.insertOrThrow(TABLE_LEVEL_QUESTIONS, null, qVal)
                }

                db.setTransactionSuccessful()

                val newLevel = CustomLevelEntity(
                    id = levelId,
                    ownerId = ownerId,
                    title = title.trim(),
                    seed = seed,
                    bestScore = 0,
                    createdAt = now,
                    questionCount = questionIds.size,
                    themeLevel = themeLevel,
                    shareCode = finalCode,
                    creatorUsername = currentUser?.username ?: "",
                    isReadOnly = false
                )
                val levelQuestionsList = mutableListOf<QuestionEntity>()
                for (qId in questionIds) {
                    val qCursor = db.rawQuery("SELECT * FROM $TABLE_QUESTIONS WHERE id = ?", arrayOf(qId.toString()))
                    if (qCursor.moveToFirst()) {
                        val cloudIdIdx = qCursor.getColumnIndex("cloud_id")
                        val cloudIdVal = if (cloudIdIdx != -1) qCursor.getLong(cloudIdIdx) else 0L
                        levelQuestionsList.add(
                            QuestionEntity(
                                id = qCursor.getLong(qCursor.getColumnIndexOrThrow("id")),
                                ownerId = qCursor.getLong(qCursor.getColumnIndexOrThrow("owner_id")),
                                text = qCursor.getString(qCursor.getColumnIndexOrThrow("text")),
                                answer = qCursor.getInt(qCursor.getColumnIndexOrThrow("answer")),
                                createdAt = qCursor.getLong(qCursor.getColumnIndexOrThrow("created_at")),
                                updatedAt = qCursor.getLong(qCursor.getColumnIndexOrThrow("updated_at")),
                                cloudId = cloudIdVal
                            )
                        )
                    }
                    qCursor.close()
                }

                SupabaseApiHelper.syncCustomLevel(newLevel, levelQuestionsList)

                postToUI { callback(true, "Level Kustom '$title' berhasil dibuat!", levelId) }
            } catch (e: Throwable) {
                Gdx.app.error("Database", "Error in createCustomLevel: ${e.localizedMessage}", e)
                postToUI { callback(false, "Gagal membuat Level Kustom!", -1L) }
            } finally {
                db.endTransaction()
            }
        }
    }

    override fun updateCustomLevel(
        levelId: Long,
        ownerId: Long,
        title: String,
        themeLevel: Int,
        questionIds: List<Long>,
        shareCode: String,
        callback: (Boolean, String) -> Unit
    ) {
        executor.execute {
            if (questionIds.size !in 1..30) {
                postToUI { callback(false, "Level kustom harus berisi 1 - 30 soal!") }
                return@execute
            }

            val db = writableDatabase
            db.beginTransaction()
            try {
                val values = ContentValues().apply {
                    put("title", title.trim())
                    put("name", title.trim())
                    put("theme_level", themeLevel.coerceIn(1, 10))
                    put("map_level", themeLevel.coerceIn(1, 10))
                    if (shareCode.trim().length == 6) {
                        put("share_code", shareCode.trim().uppercase())
                    }
                }
                db.update(TABLE_CUSTOM_LEVELS, values, "id = ? AND owner_id = ?", arrayOf(levelId.toString(), ownerId.toString()))

                db.delete(TABLE_LEVEL_QUESTIONS, "level_id = ?", arrayOf(levelId.toString()))
                for ((idx, qId) in questionIds.withIndex()) {
                    val qVal = ContentValues().apply {
                        put("level_id", levelId)
                        put("question_id", qId)
                        put("position", idx)
                    }
                    db.insertOrThrow(TABLE_LEVEL_QUESTIONS, null, qVal)
                }

                db.setTransactionSuccessful()

                val updatedLevel = CustomLevelEntity(
                    id = levelId,
                    ownerId = ownerId,
                    title = title.trim(),
                    seed = 0L,
                    bestScore = 0,
                    createdAt = System.currentTimeMillis(),
                    questionCount = questionIds.size,
                    themeLevel = themeLevel,
                    shareCode = shareCode
                )
                val levelQuestionsList = mutableListOf<QuestionEntity>()
                for (qId in questionIds) {
                    val qCursor = db.rawQuery("SELECT * FROM $TABLE_QUESTIONS WHERE id = ?", arrayOf(qId.toString()))
                    if (qCursor.moveToFirst()) {
                        val cloudIdIdx = qCursor.getColumnIndex("cloud_id")
                        val cloudIdVal = if (cloudIdIdx != -1) qCursor.getLong(cloudIdIdx) else 0L
                        levelQuestionsList.add(
                            QuestionEntity(
                                id = qCursor.getLong(qCursor.getColumnIndexOrThrow("id")),
                                ownerId = qCursor.getLong(qCursor.getColumnIndexOrThrow("owner_id")),
                                text = qCursor.getString(qCursor.getColumnIndexOrThrow("text")),
                                answer = qCursor.getInt(qCursor.getColumnIndexOrThrow("answer")),
                                createdAt = qCursor.getLong(qCursor.getColumnIndexOrThrow("created_at")),
                                updatedAt = qCursor.getLong(qCursor.getColumnIndexOrThrow("updated_at")),
                                cloudId = cloudIdVal
                            )
                        )
                    }
                    qCursor.close()
                }

                SupabaseApiHelper.syncCustomLevel(updatedLevel, levelQuestionsList)

                postToUI { callback(true, "Level Kustom diperbarui!") }
            } catch (e: Throwable) {
                Gdx.app.error("Database", "Error in updateCustomLevel: ${e.localizedMessage}", e)
                postToUI { callback(false, "Gagal memperbarui Level Kustom!") }
            } finally {
                db.endTransaction()
            }
        }
    }

    override fun deleteCustomLevel(levelId: Long, ownerId: Long, callback: (Boolean, String) -> Unit) {
        executor.execute {
            try {
                val db = writableDatabase
                val rows = db.delete(TABLE_CUSTOM_LEVELS, "id = ? AND owner_id = ?", arrayOf(levelId.toString(), ownerId.toString()))
                if (rows > 0) {
                    val remoteOwnerId = SupabaseApiHelper.fetchRemoteUserIdSync(currentUser?.username ?: "") ?: ownerId
                    SupabaseApiHelper.deleteCustomLevelRemote(levelId, remoteOwnerId, "UserDeleteLevel")
                    postToUI { callback(true, "Level Kustom dihapus!") }
                } else {
                    postToUI { callback(false, "Gagal menghapus Level Kustom!") }
                }
            } catch (e: Throwable) {
                Gdx.app.error("Database", "Error in deleteCustomLevel: ${e.localizedMessage}", e)
                postToUI { callback(false, "Gagal menghapus Level Kustom!") }
            }
        }
    }

    override fun getQuestionsForCustomLevel(levelId: Long, callback: (List<QuestionEntity>) -> Unit) {
        executor.execute {
            try {
                val db = readableDatabase
                val list = mutableListOf<QuestionEntity>()

                val cursor = db.rawQuery("""
                    SELECT q.*
                    FROM $TABLE_QUESTIONS q
                    JOIN $TABLE_LEVEL_QUESTIONS lq ON q.id = lq.question_id
                    WHERE lq.level_id = ?
                    ORDER BY lq.position ASC
                """.trimIndent(), arrayOf(levelId.toString()))

                while (cursor.moveToNext()) {
                    list.add(QuestionEntity(
                        id = cursor.getLong(cursor.getColumnIndexOrThrow("id")),
                        ownerId = cursor.getLong(cursor.getColumnIndexOrThrow("owner_id")),
                        text = cursor.getString(cursor.getColumnIndexOrThrow("text")),
                        answer = cursor.getInt(cursor.getColumnIndexOrThrow("answer")),
                        createdAt = cursor.getLong(cursor.getColumnIndexOrThrow("created_at")),
                        updatedAt = cursor.getLong(cursor.getColumnIndexOrThrow("updated_at"))
                    ))
                }
                cursor.close()

                postToUI { callback(list) }
            } catch (e: Throwable) {
                Gdx.app.error("Database", "Error in getQuestionsForCustomLevel: ${e.localizedMessage}", e)
                postToUI { callback(emptyList()) }
            }
        }
    }

    override fun updateCustomLevelBestScore(levelId: Long, score: Int) {
        executor.execute {
            try {
                val db = writableDatabase
                db.execSQL("UPDATE $TABLE_CUSTOM_LEVELS SET best_score = MAX(best_score, ?) WHERE id = ?", arrayOf(score, levelId))
            } catch (_: Throwable) {
            }
        }
    }

    // --- PROGRESS REPOSITORY IMPLEMENTATION ---

    override fun getProgress(userId: Long, levelNumber: Int, callback: (ProgressEntity?) -> Unit) {
        executor.execute {
            try {
                val db = readableDatabase
                var prog: ProgressEntity? = null

                val cursor = db.rawQuery("SELECT * FROM $TABLE_PROGRESS WHERE user_id = ? AND level = ?", arrayOf(userId.toString(), levelNumber.toString()))
                if (cursor.moveToFirst()) {
                    prog = ProgressEntity(
                        userId = cursor.getLong(cursor.getColumnIndexOrThrow("user_id")),
                        levelNumber = cursor.getInt(cursor.getColumnIndexOrThrow("level")),
                        stars = cursor.getInt(cursor.getColumnIndexOrThrow("stars")),
                        bestScore = cursor.getInt(cursor.getColumnIndexOrThrow("best_score")),
                        bestTimeSeconds = cursor.getInt(cursor.getColumnIndexOrThrow("best_time")).toFloat()
                    )
                }
                cursor.close()

                postToUI { callback(prog) }
            } catch (e: Throwable) {
                Gdx.app.error("Database", "Error in getProgress: ${e.localizedMessage}", e)
                postToUI { callback(null) }
            }
        }
    }

    override fun saveProgress(userId: Long, levelNumber: Int, stars: Int, bestScore: Int, bestTimeSeconds: Float, callback: (Boolean) -> Unit) {
        executor.execute {
            try {
                val db = writableDatabase
                val values = ContentValues().apply {
                    put("user_id", userId)
                    put("level", levelNumber)
                    put("stars", stars)
                    put("best_score", bestScore)
                    put("best_time", bestTimeSeconds.toInt())
                }
                val rowId = db.insertWithOnConflict(TABLE_PROGRESS, null, values, SQLiteDatabase.CONFLICT_REPLACE)
                val success = rowId != -1L

                if (success) {
                    val newProg = ProgressEntity(userId, levelNumber, stars, bestScore, bestTimeSeconds)
                    SupabaseApiHelper.syncProgress(newProg)
                }

                postToUI { callback(success) }
            } catch (e: Throwable) {
                Gdx.app.error("Database", "Error in saveProgress: ${e.localizedMessage}", e)
                postToUI { callback(false) }
            }
        }
    }

    override fun getAllProgress(userId: Long, callback: (List<ProgressEntity>) -> Unit) {
        executor.execute {
            try {
                val db = readableDatabase
                val list = mutableListOf<ProgressEntity>()

                val cursor = db.rawQuery("SELECT * FROM $TABLE_PROGRESS WHERE user_id = ?", arrayOf(userId.toString()))
                while (cursor.moveToNext()) {
                    list.add(ProgressEntity(
                        userId = cursor.getLong(cursor.getColumnIndexOrThrow("user_id")),
                        levelNumber = cursor.getInt(cursor.getColumnIndexOrThrow("level")),
                        stars = cursor.getInt(cursor.getColumnIndexOrThrow("stars")),
                        bestScore = cursor.getInt(cursor.getColumnIndexOrThrow("best_score")),
                        bestTimeSeconds = cursor.getInt(cursor.getColumnIndexOrThrow("best_time")).toFloat()
                    ))
                }
                cursor.close()

                postToUI { callback(list) }
            } catch (e: Throwable) {
                Gdx.app.error("Database", "Error in getAllProgress: ${e.localizedMessage}", e)
                postToUI { callback(emptyList()) }
            }
        }
    }
}
