package app.peatus.data

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File

private const val STOPS_URL = "https://transport.tallinn.ee/data/stops.txt"
private const val LIVE_URL = "https://transport.tallinn.ee/siri-stop-departures.php?stopid="
private const val DAY_MS = 24 * 60 * 60 * 1000L

class TransitApi(cacheDir: File) {
    private val stopsFile = File(cacheDir, "stops.txt")

    /** The stop list changes rarely: keep a copy for a day, and use an old one when offline. */
    suspend fun stops(): List<Stop> = withContext(Dispatchers.IO) {
        val fresh = stopsFile.exists() && System.currentTimeMillis() - stopsFile.lastModified() < DAY_MS
        if (!fresh) {
            val text = httpGet(STOPS_URL)
            if (text != null && parseStops(text).isNotEmpty()) stopsFile.writeText(text)
        }
        if (stopsFile.exists()) parseStops(stopsFile.readText()) else emptyList()
    }

    /** Null when the request failed. */
    suspend fun departures(siri: String): List<Departure>? = withContext(Dispatchers.IO) {
        httpGet(LIVE_URL + siri)?.let(::parseDepartures)
    }
}
