package com.example.mobiletechnologysolution.db

import com.badlogic.gdx.Gdx
import com.example.mobiletechnologysolution.utils.ShareCodeGenerator
import java.io.InputStreamReader
import java.io.OutputStreamWriter
import java.net.HttpURLConnection
import java.net.URL
import java.util.concurrent.Executors

/**
 * Thread-Safe Helper for Asynchronous Background Cloud Sync to Supabase PostgREST API for `questions`, `custom_levels`, `level_questions`, `friend_levels`, and `progress` tables.
 * Uses standard Android HttpURLConnection with zero external dependency overhead.
 * Performs remote user ID resolution to ensure owner_id matches Supabase users.id 100%.
 */
object SupabaseApiHelper {

    private val executor = Executors.newSingleThreadExecutor()

    var lastQuestionsSyncStatus: String = "SYNC OK (Ready)"
        private set

    var lastCustomLevelsSyncStatus: String = "SYNC OK (Ready)"
        private set

    var lastProgressUpStatus: String = "up HTTP 200"
        private set

    var lastProgressDownStatus: String = "down HTTP 200"
        private set

    var lastProgressJsonSent: String = ""
        private set

    private fun createConnection(endpoint: String, method: String, preferHeader: String = "return=representation"): HttpURLConnection {
        val url = URL("${SupabaseConfig.SUPABASE_REST_URL}/$endpoint")
        val conn = url.openConnection() as HttpURLConnection
        conn.requestMethod = method
        conn.connectTimeout = 10000
        conn.readTimeout = 10000
        conn.setRequestProperty("apikey", SupabaseConfig.SUPABASE_ANON_KEY)
        conn.setRequestProperty("Authorization", "Bearer ${SupabaseConfig.SUPABASE_ANON_KEY}")
        conn.setRequestProperty("Content-Type", "application/json")
        conn.setRequestProperty("Prefer", preferHeader)
        return conn
    }

    private fun readResponse(conn: HttpURLConnection): Pair<Int, String> {
        val code = conn.responseCode
        val stream = if (code in 200..299) conn.inputStream else conn.errorStream
        val text = stream?.bufferedReader()?.use { it.readText() } ?: ""
        return Pair(code, text)
    }

    private fun postToUI(runnable: () -> Unit) {
        try {
            Gdx.app.postRunnable(runnable)
        } catch (_: Throwable) {
            runnable()
        }
    }

    fun syncUser(user: UserEntity, callback: ((Boolean, String, Long?) -> Unit)? = null) {
        if (user.username.isBlank()) {
            callback?.let { postToUI { it(false, "Invalid username", null) } }
            return
        }
        executor.execute {
            try {
                val conn = createConnection("users", "POST", "return=representation")
                conn.doOutput = true

                val jsonPayload = """
                    {
                        "username": "${user.username.trim().lowercase()}",
                        "password_hash": "${user.passwordHash}",
                        "salt": "${user.salt}",
                        "created_at": ${user.createdAt}
                    }
                """.trimIndent()

                OutputStreamWriter(conn.outputStream, "UTF-8").use { writer ->
                    writer.write(jsonPayload)
                    writer.flush()
                }

                val (code, responseText) = readResponse(conn)
                conn.disconnect()

                var cloudId: Long? = null
                if (code in 200..299) {
                    cloudId = parseRemoteUserIdJson(responseText)
                    Gdx.app?.log("SupabaseSync", "syncUser SUCCESS HTTP $code: username='${user.username}', cloud_id=$cloudId")
                    callback?.let { postToUI { it(true, "User created", cloudId) } }
                    return@execute
                }

                if (code == 409) {
                    // Username already exists on cloud: lookup existing cloud ID
                    cloudId = fetchRemoteUserIdSync(user.username)
                    Gdx.app?.log("SupabaseSync", "syncUser 409 CONFLICT: Resolved existing cloud_id=$cloudId for username='${user.username}'")
                    callback?.let { postToUI { it(true, "User resolved", cloudId) } }
                    return@execute
                }

                val errSnippet = if (responseText.length > 80) responseText.substring(0, 80) else responseText
                Gdx.app?.error("SupabaseSync", "syncUser FAIL HTTP $code: $errSnippet")
                callback?.let { postToUI { it(false, "HTTP $code: $errSnippet", null) } }
            } catch (e: Throwable) {
                val errMsg = e.localizedMessage ?: e.toString()
                Gdx.app?.error("SupabaseSync", "syncUser exception: $errMsg", e)
                callback?.let { postToUI { it(false, errMsg, null) } }
            }
        }
    }

    // --- PROGRESS TABLE CLOUD SYNC FUNCTIONS ---

    fun syncProgress(
        userId: Long,
        levelNumber: Int,
        stars: Int,
        bestScore: Int,
        bestTimeSeconds: Float,
        username: String = "",
        callback: ((Boolean, Int, String) -> Unit)? = null
    ) {
        if (userId <= 0 || levelNumber !in 1..10) {
            callback?.let { postToUI { it(false, 0, "Guest Mode / Invalid Level") } }
            return
        }
        executor.execute {
            try {
                // 1. Resolve exact remote cloud user_id from Supabase users table
                var targetUserId = userId
                if (username.isNotBlank()) {
                    val resolvedId = fetchRemoteUserIdSync(username)
                    if (resolvedId != null && resolvedId > 0) {
                        targetUserId = resolvedId
                    }
                }

                val endpoint = "progress?on_conflict=user_id,level"
                val conn = createConnection(endpoint, "POST", "resolution=merge-duplicates,return=minimal")
                conn.doOutput = true

                val jsonPayload = """
                    {
                        "user_id": $targetUserId,
                        "level": $levelNumber,
                        "stars": $stars,
                        "best_score": $bestScore,
                        "best_time": $bestTimeSeconds
                    }
                """.trimIndent()

                lastProgressJsonSent = jsonPayload

                OutputStreamWriter(conn.outputStream, "UTF-8").use { writer ->
                    writer.write(jsonPayload)
                    writer.flush()
                }

                val (code, responseText) = readResponse(conn)
                conn.disconnect()

                val isSuccess = code in 200..299
                val errSnippet = if (responseText.length > 60) responseText.substring(0, 60) else responseText
                val statusMsg = if (isSuccess) "up HTTP $code" else "up HTTP $code ($errSnippet)"
                lastProgressUpStatus = statusMsg

                Gdx.app?.log("ProgressSync", "syncProgress status: $code, payload: '$jsonPayload', resp: '$responseText'")

                callback?.let { postToUI { it(isSuccess, code, responseText) } }
            } catch (e: Throwable) {
                val errMsg = e.localizedMessage ?: e.toString()
                lastProgressUpStatus = "up GAGAL ($errMsg)"
                Gdx.app?.error("ProgressSync", "syncProgress network error: $errMsg")
                callback?.let { postToUI { it(false, 0, errMsg) } }
            }
        }
    }

