package app.peatus.board

import android.content.SharedPreferences
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import app.peatus.data.Departure
import app.peatus.data.Line
import app.peatus.data.NearStop
import app.peatus.data.Place
import app.peatus.data.Places
import app.peatus.data.Stop
import app.peatus.data.StopGroup
import app.peatus.data.TransitApi
import app.peatus.data.distance
import app.peatus.data.groupByName
import app.peatus.data.nearest
import app.peatus.data.upcoming
import kotlin.math.max
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.launch

private const val CANDIDATES = 16
private const val MOVED_METERS = 30
private const val SHOWN = 5
private const val WALK_METERS = 700
private const val TOO_FAR_METERS = 3000

/** Departures of one stop; [at] is when the rows were fetched. */
data class Live(val rows: List<Departure> = emptyList(), val at: Long = 0, val failed: Boolean = false)

/** What the screen shows: the stops around the phone and their departures. */
class Board(
    private val api: TransitApi,
    private val places: Places,
    private val prefs: SharedPreferences,
) {
    private var stops: List<Stop> = emptyList()
    private var gps: Pair<Double, Double>? = null
    private var described: Pair<Double, Double>? = null

    /** An address typed by the user; while set, the phone's own position is ignored. */
    var chosen by mutableStateOf<Place?>(null)
        private set
    /** Street address of the phone, when known. */
    var here by mutableStateOf<String?>(null)
        private set

    var near by mutableStateOf(emptyList<NearStop>())
        private set
    val live = mutableStateMapOf<String, Live>()
    private val turned = mutableStateMapOf<String, String>()
    var located by mutableStateOf(false)
        private set
    var offline by mutableStateOf(false)
        private set
    var outside by mutableStateOf(false)
        private set
    var now by mutableStateOf(System.currentTimeMillis())
    var pinned by mutableStateOf(load("pinned"))
        private set
    var hidden by mutableStateOf(load("hidden"))
        private set

    fun moveTo(lat: Double, lon: Double) {
        gps = lat to lon
        located = true
        if (chosen == null) locate()
    }

    /** Looks around [place] instead of the phone; null returns to the phone. */
    fun lookAt(place: Place?) {
        chosen = place
        locate()
    }

    private fun locate() {
        val (lat, lon) = chosen?.let { it.lat to it.lon } ?: gps ?: run {
            near = emptyList()
            outside = false
            return
        }
        if (stops.isEmpty()) return
        val found = nearest(stops, lat, lon, CANDIDATES)
        outside = found.first().meters > TOO_FAR_METERS
        val reach = max(WALK_METERS, found.first().meters)
        near = if (outside) emptyList() else found.filter { it.meters <= reach }
    }

    private suspend fun describe() {
        val (lat, lon) = gps ?: return
        val last = described
        if (last != null && distance(last.first, last.second, lat, lon) < MOVED_METERS) return
        val address = places.describe(lat, lon) ?: return
        here = address
        described = lat to lon
    }

    suspend fun refresh() {
        if (stops.isEmpty()) {
            stops = api.stops()
            offline = stops.isEmpty()
            locate()
        }
        coroutineScope {
            launch { describe() }
            near.map { stop ->
                async {
                    val rows = api.departures(stop.siri)
                    val old = live[stop.siri] ?: Live()
                    live[stop.siri] = if (rows == null) old.copy(failed = true)
                    else Live(rows, System.currentTimeMillis())
                }
            }.awaitAll()
        }
        now = System.currentTimeMillis()
    }

    fun lines(siri: String): List<Line> {
        val data = live[siri] ?: return emptyList()
        return upcoming(data.rows, ((now - data.at) / 1000).toInt())
    }

    private fun groups(): List<StopGroup> = groupByName(near)

    /** Pinned stops first, then those with something coming, each group by distance. */
    fun shown(): List<StopGroup> = groups().filter { it.name !in hidden }
        .sortedWith(
            compareBy(
                { it.name !in pinned },
                { group -> group.stops.all { lines(it.siri).isEmpty() } },
                { it.meters },
            ),
        )
        .take(SHOWN)

    fun hiddenNearby(): List<StopGroup> = groups().filter { it.name in hidden }

    /** Which side of the street is shown: the remembered one, else the nearest with departures. */
    fun sideOf(group: StopGroup): Int {
        val sides = group.sides
        val kept = turned[group.name] ?: prefs.getString("side " + group.name, null)
        val index = sides.indexOfFirst { it.siri == kept }
        if (index >= 0) return index
        val busy = group.stops.firstOrNull { lines(it.siri).isNotEmpty() } ?: group.stops.first()
        return sides.indexOfFirst { it.siri == busy.siri }
    }

    /** Remembers the side of the street the card was turned to. */
    fun select(name: String, siri: String) {
        turned[name] = siri
        prefs.edit().putString("side $name", siri).apply()
    }

    fun togglePin(name: String) {
        pinned = toggle(pinned, name)
        prefs.edit().putStringSet("pinned", pinned).apply()
    }

    fun toggleHidden(name: String) {
        hidden = toggle(hidden, name)
        prefs.edit().putStringSet("hidden", hidden).apply()
    }

    private fun load(key: String): Set<String> = prefs.getStringSet(key, emptySet())!!.toSet()

    private fun toggle(set: Set<String>, item: String) = if (item in set) set - item else set + item
}
