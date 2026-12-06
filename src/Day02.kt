private fun solve(program: String): Int {
    val waypoints = "roygbv"
    var res = 0
    var cur = 0
    for (c in program) {
        val next = waypoints.indexOf(c)
        var delta = (next - cur + waypoints.length) % waypoints.length
        if (delta == 0) delta = waypoints.length
        res += delta
        cur = next
    }
    return res
}

private fun solve2(program: String): Int {
    val w = "roygbv"
    val p = program.groupBy { it }.mapValues { it.value.size }
        .entries.sortedByDescending { (k,_) ->
            w.indexOf(k).let { if (it == 0) w.length else it }
        }
    var cur = 0
    var res = 0
    for ((c, count) in p) {
        var delta = (w.indexOf(c) - cur + w.length) % w.length
        if (delta == 0) delta = w.length
        res += delta + (count -1) * w.length
        cur = w.indexOf(c)
    }
    return res
}

fun main() {
    for (input in readInput("Day02")) {
        val res = solve2(input)
        println(res)
    }
}
