class Player(val name: String) {
    private val _field: Array<Array<CellState>> =
        Array(10) { Array(10) { CellState.EMPTY } }
    fun field(): Array<Array<CellState>> = _field

    private var _shots: Int = 0
    private var _hits: Int = 0

    val shots: Int
        get() = _shots

    val hits: Int
        get() = _hits

    fun accuracy(): Double =
        if (_shots == 0) 0.0 else _hits * 100.0 / _shots

    fun registerShot(hit: Boolean) {
        _shots++
        if (hit) _hits++
    }

    fun reset() {
        _shots = 0
        _hits = 0
        for (r in 0..9) {
            for (c in 0..9) {
                _field[r][c] = CellState.EMPTY
            }
        }
    }

    fun status(): String {
        val acc = String.format("%.1f", accuracy())
        return "Игрок $name: выстрелов $_shots, попаданий $_hits, точность $acc%"
    }
    fun isInside(row: Int, col: Int): Boolean {
        return row in 0..9 && col in 0..9
    }
    fun canPlaceShip(startRow: Int, startCol: Int, size: Int, horizontal: Boolean): Boolean {
        // Перебираем все палубы будущего корабля.
        for (i in 0 until size) {
            val r = if (horizontal) startRow else startRow + i
            val c = if (horizontal) startCol + i else startCol

            if (!isInside(r, c)) return false

            if (_field[r][c] != CellState.EMPTY) return false

            // 3. Все 8 соседей должны быть пустыми (или за границей).
            for (dr in -1..1) {
                for (dc in -1..1) {
                    if (dr == 0 && dc == 0) continue
                    val nr = r + dr
                    val nc = c + dc
                    if (isInside(nr, nc) && _field[nr][nc] == CellState.SHIP) {
                        return false
                    }
                }
            }
        }
        return true
    }

    fun hasShips(): Boolean {
        for (r in 0..9) {
            for (c in 0..9) {
                if (_field[r][c] == CellState.SHIP) return true
            }
        }
        return false
    }

    fun countShips(): Int {
        var count = 0
        for (r in 0..9) {
            for (c in 0..9) {
                if (_field[r][c] != CellState.SHIP) continue

                val hasShipAbove = isInside(r - 1, c) && _field[r - 1][c] == CellState.SHIP
                val hasShipLeft = isInside(r, c - 1) && _field[r][c - 1] == CellState.SHIP

                if (!hasShipAbove && !hasShipLeft) count++
            }
        }
        return count
    }

    fun countSunkShips(): Int {
        val visited = Array(10) { Array(10) { false } }
        var sunk = 0

        for (r in 0..9) {
            for (c in 0..9) {
                if (_field[r][c] != CellState.HIT || visited[r][c]) continue

                var hasAlivePart = false
                val stack = ArrayDeque<Pair<Int, Int>>()
                stack.addLast(r to c)
                visited[r][c] = true

                while (stack.isNotEmpty()) {
                    val (cr, cc) = stack.removeLast()

                    for ((dr, dc) in listOf(-1 to 0, 1 to 0, 0 to -1, 0 to 1)) {
                        val nr = cr + dr
                        val nc = cc + dc
                        if (!isInside(nr, nc)) continue

                        when (_field[nr][nc]) {
                            CellState.SHIP -> hasAlivePart = true
                            CellState.HIT -> if (!visited[nr][nc]) {
                                visited[nr][nc] = true
                                stack.addLast(nr to nc)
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

    fun placeShip(startRow: Int, startCol: Int, size: Int, horizontal: Boolean): Boolean {
        if (!canPlaceShip(startRow, startCol, size, horizontal)) {
            return false
        }
        for (i in 0 until size) {
            val r = if (horizontal) startRow else startRow + i
            val c = if (horizontal) startCol + i else startCol
            _field[r][c] = CellState.SHIP
        }
        return true
    }

    fun shoot(row: Int, col: Int): Boolean {
        if (!isInside(row, col)) {
            println("Выстрел за границу поля!")
            return false
        }
        val current = _field[row][col]
        if (current == CellState.HIT || current == CellState.MISS) {
            println("Сюда уже стреляли!")
            return false
        }
        val hit = (current == CellState.SHIP)
        _field[row][col] = if (hit) CellState.HIT else CellState.MISS
        registerShot(hit)
        return hit
    }
}
