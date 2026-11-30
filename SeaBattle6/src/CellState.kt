enum class CellState {
    EMPTY,  // пусто (никого и ничего нет)
    SHIP,   // палуба корабля
    HIT,    // попадание
    MISS;   // промах

    fun toChar(): Char {
        return when (this) {
            CellState.EMPTY -> '.'
            CellState.SHIP  -> '#'
            CellState.HIT   -> 'X'
            CellState.MISS  -> 'O'
        }
    }
}
