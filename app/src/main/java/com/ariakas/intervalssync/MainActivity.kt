package com.ariakas.intervalssync

import android.os.Bundle
import android.util.Base64
import android.widget.Button
import android.widget.EditText
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import org.json.JSONArray
import org.json.JSONObject
import java.io.ByteArrayOutputStream
import java.io.IOException
import java.net.HttpURLConnection
import java.net.URL
import java.net.URLEncoder
import java.time.LocalDate

class MainActivity : AppCompatActivity() {
    private lateinit var fields: List<EditText>
    private lateinit var status: TextView
    private val prefs by lazy { getSharedPreferences("keys", MODE_PRIVATE) }
    private val syncPrefs by lazy { getSharedPreferences("sync_state", MODE_PRIVATE) }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)
        fields = listOf(
            findViewById(R.id.intervals), findViewById(R.id.runalyze),
            findViewById(R.id.clientId), findViewById(R.id.clientSecret),
            findViewById(R.id.refreshToken)
        )
        status = findViewById(R.id.status)
        val names = listOf("intervals", "runalyze", "clientId", "clientSecret", "refreshToken")
        fields.forEachIndexed { i, e -> e.setText(prefs.getString(names[i], "")) }
        findViewById<Button>(R.id.save).setOnClickListener {
            names.forEachIndexed { i, n -> prefs.edit().putString(n, fields[i].text.toString().trim()).apply() }
            say("✅ Claves guardadas")
        }
        findViewById<Button>(R.id.test).setOnClickListener { work { testAll() } }
        findViewById<Button>(R.id.sync).apply {
            text = "Sincronizar actividades y salud"
            setOnClickListener { work { syncAll() } }
        }
    }

    private fun say(text: String) = runOnUiThread { status.text = text }
    private fun work(block: () -> Unit) {
        say("Trabajando…")
        Thread { try { block() } catch (e: Exception) { say("❌ ${e.message}") } }.start()
    }
    private fun cfg() = fields.map { it.text.toString().trim() }
    private fun isDone(key: String) = syncPrefs.getBoolean(key, false)
    private fun markDone(key: String) = syncPrefs.edit().putBoolean(key, true).commit()
    private fun basic(key: String) = "Basic " + Base64.encodeToString("API_KEY:$key".toByteArray(), Base64.NO_WRAP)

    private fun raw(url: String, method: String = "GET", headers: Map<String, String> = emptyMap(), body: ByteArray? = null, contentType: String? = null): Triple<Int, ByteArray, String> {
        val c = URL(url).openConnection() as HttpURLConnection
        c.requestMethod = method
        c.connectTimeout = 20000
        c.readTimeout = 60000
        headers.forEach { (k, v) -> c.setRequestProperty(k, v) }
        if (contentType != null) c.setRequestProperty("Content-Type", contentType)
        if (body != null) { c.doOutput = true; c.outputStream.use { it.write(body) } }
        val responseCode = c.responseCode
        val bytes = (if (responseCode in 200..299) c.inputStream else c.errorStream)?.use { it.readBytes() } ?: ByteArray(0)
        return Triple(responseCode, bytes, c.responseMessage ?: "")
    }

    private fun request(url: String, method: String = "GET", headers: Map<String, String> = emptyMap(), body: ByteArray? = null, contentType: String? = null): ByteArray {
        val (responseCode, bytes, message) = raw(url, method, headers, body, contentType)
        if (responseCode !in 200..299) throw IOException("HTTP $responseCode $message: ${String(bytes).take(500)}")
        return bytes
    }

    private fun stravaAccess(id: String, secret: String, refresh: String): String {
        val body = "client_id=${URLEncoder.encode(id, "UTF-8")}&client_secret=${URLEncoder.encode(secret, "UTF-8")}&refresh_token=${URLEncoder.encode(refresh, "UTF-8")}&grant_type=refresh_token".toByteArray()
        return JSONObject(String(request("https://www.strava.com/oauth/token", "POST", body = body, contentType = "application/x-www-form-urlencoded"))).getString("access_token")
    }

    private fun testAll() {
        val (ik, rk, ci, cs, rt) = cfg()
        val result = mutableListOf<String>()
        try { request("https://intervals.icu/api/v1/athlete/0", headers = mapOf("Authorization" to basic(ik))); result.add("✅ Intervals conectado") } catch (e: Exception) { result.add("❌ Intervals: ${e.message}") }
        try { stravaAccess(ci, cs, rt); result.add("✅ Strava conectado") } catch (e: Exception) { result.add("❌ Strava: ${e.message}") }
        val (responseCode, _, _) = raw("https://runalyze.com/api/v1/activities/uploads/1", headers = mapOf("token" to rk, "Accept" to "application/json"))
        if (responseCode == 401) result.add("❌ Runalyze: HTTP 401") else result.add("✅ Runalyze: token aceptado")
        say(result.joinToString("\n"))
    }

    private fun multipart(file: ByteArray, name: String, fields: Map<String, String>): Pair<String, ByteArray> {
        val boundary = "----IntervalsSync${System.currentTimeMillis()}"
        val out = ByteArrayOutputStream()
        fun writeText(text: String) { out.write(text.toByteArray()) }
        for ((key, value) in fields) {
            writeText("--$boundary\r\n")
            writeText("Content-Disposition: form-data; name=\"$key\"\r\n\r\n")
            writeText("$value\r\n")
        }
        writeText("--$boundary\r\n")
        writeText("Content-Disposition: form-data; name=\"file\"; filename=\"$name\"\r\n")
        writeText("Content-Type: application/octet-stream\r\n\r\n")
        out.write(file)
        writeText("\r\n--$boundary--\r\n")
        return Pair("multipart/form-data; boundary=$boundary", out.toByteArray())
    }

    private fun postHealth(rk: String, endpoint: String, payload: JSONObject) {
        request("https://runalyze.com/api/v1/$endpoint", "POST", mapOf("token" to rk, "Accept" to "application/json"), payload.toString().toByteArray(), "application/json")
    }
    private fun has(o: JSONObject, name: String) = o.has(name) && !o.isNull(name) && o.optString(name).isNotBlank()
    private fun number(o: JSONObject, name: String) = o.optDouble(name, Double.NaN)

    private fun syncAll() {
        val (ik, rk, ci, cs, rt) = cfg()
        require(listOf(ik, rk, ci, cs, rt).all { it.isNotBlank() }) { "Falta alguna clave" }
        val days = findViewById<EditText>(R.id.days).text.toString().toIntOrNull()?.coerceIn(1, 90) ?: 7
        val max = findViewById<EditText>(R.id.max).text.toString().toIntOrNull()?.coerceIn(1, 20) ?: 5
        val end = LocalDate.now(); val start = end.minusDays(days.toLong())
        val token = try { stravaAccess(ci, cs, rt) } catch (e: Exception) { throw IOException("Strava: ${e.message}") }
        val activities = syncActivities(ik, rk, token, start, end, max)
        val health = syncHealth(ik, rk, start, end)
        say("Finalizado\n$activities\n$health")
    }

    private fun syncActivities(ik: String, rk: String, stravaToken: String, start: LocalDate, end: LocalDate, max: Int): String {
        val responseText = String(request("https://intervals.icu/api/v1/athlete/0/activities?oldest=$start&newest=$end", headers = mapOf("Authorization" to basic(ik))))
        val arr = if (responseText.trim().startsWith("[")) JSONArray(responseText) else JSONObject(responseText).optJSONArray("items") ?: JSONArray()
        var stravaOk = 0; var runalyzeOk = 0; var skipped = 0; var errors = 0
        for (i in 0 until minOf(arr.length(), max)) {
            val a = arr.getJSONObject(i); val id = a.get("id").toString(); val title = a.optString("name", "Actividad")
            val stravaKey = "activity|strava|$id"; val runalyzeKey = "activity|runalyze|$id"
            if (isDone(stravaKey) && isDone(runalyzeKey)) { skipped++; continue }
            say("Actividad ${i + 1}/${minOf(arr.length(), max)}: $title")
            try {
                val file = request("https://intervals.icu/api/v1/activity/${URLEncoder.encode(id, "UTF-8")}/file", headers = mapOf("Authorization" to basic(ik)))
                val ext = a.optString("file_type", "fit").removePrefix(".").lowercase().let { if (it in listOf("fit", "gpx", "tcx")) it else "fit" }
                if (!isDone(stravaKey)) try { val (ct, b) = multipart(file, "intervals_$id.$ext", mapOf("data_type" to ext, "name" to title)); request("https://www.strava.com/api/v3/uploads", "POST", mapOf("Authorization" to "Bearer $stravaToken"), b, ct); markDone(stravaKey); stravaOk++ } catch (_: Exception) { errors++ }
                if (!isDone(runalyzeKey)) try { val (ct, b) = multipart(file, "intervals_$id.$ext", mapOf("title" to title)); request("https://runalyze.com/api/v1/activities/uploads", "POST", mapOf("token" to rk, "Accept" to "application/json"), b, ct); markDone(runalyzeKey); runalyzeOk++ } catch (_: Exception) { errors++ }
            } catch (_: Exception) { errors++ }
        }
        return "Actividades — Strava: $stravaOk, Runalyze: $runalyzeOk, omitidas: $skipped, errores: $errors"
    }

    private fun syncHealth(ik: String, rk: String, start: LocalDate, end: LocalDate): String {
        val responseText = String(request("https://intervals.icu/api/v1/athlete/0/wellness?oldest=$start&newest=$end", headers = mapOf("Authorization" to basic(ik))))
        val arr = if (responseText.trim().startsWith("[")) JSONArray(responseText) else JSONObject(responseText).optJSONArray("items") ?: JSONArray()
        var ok = 0; var skipped = 0; var errors = 0
        val details = mutableListOf<String>()
        for (i in 0 until arr.length()) {
            val w = arr.optJSONObject(i) ?: continue
            val date = w.optString("id"); if (date.isBlank()) continue
            val dt = "${date}T08:00:00Z"
            val jobs = mutableListOf<Pair<String, JSONObject>>()
            if (has(w, "hrv")) jobs.add("metrics/hrv" to JSONObject().put("date_time", dt).put("rmssd", number(w, "hrv")).put("measurement_type", "unknown").put("source", "api"))
            if (has(w, "restingHR")) jobs.add("metrics/heartRateRest" to JSONObject().put("date_time", dt).put("heart_rate", number(w, "restingHR").toInt()).put("source", "api"))
            val sleep = JSONObject().put("date_time", dt).put("is_nap", false).put("source", "api")
            fun minutes(source: String, target: String) { if (has(w, source)) sleep.put(target, (number(w, source) / 60.0).toInt()) }
            minutes("sleepSecs", "duration"); minutes("sleepRemSecs", "rem_duration"); minutes("remSleepSecs", "rem_duration")
            minutes("sleepLightSecs", "light_sleep_duration"); minutes("lightSleepSecs", "light_sleep_duration")
            minutes("sleepDeepSecs", "deep_sleep_duration"); minutes("deepSleepSecs", "deep_sleep_duration")
            minutes("sleepAwakeSecs", "awake_duration"); minutes("awakeSleepSecs", "awake_duration")
            if (has(w, "sleepScore")) sleep.put("quality_100", number(w, "sleepScore").toInt().coerceIn(0, 100))
            if (has(w, "avgSleepingHR")) sleep.put("hr_average", number(w, "avgSleepingHR").toInt())
            if (has(w, "spO2")) sleep.put("spo2_average", number(w, "spO2")) else if (has(w, "spo2")) sleep.put("spo2_average", number(w, "spo2"))
            if (sleep.length() > 3) jobs.add("metrics/sleep" to sleep)
            if (has(w, "systolic") && has(w, "diastolic")) jobs.add("metrics/bloodPressure" to JSONObject().put("date_time", dt).put("systolic", number(w, "systolic").toInt()).put("diastolic", number(w, "diastolic").toInt()).put("source", "api"))
            if (has(w, "bloodGlucose")) jobs.add("metrics/bloodGlucose" to JSONObject().put("date_time", dt).put("blood_glucose", number(w, "bloodGlucose")).put("source", "api"))
            for (name in listOf("bodyTemperature", "bodyTemp", "temperature")) if (has(w, name)) { val t = number(w, name); if (t in 30.0..45.0) jobs.add("metrics/bodyTemperature" to JSONObject().put("date_time", dt).put("temperature", t).put("location", "unknown")); break }
            val mental = JSONObject().put("date", date)
            if (has(w, "fatigue")) mental.put("fatigue", number(w, "fatigue").toInt().coerceIn(0, 10))
            if (has(w, "stress")) mental.put("stress", number(w, "stress").toInt().coerceIn(0, 10))
            if (has(w, "mood")) mental.put("mood", number(w, "mood").toInt().coerceIn(0, 10))
            if (mental.length() > 1) jobs.add("metrics/mental" to mental)
            for ((endpoint, payload) in jobs) {
                val key = "health|$date|$endpoint"
                if (isDone(key)) { skipped++; continue }
                try {
                    postHealth(rk, endpoint, payload)
                    markDone(key)
                    ok++
                } catch (e: Exception) {
                    errors++
                    val message = e.message ?: e.javaClass.simpleName
                    details.add("❌ $date | $endpoint\n$message\nPayload: ${payload.toString().take(350)}")
                    say("Diagnóstico salud ($errors error/es)\n${details.takeLast(3).joinToString("\n\n")}")
                }
            }
        }
        val summary = "Salud — enviadas: $ok, omitidas: $skipped, errores: $errors"
        return if (details.isEmpty()) summary else "$summary\n\nDETALLE DE ERRORES:\n${details.joinToString("\n\n")}"
    }
}
