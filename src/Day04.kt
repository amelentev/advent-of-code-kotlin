fun main() {
    fun solve1(s: String) : Int {
        for (r in 1..s.length) {
            val chars = Array(r) {  mutableSetOf<Char>() }
            for (i in s.indices) {
                chars[i%r].add(s[i])
            }
            if (chars.all { it.size == 1 || it.size == 2 && it.contains('?') }) return r
        }
        error("No solution found")
    }
    val input = readInput("Day04")
    //println(input.sumOf { solve1(it) })
    println(solve1(input.joinToString("")))
}
