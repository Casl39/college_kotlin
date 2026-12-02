// Общий настройки для любого ИИ
interface Shooter {
    fun chooseShot(): Cell?

    // По умолчанию ИИ не интересуется результатом — это нужно RandomAI.
    fun onShotResult(cell: Cell, result: ShotResult) {}

    fun reset() {}

    // Диагностика выключена по умолчанию. null означает «ничего не печатать».
    fun diagnostics(): String? = null
}
