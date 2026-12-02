import kotlin.system.exitProcess

private fun askCell(): Cell? {
    val parts = readlnOrNull()?.trim()?.split(Regex("\\s+")) ?: return null
    if (parts.size != 2) return null
    val row = parts[0].toIntOrNull() ?: return null
    val col = parts[1].toIntOrNull() ?: return null
    return Cell(row, col)
}

private fun resultText(result: ShotResult): String = when (result) {
    ShotResult.Miss -> "Промах"
    ShotResult.Hit -> "Ранен"
    is ShotResult.Sunk -> "Убит (${result.cells.size} палуб)"
    ShotResult.AlreadyShot -> "Сюда уже стреляли"
    ShotResult.OutOfBounds -> "Клетка вне поля"
}

private fun reportFromHuman(actual: ShotResult): ShotResult {
    while (true) {
        print("Сообщите результат компьютеру: м — мимо, р — ранен, у — убит: ")
        val answer = readlnOrNull()?.trim()?.lowercase() ?: return actual
        val expected = when (actual) {
            ShotResult.Miss -> "м"
            ShotResult.Hit -> "р"
            is ShotResult.Sunk -> "у"
            else -> return actual
        }
        if (answer == expected) return actual
        println("Ответ не совпадает с вашим полем. Проверьте клетки и повторите.")
    }
}

// домашнее задание 1
private fun chooseShooter(diagnostics: Boolean): Shooter {
    println("Выберите ИИ: 1 — RandomAI (случайный), 2 — SmartAI (умный) [Enter = SmartAI]:")
    return when (readlnOrNull()?.trim()) {
        "1" -> RandomAI(diagnostics)
        else -> SmartAI(diagnostics)
    }
}

fun main(args: Array<String>) {
    if (args.contains("--test")) {
        val ok = runTests()
        if (!ok) exitProcess(1)
        return
    }

    val diagnostics = args.contains("--diag")

    val human = Player("Вы")
    val computer = Player("Компьютер")

    printRules()
    val ai = chooseShooter(diagnostics)
    ai.reset()
    if (diagnostics) {
        println("Диагностический режим ИИ включён (--diag): печатаются только числа.")
    }

    placePlayerShips(human)
    placeEnemyShips(computer)

    var humanTurn = true
    while (human.hasShips() && computer.hasShips()) {
        printBothFields(human, computer)
        if (humanTurn) {
            print("Ваш выстрел (строка столбец): ")
            val cell = askCell()
            if (cell == null) {
                println("Введите два целых числа.")
                continue
            }
            val result = computer.shoot(cell)
            println(resultText(result))
            if (result == ShotResult.Miss) humanTurn = false
        } else {
            val cell = ai.chooseShot() ?: error("Нет доступных клеток для выстрела")
            println("Компьютер стреляет в ${cell.row} ${cell.col}")
            val actual = human.shoot(cell)
            val reported = reportFromHuman(actual)
            ai.onShotResult(cell, reported)
            println("Компьютер: ${resultText(reported)}")
            ai.diagnostics()?.let { println(it) }
            if (reported == ShotResult.Miss) humanTurn = true
        }
    }

    printBothFields(human, computer)
    println(if (human.hasShips()) "Вы победили!" else "Победил компьютер!")
    println(human.status())
    println(computer.status())
}