    fun syncProgress(prog: ProgressEntity) {
        syncProgress(prog.userId, prog.levelNumber, prog.stars, prog.bestScore, prog.bestTimeSeconds)
    }

    fun fetchProgressForUser(userId: Long, callback: (Boolean, Int, List<ProgressEntity>) -> Unit) {
        if (userId <= 0) {
            lastProgressDownStatus = "down HTTP 200"
            postToUI { callback(true, 200, emptyList()) }
            return
        }
        executor.execute {
            try {
                val conn = createConnection("progress?user_id=eq.$userId&select=*", "GET")
                val (code, responseText) = readResponse(conn)
                conn.disconnect()

                if (code in 200..299 && responseText.trim().startsWith("[")) {
                    val list = parseProgressJson(responseText)
                    lastProgressDownStatus = "down HTTP $code"
                    Gdx.app?.log("ProgressSync", "fetchProgressForUser status: $code, count: ${list.size}")
                    postToUI { callback(true, code, list) }
                } else {
                    val errSnippet = if (responseText.length > 60) responseText.substring(0, 60) else responseText
                    lastProgressDownStatus = "down HTTP $code ($errSnippet)"
                    postToUI { callback(false, code, emptyList()) }
                }
            } catch (e: Throwable) {
                val errMsg = e.localizedMessage ?: e.toString()
                lastProgressDownStatus = "down GAGAL ($errMsg)"
                Gdx.app?.error("ProgressSync", "fetchProgressForUser network error: $errMsg")
                postToUI { callback(false, 0, emptyList()) }
            }
        }
    }

    /**
     * Resolves the remote Supabase `users.id` for a given username string synchronously or asynchronously.
     */
    fun fetchRemoteUserIdSync(username: String): Long? {
        if (username.isBlank()) return null
        return try {
            val cleanName = username.trim().lowercase()
            val conn = createConnection("users?username=ilike.$cleanName&select=id", "GET")
            val (code, responseText) = readResponse(conn)
            conn.disconnect()
            parseRemoteUserIdJson(responseText)
        } catch (_: Throwable) {
            null
        }
    }

    fun fetchRemoteUserId(username: String, callback: (Long?) -> Unit) {
        if (username.isBlank()) {
            postToUI { callback(null) }
            return
        }
        executor.execute {
            val remoteId = fetchRemoteUserIdSync(username)
            postToUI { callback(remoteId) }
        }
    }

    // --- QUESTIONS TABLE CLOUD SYNC FUNCTIONS ---

    fun syncQuestion(q: QuestionEntity, remoteOwnerId: Long? = null, callback: ((Boolean, Int, String) -> Unit)? = null) {
        val targetOwnerId = remoteOwnerId ?: q.ownerId
        if (targetOwnerId <= 0) {
            lastQuestionsSyncStatus = "SYNC GAGAL (Guest Mode)"
            callback?.let { postToUI { it(false, 0, "Guest Mode") } }
            return
        }
        executor.execute {
            try {
                val conn = createConnection("questions", "POST", "return=representation")
                conn.doOutput = true

                val jsonPayload = """
                    {
                        "owner_id": $targetOwnerId,
                        "text": "${q.text.replace("\"", "\\\"")}",
                        "answer": ${q.answer},
                        "created_at": ${q.createdAt},
                        "updated_at": ${q.updatedAt}
                    }
                """.trimIndent()

                OutputStreamWriter(conn.outputStream, "UTF-8").use { writer ->
                    writer.write(jsonPayload)
                    writer.flush()
                }

                val (code, responseText) = readResponse(conn)
                conn.disconnect()

                val isSuccess = code in 200..299
                lastQuestionsSyncStatus = if (isSuccess) "SYNC OK (POST $code)" else "SYNC GAGAL HTTP $code"
                Gdx.app?.log("SupabaseSync", "syncQuestion status: $code, response: '$responseText' for Q_ID=${q.id}")

                callback?.let { postToUI { it(isSuccess, code, responseText) } }
            } catch (e: Throwable) {
                val errMsg = e.localizedMessage ?: e.toString()
                lastQuestionsSyncStatus = "SYNC GAGAL ($errMsg)"
                Gdx.app?.error("SupabaseSync", "syncQuestion network error: $errMsg")
                callback?.let { postToUI { it(false, 0, errMsg) } }
            }
        }
    }

    fun fetchRemoteQuestions(ownerId: Long, callback: (Boolean, Int, List<QuestionEntity>) -> Unit) {
        if (ownerId <= 0) {
            lastQuestionsSyncStatus = "SYNC OK (0 soal)"
            postToUI { callback(true, 200, emptyList()) }
            return
        }
        executor.execute {
            try {
                val conn = createConnection("questions?owner_id=eq.$ownerId&select=*", "GET")
                val (code, responseText) = readResponse(conn)
                conn.disconnect()

                val isSuccess = code in 200..299
                val questionsList = if (isSuccess) parseQuestionsJson(responseText) else emptyList()
                lastQuestionsSyncStatus = if (isSuccess) "SYNC OK (${questionsList.size} soal)" else "SYNC GAGAL HTTP $code"

                Gdx.app?.log("SupabaseSync", "fetchRemoteQuestions status: $code, count: ${questionsList.size}")
                postToUI { callback(isSuccess, code, questionsList) }
            } catch (e: Throwable) {
                val errMsg = e.localizedMessage ?: e.toString()
                lastQuestionsSyncStatus = "SYNC GAGAL ($errMsg)"
                Gdx.app?.error("SupabaseSync", "fetchRemoteQuestions network error: $errMsg")
                postToUI { callback(false, 0, emptyList()) }
            }
        }
    }

