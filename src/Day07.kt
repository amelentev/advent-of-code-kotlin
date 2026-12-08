import io.ksmt.KContext
import io.ksmt.solver.z3.KZ3Solver

private data class Point(val x: Double, val y: Double) {
    operator fun plus(other: Point) = Point(x + other.x, y + other.y)
    operator fun minus(other: Point) = Point(x - other.x, y - other.y)
    operator fun div(n: Double) = Point(x / n, y / n)
    operator fun times(n: Double) = Point(x * n, y * n)
    override fun toString(): String {
        return "$x,$y"
    }
}

private sealed interface Location {
    data class At(val p: Point): Location
    data class From(val p: Point, val from: String): Location
    data class Between(val loc1: String, val loc2: String): Location

    companion object {
        fun parse(where: String): Location {
            when {
                where.startsWith("at ") -> {
                    val (x, y) = where.removePrefix("at ").split(",")
                    return Location.At(Point(x.toDouble(), y.toDouble()))
                }
                where.startsWith("between ") -> {
                    val (loc1, loc2) = where.removePrefix("between ").split(" and ")
                    return Location.Between(loc1, loc2)
                }
                else -> {
                    val (coords, from) = where.split(" from ")
                    val (x, y) = coords.split(",")
                    return Location.From(Point(x.toDouble(), y.toDouble()), from)
                }
            }
        }

    }
}

fun main() {
    val input = readInput("Day07").map {
        val (key, where) = it.split(" is ")
        key to Location.parse(where)
    }.groupBy { it.first }.mapValues { it.value.map { it.second } }
    val locations = HashMap<String, Point>()
    val stack = HashSet<String>()
    fun getLocation(loc: String): Point? {
        if (loc in stack) return null
        if (stack.size > 160) return null
        stack.add(loc)
        locations[loc]?.let {
            return it
        }
        fun rev(): Point? {
            for ((key, wheres) in input) {
                if (key in stack) continue
                for (w in wheres) {
                    val res = when (w) {
                        is Location.From if w.from == loc -> {
                            getLocation(key)?.let {
                                it - w.p
                            }
                        }
                        is Location.Between if w.loc1 == loc -> {
                            val x = getLocation(key)
                            val loc2 = getLocation(w.loc2)
                            if (x != null && loc2 != null) {
                                loc2 + (x - loc2)*2.0
                            } else null
                        }
                        is Location.Between if w.loc2 == loc -> {
                            val x = getLocation(key)
                            val loc1 = getLocation(w.loc1)
                            if (x != null && loc1 != null) {
                                loc1 + (x - loc1)*2.0
                            } else null
                        }
                        else -> null
                    }
                    if (res != null) return res
                }
            }
            return null
        }
        val res = run {
            for (w in input[loc] ?: emptyList()) {
                val res = when (w) {
                    is Location.At -> {
                        w.p
                    }
                    is Location.Between -> {
                        val p1 = getLocation(w.loc1)
                        val p2 = getLocation(w.loc2)
                        if (p1 != null && p2 != null) {
                            (p1 + p2) / 2.0
                        } else null
                    }
                    is Location.From -> {
                        getLocation(w.from)?.let {
                            it + w.p
                        }
                    }
                }
                if (res != null) return@run res
            }
            null
        } ?: rev()
        if (res != null) {
            locations[loc] = res
        }
        stack.remove(loc)
        return res
    }
    println(getLocation("SHOVEL"))
    //println(getLocation("X")) // slow

    val ctx = KContext()
    with(ctx) {
        val locs = (input.keys + input.values.flatMap { wheres ->
            wheres.flatMap {
                when (it) {
                    is Location.Between -> listOf(it.loc1, it.loc2)
                    is Location.From -> listOf(it.from)
                    else -> emptyList()
                }
            }
        }).toSet()
        val lx = locs.associateWith { mkConst("${it}_x", realSort) }
        val ly = locs.associateWith { mkConst("${it}_y", realSort) }
        fun Double.toRealExpr() = mkRealNum(toInt())
        KZ3Solver(this).use { solver ->
            for ((loc, wheres) in input) {
                for (w in wheres) {
                    when (w) {
                        is Location.At -> {
                            solver.assert(lx[loc]!! eq w.p.x.toRealExpr())
                            solver.assert(ly[loc]!! eq w.p.y.toRealExpr())
                        }
                        is Location.Between -> {
                            solver.assert(lx[loc]!! eq (lx[w.loc1]!! + lx[w.loc2]!!)/mkRealNum(2))
                            solver.assert(ly[loc]!! eq (ly[w.loc1]!! + ly[w.loc2]!!)/mkRealNum(2))
                        }
                        is Location.From -> {
                            solver.assert(lx[loc]!! eq (lx[w.from]!! + w.p.x.toRealExpr()))
                            solver.assert(ly[loc]!! eq (ly[w.from]!! + w.p.y.toRealExpr()))
                        }
                    }
                }
            }
            val satisfiability = solver.check()
            println(satisfiability)
            val model = solver.model()
            val target = "X"
            val rx = model.eval(lx[target]!!)
            val ry = model.eval(ly[target]!!)
            println("$rx,$ry")
        }
    }
}
