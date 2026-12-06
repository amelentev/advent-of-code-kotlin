fun main() {
    val input = readInput("Day01").map { it.toLong() }.groupBy { it }.mapValues { it.value.size }
    val res = input.entries.sortedBy { -it.value }.map { it.key }
    val (a,b,c) = res.take(3)
    println(a*b*c)
    val (x,y,z) = res.reversed().take(3)
    println(x*y*z)
}
