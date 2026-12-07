fun main() {
    val edges = readInput("Day06").associate { line ->
        val (from, toList) = line.split("-")
        from to toList.split(",")
    }.flatMap { (from, toList) ->
        toList.flatMap {
            listOf(from to it, it to from)
        }
    }.toSet()
    val conn = edges.groupBy { it.first }.mapValues { e -> e.value.map { it.second } }
    val edgeCount = edges.groupBy { it.first }.mapValues { it.value.size }.toMutableMap()
    val corners = edgeCount.filter { it.value == 2 }
    require(corners.size == 4)
    run {
        val queue = ArrayDeque(corners.keys)
        val visited = HashSet(corners.keys)
        while (queue.isNotEmpty()) {
            val q = queue.removeFirst()
            for (v in conn[q]!!) {
                if (visited.add(v)) {
                    queue.add(v)
                }
            }
            if (queue.isEmpty()) println(q)
        }
    }
    run {
        val coords = HashMap<String, Pair<Int, Int>>()
        fun printMap(): String {
            val map = coords.entries.associate { it.value to it.key }
            val n = map.keys.maxOf { it.second+1 }
            val sb = StringBuilder()
            for (i in 0 until n) {
                for (j in 0 until n) {
                    sb.append(map[Pair(i, j)] ?: "?").append('\t')
                }
                sb.append('\n')
            }
            return sb.toString()
        }
        var q0 = corners.keys.first()
        coords[q0] = Pair(0, 0)
        run {
            val (q01, q10) = conn[q0]!!.reversed()
            coords[q01] = Pair(0, 1)
            coords[q10] = Pair(1, 0)
        }
        val visited = HashSet(listOf(q0))
        fun visit(v: String) {
            visited.add(v)
            for (c in conn[v]!!.filter { it !in visited })
                edgeCount[c] = edgeCount[c]!! - 1
        }
        while (true) {
            visit(q0)
            var q1 = conn[q0]!!.single { it !in visited && coords[it] == coords[q0]!!.let { it.copy(second = it.second + 1) } }
            val qnext = conn[q0]!!.find { it !in visited && coords[it] != coords[q0]!!.let { it.copy(second = it.second + 1) } }
            if (qnext == null) break
            while (true) {
                val cons = conn[q1]!!.filter { it !in visited }
                if (cons.size == 1) {
                    // corner
                    coords[cons.single()] = coords[q1]!!.let { it.copy(first = it.first + 1) }
                    visit(q1)
                    break;
                }
                val q11 = cons.find { coords.containsKey(it) } ?: cons.singleOrNull() { edgeCount[it]!! <= 3 }
                if (q11 == null) {
                    error("Unexpected edge count: ${edgeCount[q1]}")
                }
                coords[q11] = coords[q1]!!.let { it.copy(second = it.second + 1) }
                if (edgeCount[q1] == 2) {
                    val q21 = cons.single { it != q11 }
                    coords[q21] = coords[q1]!!.let { it.copy(first = it.first + 1) }
                    visit(q1)
                } else error("Unexpected edge count: ${edgeCount[q1]}")
                q1 = q11
            }
            coords[qnext] = coords[q0]!!.let { it.copy(first = it.first + 1) }
            q0 = qnext
        }
        println(printMap())
        /*val knowns = mapOf(
            "1" to Pair(11,20),
            "2" to Pair(10,22),
            "3" to Pair(12,20),
        )
        val target = "7"*/
        val knowns = mapOf(
            "1" to Pair(47,30),
            "2" to Pair(29,59),
            "3" to Pair(56,35),
        )
        val target = "2026"
        data class Point(val x: Double, val y: Double) {
            operator fun minus(a: Point) = Point(x - a.x, y - a.y)
            operator fun plus(a: Point) = Point(x + a.x, y + a.y)
            operator fun div(a: Point) = Point(x / a.x, y / a.y)
            operator fun times(a: Point) = Point(x * a.x, y * a.y)
        }
        fun Pair<Int, Int>.toP() = Point(first.toDouble(), second.toDouble())
        val known12 = knowns["2"]!!.toP() - knowns["1"]!!.toP()
        val our12 = coords["2"]!!.toP() - coords["1"]!!.toP()
        val d = known12 / our12
        val res = knowns["1"]!!.toP() + (coords[target]!!.toP() - coords["1"]!!.toP())*d
        println(res)
    }
}
