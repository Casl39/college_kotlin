// результат попытки поставить корабль
sealed interface ShipPlacementResult {
    data class Success(val cells: List<Cell>) : ShipPlacementResult
    data object OutOfBounds : ShipPlacementResult
    data object TouchingShip : ShipPlacementResult
    data object InvalidSize : ShipPlacementResult
}
