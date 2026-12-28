package app.peatus.data

import kotlin.math.cos
import kotlin.math.roundToInt
import kotlin.math.sqrt

data class Stop(val siri: String, val lat: Double, val lon: Double, val name: String)

data class NearStop(val siri: String, val name: String, val meters: Int)

data class Departure(val type: String, val route: String, val dest: String, val left: Int)

/** Stops sharing a name, usually the two sides of a street; nearest platform first. */
data class StopGroup(val name: String, val stops: List<NearStop>) {
    val meters get() = stops.first().meters

    /** The platforms in an order that stays put while walking, so their numbers do not swap. */
    val sides get() = stops.distinctBy { it.siri }.sortedBy { it.siri }
}

fun groupByName(stops: List<NearStop>): List<StopGroup> =
    stops.sortedBy { it.meters }.groupBy { it.name }.map { (name, same) -> StopGroup(name, same) }

/** One route and direction with its next few times, in seconds from now. */
data class Line(val type: String, val route: String, val dest: String, val times: List<Int>)

/**
 * stops.txt: ID;SiriID;Lat;Lng;Stops;Name;... An empty name means "same as the row above",
 * coordinates are degrees * 100000, rows whose ID starts with "a" are areas, not stops.
 */
fun parseStops(text: String): List<Stop> {
    var name = ""
    return text.lineSequence().drop(1).mapNotNull { row ->
        val f = row.split(";")
        if (f.size < 4) return@mapNotNull null
        f.getOrNull(5)?.takeIf { it.isNotEmpty() }?.let { name = it }
        if (f[0].startsWith("a") || f[1].toLongOrNull() == null) return@mapNotNull null
        val lat = f[2].toIntOrNull() ?: return@mapNotNull null
        val lon = f[3].toIntOrNull() ?: return@mapNotNull null
        Stop(f[1], lat / 1e5, lon / 1e5, name)
    }.toList()
}

fun distance(lat1: Double, lon1: Double, lat2: Double, lon2: Double): Double {
    val k = Math.PI / 180
    val x = (lon2 - lon1) * k * cos((lat1 + lat2) * k / 2)
    val y = (lat2 - lat1) * k
    return sqrt(x * x + y * y) * 6_371_000
}

fun nearest(stops: List<Stop>, lat: Double, lon: Double, count: Int): List<NearStop> =
    stops.map { NearStop(it.siri, it.name, distance(lat, lon, it.lat, it.lon).roundToInt()) }
        .sortedBy { it.meters }
        .take(count)

/** Rows: type,route,expectedSeconds,scheduledSeconds,destination,secondsLeft,flag */
fun parseDepartures(text: String): List<Departure> =
    text.lineSequence().mapNotNull { row ->
        val f = row.trim().split(",")
        if (f.size < 6 || f[2].toIntOrNull() == null) return@mapNotNull null
        Departure(f[0], f[1], f[4], f[5].toIntOrNull() ?: return@mapNotNull null)
    }.sortedBy { it.left }.toList()

/** Departures still ahead, [passed] seconds after they were fetched. */
fun upcoming(rows: List<Departure>, passed: Int): List<Line> =
    rows.map { it.copy(left = it.left - passed) }
        .filter { it.left > -20 }
        .groupBy { Triple(it.type, it.route, it.dest) }
        .map { (key, group) -> Line(key.first, key.second, key.third, group.take(2).map { it.left }) }
        .sortedWith(byRouteNumber)

/** 7 before 12, and 1A right after 1. */
private val byRouteNumber = compareBy<Line>(
    { line -> line.route.takeWhile { it.isDigit() }.toIntOrNull() ?: Int.MAX_VALUE },
    { it.route },
    { it.times.first() },
)

/** The one destination that names a side of the street: the most common, then the lowest route's. */
fun headline(lines: List<Line>): String? =
    lines.groupingBy { it.dest }.eachCount().maxByOrNull { it.value }?.key
