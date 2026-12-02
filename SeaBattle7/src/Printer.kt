// Всё, что связано с печатью поля и цветами.

private const val RESET = "\u001B[0m"

// Задание 3
private const val MISS_STYLE = "\u001B[46;30m"
private const val HIT_STYLE = "\u001B[101;97m"
private const val SUNK_STYLE = "\u001B[45;97m"

private const val FIELD_WIDTH = 3 + FIELD_SIZE * 3

private fun painted(state: CellState): String {
    val style = when (state) {
        CellState.MISS -> MISS_STYLE
        CellState.HIT -> HIT_STYLE
        CellState.SUNK -> SUNK_STYLE
        else -> ""
    }
    return if (style.isEmpty()) " ${state.symbol} " else "$style ${state.symbol} $RESET"
}

private fun fieldLines(player: Player, hideShips: Boolean): List<String> = buildList {
    add("   " + (0 until FIELD_SIZE).joinToString("") { " $it " })
    for (r in 0 until FIELD_SIZE) {
        val line = StringBuilder("$r  ")
        for (c in 0 until FIELD_SIZE) {
            val state = player.stateAt(Cell(r, c))
            line.append(painted(if (hideShips && state == CellState.SHIP) CellState.EMPTY else state))
        }
        add(line.toString())
    }
}

fun printField(player: Player, hideShips: Boolean) {
    fieldLines(player, hideShips).forEach(::println)
}

// Задание 2 из домашней работы: два поля рядом, а не друг под другом.
fun printBothFields(player: Player, enemy: Player) {
    val left = fieldLines(player, false)
    val right = fieldLines(enemy, true)

    println("=== ВАШЕ ПОЛЕ ===".padEnd(FIELD_WIDTH) + "   " + "=== ПОЛЕ КОМПЬЮТЕРА ===")
    for (i in left.indices) {
        println(left[i] + "   " + right[i])
    }
}

fun printRules() {
    println("МОРСКОЙ БОЙ — поле ${FIELD_SIZE}×$FIELD_SIZE")
    println("Корабли: ${FLEET.joinToString()}. Не касаются даже углами.")
    println("Расстановка: 4 2 h или 4 2 v; для однопалубного: 4 2.")
    println("Выстрел: строка столбец, например 3 5.")
    println("Цвета: бирюзовый — промах, красный — ранен, пурпурный — убит.")
    println("Терминал должен поддерживать ANSI-цвета.")
}