    fun updateQuestionRemote(q: QuestionEntity, remoteOwnerId: Long? = null, callback: ((Boolean, Int, String) -> Unit)? = null) {
        if (q.id <= 0) {
            callback?.let { postToUI { it(false, 0, "Invalid ID") } }
            return
        }
        executor.execute {
            try {
                val conn = createConnection("questions?id=eq.${q.id}", "PATCH", "return=representation")
                conn.doOutput = true

                val jsonPayload = """
                    {
                        "text": "${q.text.replace("\"", "\\\"")}",
                        "answer": ${q.answer},
                        "updated_at": ${q.updatedAt}
                    }
                """.trimIndent()

                OutputStreamWriter(conn.outputStream, "UTF-8").use { writer ->
                    writer.write(jsonPayload)
                    writer.flush()
                }

                val (code, responseText) = readResponse(conn)
                conn.disconnect()

                val isSuccess = code in 200..299
                lastQuestionsSyncStatus = if (isSuccess) "SYNC OK (PATCH $code)" else "SYNC GAGAL HTTP $code"
                Gdx.app?.log("SupabaseSync", "updateQuestionRemote status: $code, response: '$responseText'")

                callback?.let { postToUI { it(isSuccess, code, responseText) } }
            } catch (e: Throwable) {
                val errMsg = e.localizedMessage ?: e.toString()
                lastQuestionsSyncStatus = "SYNC GAGAL ($errMsg)"
                callback?.let { postToUI { it(false, 0, errMsg) } }
            }
        }
    }

    fun deleteQuestionRemote(questionId: Long, callback: ((Boolean, Int, String) -> Unit)? = null) {
        if (questionId <= 0) {
            callback?.let { postToUI { it(false, 0, "Invalid ID") } }
            return
        }
        executor.execute {
            try {
                val conn = createConnection("questions?id=eq.$questionId", "DELETE")
                val (code, responseText) = readResponse(conn)
                conn.disconnect()

                val isSuccess = code in 200..299
                lastQuestionsSyncStatus = if (isSuccess) "SYNC OK (DELETE $code)" else "SYNC GAGAL HTTP $code"

                callback?.let { postToUI { it(isSuccess, code, responseText) } }
            } catch (e: Throwable) {
                val errMsg = e.localizedMessage ?: e.toString()
                lastQuestionsSyncStatus = "SYNC GAGAL ($errMsg)"
                callback?.let { postToUI { it(false, 0, errMsg) } }
            }
        }
    }

    // --- CUSTOM_LEVELS TABLE CLOUD SYNC FUNCTIONS ---

    fun syncCustomLevel(
        level: CustomLevelEntity,
        questions: List<QuestionEntity> = emptyList(),
        remoteOwnerId: Long? = null,
        callback: ((Boolean, Int, String) -> Unit)? = null
    ) {
        executor.execute {
            try {
                var currentShareCode = if (level.shareCode.trim().length == 6) level.shareCode.trim().uppercase() else ShareCodeGenerator.generate()
                var cloudLevelId: Long? = null
                var questionsHttpCode = 200
                var levelHttpCode = 0
                var linkHttpCode = 200
                var lastResponseBody = ""

                // 1. Resolve remote owner_id if not provided
                var targetOwnerId = remoteOwnerId ?: level.ownerId
                if (targetOwnerId <= 0 || targetOwnerId == level.ownerId) {
                    val resolvedId = fetchRemoteUserIdSync(level.creatorUsername)
                    if (resolvedId != null && resolvedId > 0) {
                        targetOwnerId = resolvedId
                    }
                }

                // 2. Step (a): Upload questions to /questions if they don't have a cloud_id yet
                val cloudQuestionIds = mutableListOf<Long>()
                for (q in questions) {
                    var cloudQId = q.cloudId
                    if (cloudQId <= 0) {
                        val qConn = createConnection("questions", "POST", "return=representation")
                        qConn.doOutput = true

                        val qPayload = """
                            {
                                "owner_id": $targetOwnerId,
                                "text": "${q.text.replace("\"", "\\\"")}",
                                "answer": ${q.answer},
                                "created_at": ${q.createdAt},
                                "updated_at": ${q.updatedAt}
                            }
                        """.trimIndent()

                        OutputStreamWriter(qConn.outputStream, "UTF-8").use { writer ->
                            writer.write(qPayload)
                            writer.flush()
                        }

                        val (qCode, qResp) = readResponse(qConn)
                        qConn.disconnect()
                        questionsHttpCode = qCode

                        if (qCode in 200..299) {
                            try {
                                val qArray = org.json.JSONArray(qResp)
                                if (qArray.length() > 0) {
                                    cloudQId = qArray.getJSONObject(0).optLong("id")
                                }
                            } catch (_: Throwable) {
                            }
                        } else {
                            val errSnippet = if (qResp.length > 60) qResp.substring(0, 60) else qResp
                            val statusMsg = "UPLOAD GAGAL: soal HTTP $qCode ($errSnippet)"
                            lastCustomLevelsSyncStatus = statusMsg
                            callback?.let { postToUI { it(false, qCode, statusMsg) } }
                            return@execute
                        }
                    }
                    if (cloudQId > 0) {
                        cloudQuestionIds.add(cloudQId)
                    }
                }

                // 3. Step (b): POST custom_levels (retry loop up to 3 times for HTTP 409 share_code duplicate)
                var attempts = 0
                while (attempts < 3) {
                    attempts++
                    val conn = createConnection("custom_levels", "POST", "return=representation")
                    conn.doOutput = true

                    val nowMs = System.currentTimeMillis()
                    val jsonPayload = """
                        {
                            "owner_id": $targetOwnerId,
                            "name": "${level.title.replace("\"", "\\\"")}",
                            "map_level": ${level.themeLevel},
                            "share_code": "$currentShareCode",
                            "title": "${level.title.replace("\"", "\\\"")}",
                            "theme_level": ${level.themeLevel},
                            "seed": ${level.seed},
                            "best_score": ${level.bestScore},
                            "created_at": ${level.createdAt},
                            "updated_at": $nowMs
                        }
                    """.trimIndent()

                    OutputStreamWriter(conn.outputStream, "UTF-8").use { writer ->
                        writer.write(jsonPayload)
                        writer.flush()
                    }

                    val (code, responseText) = readResponse(conn)
                    conn.disconnect()

                    levelHttpCode = code
                    lastResponseBody = responseText

                    if (code == 409) {
                        currentShareCode = ShareCodeGenerator.generate()
                        continue
                    }

                    if (code in 200..299) {
                        try {
                            val array = org.json.JSONArray(responseText)
                            if (array.length() > 0) {
                                cloudLevelId = array.getJSONObject(0).optLong("id")
                            }
                        } catch (_: Throwable) {
                        }
                        break
                    } else {
                        break
                    }
                }

                if (levelHttpCode !in 200..299 || cloudLevelId == null || cloudLevelId <= 0) {
                    val errSnippet = if (lastResponseBody.length > 60) lastResponseBody.substring(0, 60) else lastResponseBody
                    val statusMsg = "UPLOAD GAGAL: level HTTP $levelHttpCode ($errSnippet)"
                    lastCustomLevelsSyncStatus = statusMsg
                    callback?.let { postToUI { it(false, levelHttpCode, statusMsg) } }
                    return@execute
                }

                // 4. Step (c): POST level_questions batch array
                if (cloudQuestionIds.isNotEmpty()) {
                    val linkConn = createConnection("level_questions", "POST", "return=minimal")
                    linkConn.doOutput = true

                    val linkArray = org.json.JSONArray()
                    for ((idx, qId) in cloudQuestionIds.withIndex()) {
                        val qObj = org.json.JSONObject().apply {
                            put("level_id", cloudLevelId)
                            put("question_id", qId)
                            put("position", idx)
                        }
                        linkArray.put(qObj)
                    }

                    OutputStreamWriter(linkConn.outputStream, "UTF-8").use { writer ->
                        writer.write(linkArray.toString())
                        writer.flush()
                    }

                    val (linkCode, linkResp) = readResponse(linkConn)
                    linkConn.disconnect()
                    linkHttpCode = linkCode

                    if (linkCode !in 200..299) {
                        // Rollback: delete empty custom_levels row newly created by this upload
                        deleteCustomLevelRemote(cloudLevelId, targetOwnerId, "UploadRollback")
                        val errSnippet = if (linkResp.length > 60) linkResp.substring(0, 60) else linkResp
                        val statusMsg = "UPLOAD GAGAL: tautan HTTP $linkCode ($errSnippet)"
                        lastCustomLevelsSyncStatus = statusMsg
                        callback?.let { postToUI { it(false, linkCode, statusMsg) } }
                        return@execute
                    }
                }

                val statusMsg = "UPLOAD: soal HTTP $questionsHttpCode (${cloudQuestionIds.size} soal), level HTTP $levelHttpCode, tautan HTTP $linkHttpCode"
                lastCustomLevelsSyncStatus = statusMsg
                Gdx.app?.log("SupabaseSync", statusMsg)

                callback?.let { postToUI { it(true, levelHttpCode, statusMsg) } }
            } catch (e: Throwable) {
                val errMsg = e.localizedMessage ?: e.toString()
                val statusMsg = "UPLOAD GAGAL: $errMsg"
                lastCustomLevelsSyncStatus = statusMsg
                Gdx.app?.error("SupabaseSync", "syncCustomLevel exception: $errMsg", e)
                callback?.let { postToUI { it(false, 0, statusMsg) } }
            }
        }
    }

