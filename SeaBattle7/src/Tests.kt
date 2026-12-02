import java.io.ByteArrayOutputStream
import java.io.PrintStream

private var passed = 0
private var failed = 0

private fun check(name: String, condition: Boolean) {
    if (condition) {
        passed++
        println("PASS: $name")
    } else {
        failed++
        println("FAIL: $name")
    }
}

private fun placeTemplate(player: Player) {
    val template = listOf(
        Triple(Cell(0, 0), 4, true),
        Triple(Cell(0, 6), 3, true),
        Triple(Cell(3, 0), 3, true),
        Triple(Cell(3, 5), 2, true),
        Triple(Cell(3, 8), 2, true),
        Triple(Cell(6, 0), 2, true),
        Triple(Cell(6, 4), 1, true),
        Triple(Cell(6, 7), 1, true),
        Triple(Cell(9, 0), 1, true),
        Triple(Cell(9, 5), 1, true)
    )
    for ((start, size, horizontal) in template) {
        val result = player.placeShip(start, size, horizontal)
        check("шаблон: $size-палубный в ${start.row},${start.col}", result is ShipPlacementResult.Success)
    }
}

private fun testSunk() {
    val player = Player("Тест")
    val ship = listOf(Cell(4, 3), Cell(4, 4), Cell(4, 5))
    check("3-палубный корабль поставлен", player.placeShip(Cell(4, 3), 3, true) is ShipPlacementResult.Success)

    check("первое попадание — Hit", player.shoot(Cell(4, 3)) == ShotResult.Hit)
    check("второе попадание — Hit", player.shoot(Cell(4, 4)) == ShotResult.Hit)

    val sunk = player.shoot(Cell(4, 5))
    check("третье попадание — Sunk", sunk is ShotResult.Sunk)
    check("Sunk содержит все палубы", (sunk as? ShotResult.Sunk)?.cells?.toSet() == ship.toSet())
    check("все палубы стали SUNK", ship.all { player.stateAt(it) == CellState.SUNK })
    check("кораблей не осталось", !player.hasShips())
    check("повторный выстрел — AlreadyShot", player.shoot(Cell(4, 3)) == ShotResult.AlreadyShot)
    check("выстрел вне поля — OutOfBounds", player.shoot(Cell(-1, 0)) == ShotResult.OutOfBounds)

    val missPlayer = Player("Мимо")
    check("выстрел в пустую клетку — Miss", missPlayer.shoot(Cell(0, 0)) == ShotResult.Miss)

    val oneDeck = Player("Однопалубный")
    check("однопалубный поставлен", oneDeck.placeShip(Cell(2, 2), 1, true) is ShipPlacementResult.Success)
    val one = oneDeck.shoot(Cell(2, 2))
    check("однопалубный убит одним выстрелом", (one as? ShotResult.Sunk)?.cells == listOf(Cell(2, 2)))
}

private fun testForbidden() {
    val ai = SmartAI()
    ai.onShotResult(Cell(4, 3), ShotResult.Hit)

    check("после ранения диагональ запрещена", ai.isForbidden(Cell(3, 2)))
    check("после ранения ортогональная клетка не запрещена", !ai.isForbidden(Cell(3, 3)))
    check("после ранения ранение учтено", ai.woundedCount() == 1)

    val ship = listOf(Cell(4, 3), Cell(4, 4), Cell(4, 5))
    ai.onShotResult(Cell(4, 5), ShotResult.Sunk(ship))

    val around = buildSet {
        for (r in 3..5) {
            for (c in 2..6) {
                val cell = Cell(r, c)
                if (cell !in ship) add(cell)
            }
        }
    }
    check("вокруг корабля ровно 12 запрещённых клеток", around.size == 12)
    check("после потопления запрещены все соседние клетки", around.all { ai.isForbidden(it) })
    check("после потопления ранений нет", ai.woundedCount() == 0)
    check("запрещённые клетки не попадают в кандидаты", around.none { it in ai.availableCells() })

    val edge = SmartAI()
    edge.onShotResult(Cell(0, 0), ShotResult.Sunk(listOf(Cell(0, 0))))
    check("клетки за границей не добавляются в запрет", !edge.isForbidden(Cell(-1, 0)))
}

private fun testPlacementResult() {
    val player = Player("Расстановка")

    val success = player.placeShip(Cell(0, 0), 3, true)
    check("Success для корректной расстановки", success is ShipPlacementResult.Success)
    check("Success содержит клетки корабля", (success as? ShipPlacementResult.Success)?.cells?.size == 3)
    check("InvalidSize для размера 5", player.placeShip(Cell(5, 5), 5, true) == ShipPlacementResult.InvalidSize)
    check("OutOfBounds для выхода за поле", player.placeShip(Cell(0, 8), 3, true) == ShipPlacementResult.OutOfBounds)
    check("TouchingShip для пересечения", player.placeShip(Cell(0, 1), 2, true) == ShipPlacementResult.TouchingShip)
    check("TouchingShip для касания", player.placeShip(Cell(1, 0), 2, true) == ShipPlacementResult.TouchingShip)
    check("неудачная расстановка не меняет поле", player.stateAt(Cell(1, 0)) == CellState.EMPTY)
    check("canPlaceShip согласован с результатом", !player.canPlaceShip(Cell(0, 8), 3, true))
}

private fun testShooters() {
    val random: Shooter = RandomAI()
    val chosen = mutableSetOf<Cell>()
    var duplicates = 0

    repeat(50) {
        val cell = random.chooseShot()
        if (cell == null || !chosen.add(cell)) {
            duplicates++
        } else {
            random.onShotResult(cell, ShotResult.Miss)
        }
    }
    check("RandomAI не повторяет выстрелы", duplicates == 0)

    val target = Player("Цель")
    placeTemplate(target)

    val smart: Shooter = SmartAI()
    var moves = 0
    while (target.hasShips() && moves < 500) {
        val cell = smart.chooseShot() ?: break
        val result = target.shoot(cell)
        smart.onShotResult(cell, result)
        moves++
    }
    check("SmartAI добивает весь флот", !target.hasShips() && moves < 500)
    check("SmartAI укладывается в 100 клеток", moves <= 100)

    val diagnostics = SmartAI(diagnosticsEnabled = true).diagnostics()
    check(
        "диагностика содержит числа доступных и запрещённых клеток",
        diagnostics != null && diagnostics.contains("доступно") && diagnostics.contains("запрещено")
    )
    check(
        "диагностика не раскрывает координаты",
        diagnostics != null && !diagnostics.contains("Cell") && !diagnostics.contains("(")
    )
}

private fun testSideBySide() {
    val first = Player("Первый")
    val second = Player("Второй")

    val original = System.out
    val buffer = ByteArrayOutputStream()
    System.setOut(PrintStream(buffer, true, "UTF-8"))
    try {
        printBothFields(first, second)
    } finally {
        System.setOut(original)
    }

    val text = buffer.toString("UTF-8")
    val header = text.lineSequence().firstOrNull { it.contains("ВАШЕ ПОЛЕ") }
    check("заголовки полей на одной строке", header != null && header.contains("ПОЛЕ КОМПЬЮТЕРА"))
    check("напечатаны оба поля", text.lineSequence().count { it.isNotBlank() } >= 12)
}

fun runTests(): Boolean {
    passed = 0
    failed = 0

    testSunk()
    testForbidden()
    testPlacementResult()
    testShooters()
    testSideBySide()

    println("Итог: $passed passed, $failed failed")
    return failed == 0
}
