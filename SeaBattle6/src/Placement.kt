fun readCoordinate(): Pair<Int, Int>? {
    println("Введите начальную координату (row col):")
    val input = readln().trim().split(" ")
    if (input.size != 2) {
        println("Ошибка: нужно два числа через пробел.")
        return null
    }
    val row = input[0].toIntOrNull()
    val col = input[1].toIntOrNull()
    if (row == null || col == null) {
        println("Ошибка: координаты должны быть числами.")
        return null
    }
    return Pair(row, col)
}

// Читает размер корабля
fun readShipSize(): Int? {
    println("Введите тип корабля (1, 2, 3 или 4):")
    val size = readln().trim().toIntOrNull()
    if (size == null || size !in 1..4) {
        println("Ошибка: тип корабля должен быть 1, 2, 3 или 4.")
        return null
    }
    return size
}

// Читает направление
fun readDirection(): Boolean? {
    println("Введите направление (h — вправо, v — вниз):")
    val dir = readln().trim().lowercase()
    if (dir != "h" && dir != "v") {
        println("Ошибка: направление должно быть h или v.")
        return null
    }
    return dir == "h"
}

fun placePlayerShips(player: Player) {
    val plan = listOf(4, 3, 3, 2, 2, 2, 1, 1, 1, 1)
    var index = 0

    while (index < plan.size) {
        val expectedSize = plan[index]
        println()
        println("Ставим корабль #${index + 1} из ${plan.size} (${expectedSize} палуб).")
        printField(player, false)

        val coord = readCoordinate() ?: continue
        val startRow = coord.first
        val startCol = coord.second

        val size = readShipSize() ?: continue
        if (size != expectedSize) {
            println("Сейчас нужно ставить корабль из $expectedSize палуб, а не $size.")
            continue
        }

        val horizontal = readDirection() ?: continue

        val ok = player.placeShip(startRow, startCol, size, horizontal)
        if (ok) {
            println("Корабль поставлен!")
            index++
        } else {
            println("Нельзя поставить корабль здесь. Попробуйте снова.")
        }
    }
    println()
    println("Все корабли расставлены!")
    printField(player, false)
}

fun placeEnemyShips(enemy: Player) {
    val plan = listOf(4, 3, 3, 2, 2, 2, 1, 1, 1, 1).shuffled()
    val maxResets = 100

    var resets = 0
    var index = 0
    while (index < plan.size) {
        val size = plan[index]
        var placed = false

        val cells = mutableListOf<Pair<Int, Int>>()
        for (r in 0..9) {
            for (c in 0..9) {
                cells.add(Pair(r, c))
            }
        }
        cells.shuffle()

        for (cell in cells) {
            val r = cell.first
            val c = cell.second
            if (!placed && enemy.placeShip(r, c, size, true)) {
                placed = true
            }
            if (!placed && enemy.placeShip(r, c, size, false)) {
                placed = true
            }
        }

        if (placed) {
            index++
        } else {
            resets++
            if (resets > maxResets) {
                println("Не удалось расставить корабли компьютера за $maxResets попыток.")
                return
            }
            enemy.reset()
            index = 0
        }
    }
    println("Компьютер расставил корабли.")
}