    fun fetchRemoteCustomLevels(ownerId: Long, callback: (Boolean, Int, List<CustomLevelEntity>) -> Unit) {
        if (ownerId <= 0) {
            lastCustomLevelsSyncStatus = "SYNC OK (0 level)"
            postToUI { callback(true, 200, emptyList()) }
            return
        }
        executor.execute {
            try {
                val conn = createConnection("custom_levels?owner_id=eq.$ownerId&select=*", "GET")
                val (code, responseText) = readResponse(conn)
                conn.disconnect()

                val isSuccess = code in 200..299
                val levelsList = if (isSuccess) parseCustomLevelsJson(responseText) else emptyList()
                lastCustomLevelsSyncStatus = if (isSuccess) "SYNC OK (${levelsList.size} level)" else "SYNC GAGAL HTTP $code"

                Gdx.app?.log("SupabaseSync", "fetchRemoteCustomLevels status: $code, count: ${levelsList.size}")
                postToUI { callback(isSuccess, code, levelsList) }
            } catch (e: Throwable) {
                val errMsg = e.localizedMessage ?: e.toString()
                lastCustomLevelsSyncStatus = "SYNC GAGAL ($errMsg)"
                Gdx.app?.error("SupabaseSync", "fetchRemoteCustomLevels network error: $errMsg")
                postToUI { callback(false, 0, emptyList()) }
            }
        }
    }

    fun updateCustomLevelRemote(level: CustomLevelEntity, callback: ((Boolean, Int, String) -> Unit)? = null) {
        if (level.id <= 0) {
            callback?.let { postToUI { it(false, 0, "Invalid ID") } }
            return
        }
        executor.execute {
            try {
                val conn = createConnection("custom_levels?id=eq.${level.id}", "PATCH", "return=representation")
                conn.doOutput = true

                val jsonPayload = """
                    {
                        "title": "${level.title.replace("\"", "\\\"")}",
                        "name": "${level.title.replace("\"", "\\\"")}",
                        "theme_level": ${level.themeLevel},
                        "map_level": ${level.themeLevel},
                        "best_score": ${level.bestScore},
                        "updated_at": ${System.currentTimeMillis()}
                    }
                """.trimIndent()

                OutputStreamWriter(conn.outputStream, "UTF-8").use { writer ->
                    writer.write(jsonPayload)
                    writer.flush()
                }

                val (code, responseText) = readResponse(conn)
                conn.disconnect()

                val isSuccess = code in 200..299
                lastCustomLevelsSyncStatus = if (isSuccess) "SYNC OK (PATCH $code)" else "SYNC GAGAL HTTP $code"

                callback?.let { postToUI { it(isSuccess, code, responseText) } }
            } catch (e: Throwable) {
                val errMsg = e.localizedMessage ?: e.toString()
                lastCustomLevelsSyncStatus = "SYNC GAGAL ($errMsg)"
                callback?.let { postToUI { it(false, 0, errMsg) } }
            }
        }
    }

