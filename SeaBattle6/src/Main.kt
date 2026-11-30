fun isGameOver(player: Player, enemy: Player): Boolean {
    return !player.hasShips() || !enemy.hasShips()
}

//выбор уровня сложности
fun chooseDifficulty(): Difficulty {
    while (true) {
        println("Выберите сложность ИИ:")
        println("  1 — EASY (случайные выстрелы, без добивания)")
        println("  2 — MEDIUM (поиск + добивание, без памяти направлений)")
        println("  3 — HARD (поиск + добивание + память направлений)")
        when (readln().trim()) {
            "1" -> return Difficulty.EASY
            "2" -> return Difficulty.MEDIUM
            "3" -> return Difficulty.HARD
            else -> println("Ошибка: введите 1, 2 или 3.")
        }
    }
}

fun main() {
    val player = Player("Вы")
    val enemy = Player("Компьютер")

    val difficulty = chooseDifficulty()
    val ai = EnemyAI(player, difficulty)

    printRules()

    var playAgain = true
    while (playAgain) {
        player.reset()
        enemy.reset()

        println("=== РАССТАНОВКА ВАШИХ КОРАБЛЕЙ ===")
        placePlayerShips(player)

        println()
        println("=== КОМПЬЮТЕР РАССТАВЛЯЕТ КОРАБЛИ ===")
        placeEnemyShips(enemy)

        println()
        println("=== ИГРА НАЧАЛАСЬ ===")

        var playerTurn = true
        var moves = 0

        while (!isGameOver(player, enemy)) {
            printBothFields(player, enemy)
            println()

            if (playerTurn) {
                println("Ваш ход. Введите координаты выстрела (row col):")
                val input = readln().trim().split(" ")
                if (input.size != 2) {
                    println("Ошибка: нужно два числа через пробел.")
                    continue
                }
                val r = input[0].toIntOrNull()
                val c = input[1].toIntOrNull()
                if (r == null || c == null) {
                    println("Ошибка: координаты должны быть числами.")
                    continue
                }

                // Невозможный выстрел
                if (!enemy.isInside(r, c)) {
                    println("Выстрел за границу поля! Попробуйте снова.")
                    continue
                }
                val cell = enemy.field()[r][c]
                if (cell == CellState.HIT || cell == CellState.MISS) {
                    println("Сюда уже стреляли! Попробуйте снова.")
                    continue
                }

                moves++
                val hit = enemy.shoot(r, c)
                if (hit) {
                    println("Попадание!")
                } else {
                    println("Промах.")
                    playerTurn = false
                }
            } else {
                println("Ход компьютера...")
                val (r, c) = ai.chooseShot()
                val hit = player.shoot(r, c)
                ai.onShotResult(r, c, hit)

                moves++
                if (hit) {
                    println("Компьютер попал в ($r, $c)!")
                } else {
                    println("Компьютер промахнулся в ($r, $c).")
                    playerTurn = true
                }
            }
            println()
        }

        if (enemy.hasShips()) {
            println("Победил компьютер!")
        } else {
            println("Вы победили!")
        }
        println("Компьютер потопил ${ai.countSunkShips()} кораблей.")
        println("Игра длилась $moves ходов.")

        ai.reset()

        println()
        println("Сыграть ещё? (y/n):")
        val answer = readln().trim().lowercase()
        playAgain = answer == "y" || answer == "yes" || answer == "д" || answer == "да"
    }

    println("Спасибо за игру!")
}
