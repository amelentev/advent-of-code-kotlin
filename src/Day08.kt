fun main() {
    val input = readInput("Day08")
    val seed = input[0].removePrefix("Seed: ")
    val start = input[1].removePrefix("Password start: ").toInt() - 1
    val len = input[2].removePrefix("Password length: ").toInt()
    val sb = StringBuilder(seed)
    var step = 0
    while (start + len > sb.length) {
        for (i in (step + step) downTo step) {
            sb.append(sb[i])
        }
        step ++
    }
    println(sb.substring(start, start + len))

    fun find(p: Long): Char {
        if (p < seed.length) return seed[p.toInt()]
        var i = 0L
        var newLen = seed.length.toLong()
        while (true) {
            newLen += i+1
            if (p < newLen) {
                return find(i + (newLen-1-p))
            }
            i++
        }
    }
    val off = 100000000000000L
    for (i in off+start until off+start+len) {
        print(find(i))
    }
}
