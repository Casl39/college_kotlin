import kotlin.random.Random

// Простой ИИ
class RandomAI(private val diagnosticsEnabled: Boolean = false) : Shooter {
    private val fired = mutableSetOf<Cell>()

    override fun chooseShot(): Cell? =
        allCells().filter { it !in fired }.randomOrNull(Random)

    override fun onShotResult(cell: Cell, result: ShotResult) {
        when (result) {
            ShotResult.Miss, ShotResult.Hit, is ShotResult.Sunk -> fired.add(cell)
            ShotResult.AlreadyShot, ShotResult.OutOfBounds -> Unit
        }
    }

    override fun reset() {
        fired.clear()
    }

    override fun diagnostics(): String? {
        if (!diagnosticsEnabled) return null
        return "[DIAG] RandomAI: доступно ${allCells().count { it !in fired }}, " +
            "обстреляно ${fired.size}"
    }
}
