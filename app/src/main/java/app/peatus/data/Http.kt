package app.peatus.data

import java.net.HttpURLConnection
import java.net.URL

/** Blocking GET; null when the request failed. */
fun httpGet(url: String): String? = try {
    val connection = URL(url).openConnection() as HttpURLConnection
    connection.connectTimeout = 10_000
    connection.readTimeout = 10_000
    try {
        if (connection.responseCode == 200) connection.inputStream.bufferedReader().readText() else null
    } finally {
        connection.disconnect()
    }
} catch (e: java.io.IOException) {
    null
}
