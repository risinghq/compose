package com.risinghq.brisa

import java.io.IOException
import java.net.URL
import javax.net.ssl.HttpsURLConnection
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONException
import org.json.JSONObject

suspend fun syncProgress(token: String, completed: Int): Int? = withContext(Dispatchers.IO) {
    val connection = URL("https://brisa.rising.sh/radio-mar/progress").openConnection() as HttpsURLConnection
    try {
        connection.requestMethod = "POST"
        connection.instanceFollowRedirects = false
        connection.connectTimeout = 8000
        connection.readTimeout = 8000
        connection.doOutput = true
        connection.setRequestProperty("Authorization", "Bearer $token")
        connection.setRequestProperty("Content-Type", "application/json")

        connection.outputStream.bufferedWriter().use {
            it.write(JSONObject().put("completed", completed).toString())
        }
        if (connection.responseCode != 200) return@withContext null

        val response = connection.inputStream.bufferedReader().use { it.readText() }
        JSONObject(response).getInt("completed")
    } catch (_: IOException) {
        null
    } catch (_: JSONException) {
        null
    } finally {
        connection.disconnect()
    }
}