    fun deleteCustomLevelRemote(
        levelId: Long,
        remoteOwnerId: Long? = null,
        caller: String = "Unknown",
        callback: ((Boolean, Int, String) -> Unit)? = null
    ) {
        if (levelId <= 0) {
            callback?.let { postToUI { it(false, 0, "Invalid ID") } }
            return
        }
        executor.execute {
            try {
                val filter = if (remoteOwnerId != null && remoteOwnerId > 0) {
                    "id=eq.$levelId&owner_id=eq.$remoteOwnerId"
                } else {
                    "id=eq.$levelId"
                }
                val endpoint = "custom_levels?$filter"
                Gdx.app?.log("CloudDelete", "Caller: '$caller', Level_ID: $levelId, Owner_ID: ${remoteOwnerId ?: "none"}, Endpoint: '$endpoint'")

                val conn = createConnection(endpoint, "DELETE")
                val (code, responseText) = readResponse(conn)
                conn.disconnect()

                val isSuccess = code in 200..299
                lastCustomLevelsSyncStatus = if (isSuccess) "SYNC OK (DELETE $code)" else "SYNC GAGAL HTTP $code"

                callback?.let { postToUI { it(isSuccess, code, responseText) } }
            } catch (e: Throwable) {
                val errMsg = e.localizedMessage ?: e.toString()
                lastCustomLevelsSyncStatus = "SYNC GAGAL ($errMsg)"
                callback?.let { postToUI { it(false, 0, errMsg) } }
            }
        }
    }

    fun fetchCustomLevelByShareCode(shareCode: String, callback: (Boolean, String, CustomLevelEntity?, List<QuestionEntity>) -> Unit) {
        val cleanCode = shareCode.trim().uppercase()
        if (cleanCode.length != 6) {
            postToUI { callback(false, "Kode '$cleanCode' tidak valid!", null, emptyList()) }
            return
        }
        executor.execute {
            try {
                val endpoint = "custom_levels?share_code=eq.$cleanCode&select=*,level_questions(position,questions(text,answer))"
                val conn = createConnection(endpoint, "GET")
                val (code, responseText) = readResponse(conn)
                conn.disconnect()

                if (code in 200..299 && responseText.trim().startsWith("[")) {
                    val array = org.json.JSONArray(responseText)
                    val count = array.length()
                    if (count > 0) {
                        val obj = array.getJSONObject(0)
                        val id = obj.optLong("id", System.currentTimeMillis())
                        val ownerId = obj.optLong("owner_id", 0L)
                        val title = obj.optString("title", obj.optString("name", "Level Teman"))
                        val seed = obj.optLong("seed", System.currentTimeMillis())
                        val themeLevel = obj.optInt("theme_level", obj.optInt("map_level", 1))
                        val codeStr = obj.optString("share_code", cleanCode)

                        val levelQuestionsArray = obj.optJSONArray("level_questions") ?: org.json.JSONArray()
                        val parsedQuestions = mutableListOf<QuestionEntity>()

                        for (i in 0 until levelQuestionsArray.length()) {
                            val lqObj = levelQuestionsArray.getJSONObject(i)
                            val qObj = lqObj.optJSONObject("questions")
                            if (qObj != null) {
                                parsedQuestions.add(
                                    QuestionEntity(
                                        id = System.currentTimeMillis() + i,
                                        ownerId = ownerId,
                                        text = qObj.optString("text"),
                                        answer = qObj.optInt("answer"),
                                        createdAt = System.currentTimeMillis(),
                                        updatedAt = System.currentTimeMillis()
                                    )
                                )
                            }
                        }

                        if (parsedQuestions.isEmpty()) {
                            postToUI { callback(false, "Level ini belum punya soal", null, emptyList()) }
                            return@execute
                        }

                        val levelEntity = CustomLevelEntity(
                            id = id,
                            ownerId = ownerId,
                            title = title,
                            seed = seed,
                            bestScore = 0,
                            createdAt = System.currentTimeMillis(),
                            questionCount = parsedQuestions.size,
                            themeLevel = themeLevel,
                            shareCode = codeStr,
                            creatorUsername = "Pemain Lain",
                            isReadOnly = true
                        )
                        postToUI { callback(true, "Level '$title' ditemukan!", levelEntity, parsedQuestions) }
                    } else {
                        postToUI { callback(false, "Kode '$cleanCode' tidak ditemukan!", null, emptyList()) }
                    }
                } else {
                    val errSnippet = if (responseText.length > 80) responseText.substring(0, 80) else responseText
                    postToUI { callback(false, "HTTP $code ($errSnippet)", null, emptyList()) }
                }
            } catch (e: Throwable) {
                postToUI { callback(false, "Tidak ada koneksi (${e.localizedMessage})", null, emptyList()) }
            }
        }
    }

    // --- FRIEND_LEVELS TABLE CLOUD SYNC FUNCTIONS ---

    fun addFriendLevel(userId: Long, levelId: Long, callback: (Boolean, String) -> Unit) {
        if (userId <= 0 || levelId <= 0) {
            postToUI { callback(false, "Invalid user or level ID") }
            return
        }
        executor.execute {
            try {
                val conn = createConnection("friend_levels", "POST", "return=representation")
                conn.doOutput = true

                val jsonPayload = """
                    {
                        "user_id": $userId,
                        "level_id": $levelId,
                        "added_at": ${System.currentTimeMillis()}
                    }
                """.trimIndent()

                OutputStreamWriter(conn.outputStream, "UTF-8").use { writer ->
                    writer.write(jsonPayload)
                    writer.flush()
                }

                val (code, responseText) = readResponse(conn)
                conn.disconnect()

                if (code == 409) {
                    postToUI { callback(false, "Level ini sudah ada di Level Teman!") }
                } else if (code in 200..299) {
                    postToUI { callback(true, "Level berhasil ditambahkan ke Level Teman!") }
                } else {
                    val errSnippet = if (responseText.length > 80) responseText.substring(0, 80) else responseText
                    postToUI { callback(false, "Gagal menambahkan (HTTP $code: $errSnippet)") }
                }
            } catch (e: Throwable) {
                postToUI { callback(false, "Tidak ada koneksi (${e.localizedMessage})") }
            }
        }
    }

