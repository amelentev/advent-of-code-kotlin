fun main() {
    val input = readInput("Day03")
    val n =  input.size
    val m = input[0].length
    run {
        var res = 0
        for (i in 0 until n) {
            for (j in 0 until m) {
                if (input[i][j] != '#') continue
                for (i1 in i+1 until n) {
                    val d = i1-i
                    if (j + d >= m) continue
                    if (input[i+d][j] != '#' || input[i][j+d] != '#' || input[i+d][j+d] != '#') continue
                    res ++
                }
            }
        }
        println(res)
    }
    run {
        var res = 0
        fun get(i: Int, j: Int) = when {
            i in 0 until n && j in 0 until m -> input[i][j] == '#'
            else -> false
        }
        for (i in 0 until n) {
            for (j in 0 until m) {
                if (input[i][j] != '#') continue
                for (i1 in i until n) {
                    for (j1 in j+1 until m) {
                        if (input[i1][j1] != '#') continue
                        val di = i1-i
                        val dj = j1-j
                        if (get(i+dj, j-di) && get(i1+dj, j1-di)) {
                            res++
                        }
                    }
                }
            }
        }
        println(res)
    }
}
