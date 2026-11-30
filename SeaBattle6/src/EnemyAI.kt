enum class Direction {
    LEFT,
    RIGHT,
    UP,
    DOWN
}
enum class Difficulty {
    EASY,   // случайные выстрелы, без добивания
    MEDIUM, // поиск + добивание, без памяти направлений
    HARD    // поиск + добивание + память направлений
}

class EnemyAI(
    private val target: Player,
    private val difficulty: Difficulty = Difficulty.HARD
) {

    private val hits: MutableList<Pair<Int, Int>> = mutableListOf()
    private var hunting: Boolean = false
    private val triedDirections: MutableSet<Direction> = mutableSetOf()
    private var lastDirection: Direction? = null

    fun chooseShot(): Pair<Int, Int> {
        if (difficulty == Difficulty.EASY) return chooseSearchShot()
        return if (hunting) chooseHuntShot() else chooseSearchShot()
    }

    private fun chooseSearchShot(): Pair<Int, Int> {
        var r: Int
        var c: Int
        var attempts = 0
        do {
            r = kotlin.random.Random.nextInt(0, 10)
            c = kotlin.random.Random.nextInt(0, 10)
            attempts++
            if (attempts > 1000) return Pair(0, 0)
        } while (!target.canShootAt(r, c))
        return Pair(r, c)
    }

    private fun chooseHuntShot(): Pair<Int, Int> {
        if (hits.isEmpty()) {
            resetHunt()
            return chooseSearchShot()
        }

        if (hits.size == 1) {
            val (r, c) = hits[0]
            val neighbors = listOf(
                Pair(r - 1, c),
                Pair(r + 1, c),
                Pair(r, c - 1),
                Pair(r, c + 1)
            )
            for (p in neighbors) {
                if (target.canShootAt(p.first, p.second)) {
                    return p
                }
            }
            resetHunt()
            return chooseSearchShot()
        }

        val (r1, c1) = hits[0]
        val (r2, c2) = hits[1]
        val horizontal = (r1 == r2)

        //HARD
        val useMemory = (difficulty == Difficulty.HARD)

        if (horizontal) {
            var minCol = c1
            var maxCol = c1
            val row = r1
            for ((_, hc) in hits) {
                if (hc < minCol) minCol = hc
                if (hc > maxCol) maxCol = hc
            }
            val tryLeftFirst = useMemory && Direction.RIGHT in triedDirections
            if (tryLeftFirst) {
                val leftCol = minCol - 1
                if (target.canShootAt(row, leftCol)) {
                    lastDirection = Direction.LEFT
                    return Pair(row, leftCol)
                }
                val rightCol = maxCol + 1
                if (target.canShootAt(row, rightCol)) {
                    lastDirection = Direction.RIGHT
                    return Pair(row, rightCol)
                }
            } else {
                val rightCol = maxCol + 1
                if (target.canShootAt(row, rightCol)) {
                    lastDirection = Direction.RIGHT
                    return Pair(row, rightCol)
                }
                val leftCol = minCol - 1
                if (target.canShootAt(row, leftCol)) {
                    lastDirection = Direction.LEFT
                    return Pair(row, leftCol)
                }
            }
        } else {
            var minRow = r1
            var maxRow = r1
            val col = c1
            for ((hr, _) in hits) {
                if (hr < minRow) minRow = hr
                if (hr > maxRow) maxRow = hr
            }
            val tryUpFirst = useMemory && Direction.DOWN in triedDirections
            if (tryUpFirst) {
                val upRow = minRow - 1
                if (target.canShootAt(upRow, col)) {
                    lastDirection = Direction.UP
                    return Pair(upRow, col)
                }
                val downRow = maxRow + 1
                if (target.canShootAt(downRow, col)) {
                    lastDirection = Direction.DOWN
                    return Pair(downRow, col)
                }
            } else {
                val downRow = maxRow + 1
                if (target.canShootAt(downRow, col)) {
                    lastDirection = Direction.DOWN
                    return Pair(downRow, col)
                }
                val upRow = minRow - 1
                if (target.canShootAt(upRow, col)) {
                    lastDirection = Direction.UP
                    return Pair(upRow, col)
                }
            }
        }

        resetHunt()
        return chooseSearchShot()
    }

    private fun resetHunt() {
        hunting = false
        hits.clear()
        triedDirections.clear()
        lastDirection = null
    }

    fun onShotResult(row: Int, col: Int, hit: Boolean) {
        // EASY не ведёт состояние добивания.
        if (difficulty == Difficulty.EASY) return

        if (hit) {
            hits.add(Pair(row, col))
            hunting = true
            lastDirection = null
        } else {
            if (difficulty == Difficulty.HARD && hunting && lastDirection != null) {
                triedDirections.add(lastDirection!!)
            }
            lastDirection = null
        }
    }

    fun countSunkShips(): Int {
        val visited = Array(10) { Array(10) { false } }
        var sunk = 0

        for (r in 0..9) {
            for (c in 0..9) {
                if (target.field()[r][c] != CellState.HIT || visited[r][c]) continue

                var hasAlivePart = false
                val stack = ArrayDeque<Pair<Int, Int>>()
                stack.addLast(Pair(r, c))
                visited[r][c] = true

                while (stack.isNotEmpty()) {
                    val (cr, cc) = stack.removeLast()
                    for ((dr, dc) in listOf(-1 to 0, 1 to 0, 0 to -1, 0 to 1)) {
                        val nr = cr + dr
                        val nc = cc + dc
                        if (!target.isInside(nr, nc)) continue

                        when (target.field()[nr][nc]) {
                            CellState.SHIP -> hasAlivePart = true
                            CellState.HIT -> if (!visited[nr][nc]) {
                                visited[nr][nc] = true
                                stack.addLast(Pair(nr, nc))
                            }
                            else -> {}
                        }
                    }
                }

                if (!hasAlivePart) sunk++
            }
        }
        return sunk
    }

    fun reset() {
        hits.clear()
        triedDirections.clear()
        hunting = false
        lastDirection = null
    }
}