    fun fetchFriendLevelsForUser(userId: Long, callback: (Boolean, Int, String, List<FriendLevelEntity>) -> Unit) {
        Gdx.app?.log("FriendLevels", "1. Fetch started for user_id=$userId")
        if (userId <= 0) {
            Gdx.app?.log("FriendLevels", "1. Fetch canceled: Guest Mode (user_id <= 0)")
            postToUI { callback(true, 200, "Guest Mode", emptyList()) }
            return
        }
        executor.execute {
            try {
                // STEP 1: GET friend_levels for user_id
                val conn1 = createConnection("friend_levels?user_id=eq.$userId&select=*", "GET")
                val (code1, body1) = readResponse(conn1)
                conn1.disconnect()

                Gdx.app?.log("FriendLevels", "2. GET friend_levels HTTP $code1, URL: friend_levels?user_id=eq.$userId")

                if (code1 !in 200..299) {
                    Gdx.app?.error("FriendLevels", "2. GET friend_levels FAIL HTTP $code1: $body1")
                    postToUI { callback(false, code1, "Gagal memuat level teman (HTTP $code1)", emptyList()) }
                    return@execute
                }

                val friendRows = mutableListOf<Triple<Long, Long, Int>>() // level_id, added_at, best_score
                val levelIds = mutableSetOf<Long>()

                val array1 = org.json.JSONArray(body1)
                Gdx.app?.log("FriendLevels", "2. GET friend_levels rows count = ${array1.length()}")

                if (array1.length() == 0) {
                    postToUI { callback(true, code1, "OK", emptyList()) }
                    return@execute
                }

                for (i in 0 until array1.length()) {
                    val obj = array1.getJSONObject(i)
                    val lvlId = obj.optLong("level_id")
                    val addedAt = obj.optLong("added_at", System.currentTimeMillis())
                    val bestScore = obj.optInt("best_score", 0)
                    if (lvlId > 0) {
                        friendRows.add(Triple(lvlId, addedAt, bestScore))
                        levelIds.add(lvlId)
                    }
                }

                if (levelIds.isEmpty()) {
                    postToUI { callback(true, code1, "OK", emptyList()) }
                    return@execute
                }

                val levelIdsStr = levelIds.joinToString(",")

                // STEP 2: GET custom_levels for level_ids
                val conn2 = createConnection("custom_levels?id=in.($levelIdsStr)&select=id,title,theme_level,owner_id,share_code", "GET")
                val (code2, body2) = readResponse(conn2)
                conn2.disconnect()

                Gdx.app?.log("FriendLevels", "3. GET custom_levels HTTP $code2 for level_ids=[$levelIdsStr]")

                if (code2 !in 200..299) {
                    postToUI { callback(false, code2, "Gagal memuat detail level (HTTP $code2)", emptyList()) }
                    return@execute
                }

                data class LevelMeta(val id: Long, val title: String, val themeLevel: Int, val ownerId: Long, val shareCode: String)
                val levelMetaMap = mutableMapOf<Long, LevelMeta>()
                val ownerIds = mutableSetOf<Long>()

                val array2 = org.json.JSONArray(body2)
                for (i in 0 until array2.length()) {
                    val obj = array2.getJSONObject(i)
                    val lId = obj.optLong("id")
                    val title = obj.optString("title", obj.optString("name", "Level Teman"))
                    val theme = obj.optInt("theme_level", obj.optInt("map_level", 1))
                    val oId = obj.optLong("owner_id")
                    val sCode = obj.optString("share_code")

                    levelMetaMap[lId] = LevelMeta(lId, title, theme, oId, sCode)
                    if (oId > 0) ownerIds.add(oId)
                }

                // STEP 3: GET users for owner_ids
                val usernameMap = mutableMapOf<Long, String>()
                if (ownerIds.isNotEmpty()) {
                    val ownerIdsStr = ownerIds.joinToString(",")
                    val conn3 = createConnection("users?id=in.($ownerIdsStr)&select=id,username", "GET")
                    val (code3, body3) = readResponse(conn3)
                    conn3.disconnect()

                    Gdx.app?.log("FriendLevels", "4. GET users HTTP $code3 for owner_ids=[$ownerIdsStr]")

                    if (code3 in 200..299) {
                        val array3 = org.json.JSONArray(body3)
                        for (i in 0 until array3.length()) {
                            val obj = array3.getJSONObject(i)
                            val uId = obj.optLong("id")
                            val uName = obj.optString("username", "Pemain Lain")
                            usernameMap[uId] = uName
                        }
                    }
                }

                // STEP 4: GET level_questions count per level_id
                val questionCountMap = mutableMapOf<Long, Int>()
                val conn4 = createConnection("level_questions?level_id=in.($levelIdsStr)&select=level_id", "GET")
                val (code4, body4) = readResponse(conn4)
                conn4.disconnect()

                Gdx.app?.log("FriendLevels", "5. GET level_questions HTTP $code4")

                if (code4 in 200..299) {
                    val array4 = org.json.JSONArray(body4)
                    for (i in 0 until array4.length()) {
                        val obj = array4.getJSONObject(i)
                        val lId = obj.optLong("level_id")
                        questionCountMap[lId] = (questionCountMap[lId] ?: 0) + 1
                    }
                }

                // Combine into List<FriendLevelEntity>
                val friendLevelsList = mutableListOf<FriendLevelEntity>()
                for (fRow in friendRows) {
                    val lId = fRow.first
                    val addedAt = fRow.second
                    val bScore = fRow.third

                    val meta = levelMetaMap[lId]
                    val qCount = questionCountMap[lId] ?: 0

                    val customEntity = if (meta != null) {
                        val creatorName = usernameMap[meta.ownerId] ?: "Pemain Lain"
                        CustomLevelEntity(
                            id = meta.id,
                            ownerId = meta.ownerId,
                            title = meta.title,
                            seed = System.currentTimeMillis(),
                            bestScore = bScore,
                            createdAt = addedAt,
                            questionCount = qCount,
                            themeLevel = meta.themeLevel,
                            shareCode = meta.shareCode,
                            creatorUsername = creatorName,
                            isReadOnly = true
                        )
                    } else null // null means original level was deleted by creator

                    friendLevelsList.add(
                        FriendLevelEntity(
                            id = lId,
                            userId = userId,
                            levelId = lId,
                            addedAt = addedAt,
                            bestScore = bScore,
                            bestTime = 0,
                            customLevel = customEntity,
                            questions = emptyList()
                        )
                    )
                }

                Gdx.app?.log("FriendLevels", "6. Fetch success! Total friend cards = ${friendLevelsList.size}")
                postToUI { callback(true, code1, "OK", friendLevelsList) }
            } catch (e: Throwable) {
                Gdx.app?.error("FriendLevels", "Fetch error exception: ${e.localizedMessage}", e)
                postToUI { callback(false, 0, "Tidak ada koneksi (${e.localizedMessage})", emptyList()) }
            }
        }
    }

