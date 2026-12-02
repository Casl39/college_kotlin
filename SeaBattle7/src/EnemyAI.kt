import kotlin.random.Random

class SmartAI(private val diagnosticsEnabled: Boolean = false) : Shooter {
    private val fired = mutableSetOf<Cell>()
    private val forbidden = mutableSetOf<Cell>()
    private val wounded = mutableListOf<Cell>()

    override fun chooseShot(): Cell? {
        val candidates = availableCells()
        if (candidates.isEmpty()) return null

        if (wounded.isNotEmpty()) {
            val hunt = huntCandidates().filter { it in candidates }
            if (hunt.isNotEmpty()) return hunt.first()
        }

        // шахматный поиск
        val checkerboard = candidates.filter { (it.row + it.col) % 2 == 0 }
        return (checkerboard.ifEmpty { candidates }).random(Random)
    }

    // поиск клеток по которым можно стрелять
    fun availableCells(): List<Cell> = allCells().filter { it !in fired && it !in forbidden }

    private fun huntCandidates(): List<Cell> {
        if (wounded.size == 1) {
            val first = wounded.first()
            return Direction.entries.map { Cell(first.row + it.dr, first.col + it.dc) }
        }

        val sameRow = wounded.all { it.row == wounded.first().row }
        val sameCol = wounded.all { it.col == wounded.first().col }
        return when {
            sameRow -> {
                val row = wounded.first().row
                listOf(
                    Cell(row, wounded.maxOf { it.col } + 1),
                    Cell(row, wounded.minOf { it.col } - 1)
                )
            }
            sameCol -> {
                val col = wounded.first().col
                listOf(
                    Cell(wounded.maxOf { it.row } + 1, col),
                    Cell(wounded.minOf { it.row } - 1, col)
                )
            }
            else -> emptyList()
        }
    }

    override fun onShotResult(cell: Cell, result: ShotResult) {
        when (result) {
            ShotResult.Miss -> fired.add(cell)

            ShotResult.Hit -> {
                fired.add(cell)
                wounded.add(cell)
                // Диагонали раненой палубы не могут содержать другой корабль.
                neighborsIncludingDiagonals(cell)
                    .filter { it.isInside() && it.row != cell.row && it.col != cell.col }
                    .forEach { forbidden.add(it) }
            }

            is ShotResult.Sunk -> {
                fired.add(cell)
                // Все клетки вокруг потопленного корабля
                result.cells.flatMap(::neighborsIncludingDiagonals)
                    .filter { it.isInside() }
                    .forEach { forbidden.add(it) }
                wounded.removeAll(result.cells.toSet())
            }

            ShotResult.AlreadyShot, ShotResult.OutOfBounds -> Unit
        }
    }

    fun isForbidden(cell: Cell): Boolean = cell in forbidden
    fun forbiddenCount(): Int = forbidden.size
    fun firedCount(): Int = fired.size
    fun woundedCount(): Int = wounded.size

    override fun reset() {
        fired.clear()
        forbidden.clear()
        wounded.clear()
    }

    // задание 4: только числа
    override fun diagnostics(): String? {
        if (!diagnosticsEnabled) return null
        return "[DIAG] SmartAI: доступно ${availableCells().size}, " +
            "запрещено ${forbidden.size}, обстреляно ${fired.size}, ранений ${wounded.size}"
    }
}

typealias EnemyAI = SmartAI
