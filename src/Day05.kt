fun main() {
    val buttons = readInput("Day05")[0].split(" ").map { it.trim('[', ']') }
    fun press(x: Long, button: String): Long {
        return when {
            button.toLongOrNull() != null -> x * 10 + button.toLong()
            button.startsWith("*") -> x * button.removePrefix("*").toLong()
            button.startsWith("/") -> x / button.removePrefix("/").toLong()
            button.contains("->") -> {
                val (a,b) = button.split("->")
                x.toString().replace(a, b).toLong()
            }
            button == "oct" -> {
                Integer.toOctalString(x.toInt()).toLong()
            }
            button == "bksp" -> {
                x / 10
            }
            else -> error("Invalid button: $button")
        }
    }
    run {
        val all = HashSet<Long>()
        var cur = HashSet<Long>()
        cur.add(0)
        all.add(0)
        repeat(3) {
            val new = HashSet<Long>()
            for (s in cur) {
                for (button in buttons) {
                    new.add(press(s, button))
                }
            }
            cur = new
            all.addAll(new)
        }
        println(all.sum())
    }
    run {
        val all = HashSet<Long>()
        var cur = HashSet<Long>()
        cur.add(0)
        all.add(0)
        while (true) {
            val new = HashSet<Long>()
            for (s in cur) {
                for (button in buttons) {
                    val n = press(s, button)
                    if (n < 10000) new.add(n)
                }
            }
            if (all.containsAll(new)) break
            cur = new
            all.addAll(new)
        }
        println(all.sum())
    }
}