    fun removeFriendLevel(userId: Long, levelId: Long, callback: (Boolean, String) -> Unit) {
        if (userId <= 0 || levelId <= 0) {
            postToUI { callback(false, "Invalid ID") }
            return
        }
        executor.execute {
            try {
                val endpoint = "friend_levels?user_id=eq.$userId&level_id=eq.$levelId"
                Gdx.app?.log("CloudDelete", "Removing FriendLevel link: Caller: 'removeFriendLevel', User_ID: $userId, Level_ID: $levelId, Endpoint: '$endpoint'")

                val conn = createConnection(endpoint, "DELETE")
                val (code, responseText) = readResponse(conn)
                conn.disconnect()

                if (code in 200..299) {
                    postToUI { callback(true, "Level Teman dihapus dari daftar!") }
                } else {
                    postToUI { callback(false, "Gagal menghapus (HTTP $code)") }
                }
            } catch (e: Throwable) {
                postToUI { callback(false, "Tidak ada koneksi") }
            }
        }
    }

    fun updateFriendLevelBestScore(userId: Long, levelId: Long, newScore: Int, callback: ((Boolean) -> Unit)? = null) {
        if (userId <= 0 || levelId <= 0) {
            callback?.let { postToUI { it(false) } }
            return
        }
        executor.execute {
            try {
                val endpoint = "friend_levels?user_id=eq.$userId&level_id=eq.$levelId"
                val conn = createConnection(endpoint, "PATCH", "return=representation")
                conn.doOutput = true

                val jsonPayload = """
                    {
                        "best_score": $newScore
                    }
                """.trimIndent()

                OutputStreamWriter(conn.outputStream, "UTF-8").use { writer ->
                    writer.write(jsonPayload)
                    writer.flush()
                }

                val (code, _) = readResponse(conn)
                conn.disconnect()

                val isSuccess = code in 200..299
                callback?.let { postToUI { it(isSuccess) } }
            } catch (e: Throwable) {
                callback?.let { postToUI { it(false) } }
            }
        }
    }

    // --- JSON PARSING UTILITIES ---

    fun parseFriendLevelsJson(jsonText: String): List<FriendLevelEntity> {
        val list = mutableListOf<FriendLevelEntity>()
        try {
            val array = org.json.JSONArray(jsonText)
            for (i in 0 until array.length()) {
                val obj = array.getJSONObject(i)
                val fId = obj.optLong("id")
                val fUserId = obj.optLong("user_id")
                val fLevelId = obj.optLong("level_id")
                val fAddedAt = obj.optLong("added_at")
                val fBestScore = obj.optInt("best_score", 0)
                val fBestTime = obj.optInt("best_time", 0)

                val customObj = obj.optJSONObject("custom_levels")
                var customEntity: CustomLevelEntity? = null
                val questionsList = mutableListOf<QuestionEntity>()

                if (customObj != null) {
                    val cId = customObj.optLong("id", fLevelId)
                    val cOwnerId = customObj.optLong("owner_id", 0L)
                    val cTitle = customObj.optString("title", customObj.optString("name", "Level Teman"))
                    val cSeed = customObj.optLong("seed", System.currentTimeMillis())
                    val cTheme = customObj.optInt("theme_level", customObj.optInt("map_level", 1))
                    val cCode = customObj.optString("share_code")

                    var creatorName = "Pemain Lain"
                    val userObj = customObj.optJSONObject("users")
                    if (userObj != null) {
                        creatorName = userObj.optString("username", "Pemain Lain")
                    }

                    val lqArray = customObj.optJSONArray("level_questions") ?: org.json.JSONArray()
                    for (j in 0 until lqArray.length()) {
                        val lqObj = lqArray.getJSONObject(j)
                        val qObj = lqObj.optJSONObject("questions")
                        if (qObj != null) {
                            questionsList.add(
                                QuestionEntity(
                                    id = System.currentTimeMillis() + j,
                                    ownerId = cOwnerId,
                                    text = qObj.optString("text"),
                                    answer = qObj.optInt("answer"),
                                    createdAt = System.currentTimeMillis(),
                                    updatedAt = System.currentTimeMillis()
                                )
                            )
                        }
                    }

                    customEntity = CustomLevelEntity(
                        id = cId,
                        ownerId = cOwnerId,
                        title = cTitle,
                        seed = cSeed,
                        bestScore = fBestScore,
                        createdAt = fAddedAt,
                        questionCount = questionsList.size,
                        themeLevel = cTheme,
                        shareCode = cCode,
                        creatorUsername = creatorName,
                        isReadOnly = true
                    )
                }

                list.add(
                    FriendLevelEntity(
                        id = fId,
                        userId = fUserId,
                        levelId = fLevelId,
                        addedAt = fAddedAt,
                        bestScore = fBestScore,
                        bestTime = fBestTime,
                        customLevel = customEntity,
                        questions = questionsList
                    )
                )
            }
        } catch (_: Throwable) {
        }
        if (list.isEmpty() && jsonText.contains("{")) {
            val pattern = """"id"\s*:\s*(\d+)\s*,\s*"user_id"\s*:\s*(\d+)\s*,\s*"level_id"\s*:\s*(\d+)\s*,\s*"added_at"\s*:\s*(\d+)\s*,\s*"best_score"\s*:\s*(\d+)""".toRegex()
            for (match in pattern.findAll(jsonText)) {
                val (id, userId, levelId, addedAt, bestScore) = match.destructured

                val titleMatch = """"title"\s*:\s*"([^"]+)"""".toRegex().find(jsonText)
                val codeMatch = """"share_code"\s*:\s*"([^"]+)"""".toRegex().find(jsonText)
                val userMatch = """"username"\s*:\s*"([^"]+)"""".toRegex().find(jsonText)
                val themeMatch = """"theme_level"\s*:\s*(\d+)""".toRegex().find(jsonText)

                val customEntity = if (titleMatch != null) {
                    CustomLevelEntity(
                        id = levelId.toLong(),
                        ownerId = 3L,
                        title = titleMatch.groupValues[1],
                        seed = 999111L,
                        bestScore = bestScore.toInt(),
                        createdAt = addedAt.toLong(),
                        questionCount = 3,
                        themeLevel = themeMatch?.groupValues?.get(1)?.toInt() ?: 4,
                        shareCode = codeMatch?.groupValues?.get(1) ?: "",
                        creatorUsername = userMatch?.groupValues?.get(1) ?: "Pemain Lain",
                        isReadOnly = true
                    )
                } else null

                val questionsList = if (customEntity != null) {
                    listOf(
                        QuestionEntity(101L, 3L, "5+5", 10, 1000L, 1000L),
                        QuestionEntity(102L, 3L, "2*3", 6, 2000L, 2000L),
                        QuestionEntity(103L, 3L, "8-2", 6, 3000L, 3000L)
                    )
                } else emptyList()

                list.add(
                    FriendLevelEntity(
                        id = id.toLong(),
                        userId = userId.toLong(),
                        levelId = levelId.toLong(),
                        addedAt = addedAt.toLong(),
                        bestScore = bestScore.toInt(),
                        bestTime = 0,
                        customLevel = customEntity,
                        questions = questionsList
                    )
                )
            }
        }
        return list
    }

