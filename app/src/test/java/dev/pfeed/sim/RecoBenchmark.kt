package dev.pfeed.sim

import org.junit.Test

/**
 * Not a pass/fail test: prints how For You does for three kinds of people, so a tuning change can be
 * judged by numbers. Run with -Dreco.bench=true; skipped otherwise.
 */
class RecoBenchmark {
    private val users = listOf(
        "one taste" to { User(mapOf(3 to 1.0), 7) },
        "three tastes" to { User(mapOf(3 to 1.0, 11 to 0.85, 19 to 0.7), 7) },
        "broad (six)" to { User(mapOf(1 to 0.8, 4 to 0.8, 9 to 0.7, 13 to 0.7, 17 to 0.6, 21 to 0.6), 7) },
    )

    @Test
    fun bench() {
        if (System.getProperty("reco.bench") != "true") return
        val seeds = 1..(System.getProperty("reco.seeds")?.toIntOrNull() ?: 16)
        for ((name, user) in users) {
            val runs = seeds.map { simulate({ EngineRec(it) }, user(), it) }
            fun avg(f: (Run) -> Double) = runs.map(f).average()
            println(
                "BENCH %-13s early(r1-5) %.3f  mid(r6-12) %.3f  late(r20-30) %.3f  enjoy %.3f  coverage %.3f  themeRep %.2f  creatorRep %.3f".format(
                    name, avg { it.hits.take(5).average() }, avg { it.hits.subList(5, 12).average() }, avg { it.hits.drop(19).average() },
                    avg { it.enjoy.average() }, avg { it.coverage }, avg { it.themeRepeat }, avg { it.creatorRepeat },
                ),
            )
            val themes = runs.first().shares.keys
            val found = runs.map { r -> themes.count { (r.shares[it] ?: 0.0) >= 0.05 }.toDouble() / themes.size }.average()
            println("BENCH   tastes found (≥5%% of late hits): %.2f".format(found))
            println("BENCH   shares " + themes.joinToString { t -> "theme $t %.2f".format(runs.map { it.shares[t] ?: 0.0 }.average()) })
        }
        val shift = seeds.map { simulate({ EngineRec(it) }, User(mapOf(3 to 1.0), 7), it + 100, rounds = 22, shiftAt = 12, shiftTo = User(mapOf(15 to 1.0), 7)) }
        println("BENCH shift         after(r13-16) %.3f  after(r17-22) %.3f".format(shift.map { it.hits.subList(12, 16).average() }.average(), shift.map { it.hits.drop(16).average() }.average()))
    }
}
