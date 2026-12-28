package app.peatus.data

import android.content.Context
import android.location.Geocoder
import org.json.JSONException
import org.json.JSONObject
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.net.URLEncoder
import java.util.Locale

private const val SEARCH_URL = "https://inaadress.maaamet.ee/inaadress/gazetteer?results=1&address="

data class Place(val lat: Double, val lon: Double, val label: String)

/** Addresses: finds a typed one and names the spot where the phone is. */
class Places(context: Context) {
    private val geocoder = Geocoder(context, Locale("et", "EE"))

    /** The Land Board's address search; throws on a network failure, null when nothing matches. */
    suspend fun find(query: String): Place? = withContext(Dispatchers.IO) {
        val text = httpGet(SEARCH_URL + URLEncoder.encode(query, "UTF-8")) ?: throw java.io.IOException()
        try {
            val hit = JSONObject(text).optJSONArray("addresses")?.optJSONObject(0) ?: return@withContext null
            val lat = hit.optString("viitepunkt_b").toDoubleOrNull() ?: return@withContext null
            val lon = hit.optString("viitepunkt_l").toDoubleOrNull() ?: return@withContext null
            Place(lat, lon, hit.optString("aadresstekst").ifEmpty { hit.optString("pikkaadress") })
        } catch (e: JSONException) {
            null
        }
    }

    /** Street and house number, or null when the system cannot tell. */
    @Suppress("DEPRECATION")
    suspend fun describe(lat: Double, lon: Double): String? = withContext(Dispatchers.IO) {
        val address = try {
            geocoder.getFromLocation(lat, lon, 1)?.firstOrNull()
        } catch (e: java.io.IOException) {
            null
        }
        address?.thoroughfare?.let { street -> listOfNotNull(street, address.subThoroughfare).joinToString(" ") }
    }
}