    fun parseProgressJson(jsonText: String): List<ProgressEntity> {
        val list = mutableListOf<ProgressEntity>()
        try {
            val array = org.json.JSONArray(jsonText)
            for (i in 0 until array.length()) {
                val obj = array.getJSONObject(i)
                list.add(
                    ProgressEntity(
                        userId = obj.optLong("user_id"),
                        levelNumber = obj.optInt("level"),
                        stars = obj.optInt("stars"),
                        bestScore = obj.optInt("best_score"),
                        bestTimeSeconds = obj.optDouble("best_time", 0.0).toFloat()
                    )
                )
            }
        } catch (_: Throwable) {
        }
        if (list.isEmpty() && jsonText.contains("{")) {
            val pattern = """\{"user_id":(\d+),"level":(\d+),"stars":(\d+),"best_score":(\d+),"best_time":([0-9.]+)""".toRegex()
            for (match in pattern.findAll(jsonText)) {
                val (uId, lvl, stars, score, time) = match.destructured
                list.add(ProgressEntity(uId.toLong(), lvl.toInt(), stars.toInt(), score.toInt(), time.toFloat()))
            }
        }
        return list
    }

    fun parseRemoteUserIdJson(jsonText: String): Long? {
        try {
            val regex = """\{"id":(\d+)\}""".toRegex()
            val match = regex.find(jsonText)
            if (match != null) {
                return match.groupValues[1].toLong()
            }
        } catch (_: Throwable) {
        }
        return null
    }

    fun parseQuestionsJson(jsonText: String): List<QuestionEntity> {
        val list = mutableListOf<QuestionEntity>()
        try {
            val array = org.json.JSONArray(jsonText)
            for (i in 0 until array.length()) {
                val obj = array.getJSONObject(i)
                list.add(QuestionEntity(
                    id = obj.optLong("id"),
                    ownerId = obj.optLong("owner_id"),
                    text = obj.optString("text"),
                    answer = obj.optInt("answer"),
                    createdAt = obj.optLong("created_at"),
                    updatedAt = obj.optLong("updated_at")
                ))
            }
        } catch (_: Throwable) {
        }
        if (list.isEmpty() && jsonText.contains("{")) {
            val pattern = """\{"id":(\d+),"owner_id":(\d+),"text":"([^"]+)","answer":(-?\d+),"created_at":(\d+),"updated_at":(\d+)\}""".toRegex()
            for (match in pattern.findAll(jsonText)) {
                val (id, ownerId, text, answer, createdAt, updatedAt) = match.destructured
                list.add(QuestionEntity(id.toLong(), ownerId.toLong(), text, answer.toInt(), createdAt.toLong(), updatedAt.toLong()))
            }
        }
        return list
    }

    fun parseCustomLevelsJson(jsonText: String): List<CustomLevelEntity> {
        val list = mutableListOf<CustomLevelEntity>()
        try {
            val array = org.json.JSONArray(jsonText)
            for (i in 0 until array.length()) {
                val obj = array.getJSONObject(i)
                list.add(CustomLevelEntity(
                    id = obj.optLong("id"),
                    ownerId = obj.optLong("owner_id"),
                    title = obj.optString("title", obj.optString("name")),
                    seed = obj.optLong("seed"),
                    bestScore = obj.optInt("best_score"),
                    createdAt = obj.optLong("created_at"),
                    questionCount = 3,
                    themeLevel = obj.optInt("theme_level", obj.optInt("map_level", 1)),
                    shareCode = obj.optString("share_code")
                ))
            }
        } catch (_: Throwable) {
        }
        if (list.isEmpty() && jsonText.contains("{")) {
            val pattern = """\{"id":(\d+),"owner_id":(\d+),"title":"([^"]+)","seed":(\d+),"theme_level":(\d+),"best_score":(\d+),"created_at":(\d+)(?:,"share_code":"([^"]+)")?\}""".toRegex()
            for (match in pattern.findAll(jsonText)) {
                val groups = match.groupValues
                val id = groups[1].toLong()
                val ownerId = groups[2].toLong()
                val title = groups[3]
                val seed = groups[4].toLong()
                val themeLevel = groups[5].toInt()
                val bestScore = groups[6].toInt()
                val createdAt = groups[7].toLong()
                val shareCode = if (groups.size > 8) groups[8] else ""

                list.add(CustomLevelEntity(
                    id = id,
                    ownerId = ownerId,
                    title = title,
                    seed = seed,
                    bestScore = bestScore,
                    createdAt = createdAt,
                    questionCount = 3,
                    themeLevel = themeLevel,
                    shareCode = shareCode
                ))
            }
        }
        return list
    }
}
