package app.peatus.data

import org.junit.Assert.assertEquals
import org.junit.Test

class TransitTest {
    @Test
    fun stopsInheritNamesAndSkipAreas() {
        val text = "header\n" +
            "a100;;5943000;2475000;x;Area\n" +
            "100-1;1001;5943000;2475000;x;Viru\n" +
            "100-2;1002;5943100;2475100;x;\n"
        val stops = parseStops(text)
        assertEquals(listOf("1001", "1002"), stops.map { it.siri })
        assertEquals("Viru", stops[1].name)
        assertEquals("1001", nearest(stops, 59.43, 24.75, 1).first().siri)
    }

    @Test
    fun departuresAreGroupedAndAged() {
        val rows = parseDepartures(
            "Transport,RouteNum,ExpectedTimeInSeconds,ScheduleTimeInSeconds,1,version\n" +
                "stop,1002\n" +
                "bus,33,20664,20664,Kopli,667,Z\n" +
                "bus,33,22860,22860,Kopli,2863,Z\n" +
                "bus,18,23251,23251,Urda,30,Z\n",
        )
        val lines = upcoming(rows, 60)
        assertEquals(listOf("33"), lines.map { it.route })
        assertEquals(listOf(607, 2803), lines.single().times)
    }
}

class GroupTest {
    @Test
    fun sameNameMakesOneGroupNearestFirst() {
        val groups = groupByName(
            listOf(NearStop("2", "Viru", 140), NearStop("3", "Kaubamaja", 90), NearStop("1", "Viru", 120)),
        )
        assertEquals(listOf("Kaubamaja", "Viru"), groups.map { it.name })
        assertEquals(listOf("1", "2"), groups[1].stops.map { it.siri })
        val walked = groupByName(listOf(NearStop("2", "Viru", 20), NearStop("1", "Viru", 90))).single()
        assertEquals(listOf("1", "2"), walked.sides.map { it.siri })
    }
}

class LineOrderTest {
    @Test
    fun linesGoByRouteNumberAndNameTheirSide() {
        val lines = upcoming(
            listOf(
                Departure("bus", "46", "Kadaka", 60),
                Departure("bus", "7", "Viru", 300),
                Departure("bus", "12", "Kadaka", 120),
            ),
            0,
        )
        assertEquals(listOf("7", "12", "46"), lines.map { it.route })
        assertEquals("Kadaka", headline(lines))
    }
}
