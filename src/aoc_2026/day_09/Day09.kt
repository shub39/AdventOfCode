package aoc_2026.day_09

import readInput
import runAndMeasure

private sealed interface Tile {
    data object Obstruction : Tile // #
    data object Damaged : Tile // .
    data object Vertical : Tile // |
    data object Horizontal : Tile // -

    sealed interface Corner : Tile {
        data object TopLeftCorner : Corner // F
        data object TopRightCorner : Corner // 7
        data object BottomLeftCorner : Corner // L
        data object BottomRightCorner : Corner // J
    }
}

private fun Tile.toPrintMicroSeconds(): Int {
    return when (this) {
        Tile.Vertical -> 2
        Tile.Horizontal -> 3
        Tile.Corner.TopLeftCorner -> 5
        Tile.Corner.TopRightCorner -> 7
        Tile.Corner.BottomLeftCorner -> 11
        Tile.Corner.BottomRightCorner -> 13
        Tile.Damaged, Tile.Obstruction -> error("Should not happen!")
    }
}

private enum class Direction {
    UP, DOWN, LEFT, RIGHT
}

private fun tileForDirections(dirs: Set<Direction>): Tile? {
    return when (dirs) {
        setOf(Direction.UP, Direction.DOWN) -> Tile.Vertical
        setOf(Direction.LEFT, Direction.RIGHT) -> Tile.Horizontal
        setOf(Direction.DOWN, Direction.RIGHT) -> Tile.Corner.TopLeftCorner // F
        setOf(Direction.DOWN, Direction.LEFT) -> Tile.Corner.TopRightCorner // 7
        setOf(Direction.UP, Direction.RIGHT) -> Tile.Corner.BottomLeftCorner // L
        setOf(Direction.UP, Direction.LEFT) -> Tile.Corner.BottomRightCorner // J
        else -> null
    }
}

private val cornerCases = listOf(null, Tile.Obstruction)

private fun getPrintTime(lineIndex: Int, tileIndex: Int, tile: Tile) =
    ((1 + lineIndex + (1000 * tileIndex)) * tile.toPrintMicroSeconds()).toLong()

private fun Char.toTile(): Tile {
    return when (this) {
        '#' -> Tile.Obstruction
        '.' -> Tile.Damaged
        '-' -> Tile.Horizontal
        '|' -> Tile.Vertical
        'L' -> Tile.Corner.BottomLeftCorner
        'J' -> Tile.Corner.BottomRightCorner
        'F' -> Tile.Corner.TopLeftCorner
        '7' -> Tile.Corner.TopRightCorner
        else -> error("Invalid tile $this")
    }
}

private fun main() {
    fun solveBoard(input: List<String>) {
        val board = mutableListOf<MutableList<Tile>>()

        // generate the board
        input.forEach { line ->
            board.add(line.map { it.toTile() }.toMutableList())
        }

        val printTimes = mutableMapOf<Pair<Int, Int>, Long>()

        while (true) {
            var somethingChanged = false

            board.forEachIndexed { lineIndex, line ->
                if (somethingChanged) return@forEachIndexed

                line.forEachIndexed { tileIndex, tile ->
                    if (somethingChanged) return@forEachIndexed

                    if (tile == Tile.Damaged) {
                        val directions = mutableSetOf<Direction>()
                        val elimDirections = Direction.entries.toMutableSet()

                        val upperTile = if (lineIndex == 0) null else board[lineIndex - 1][tileIndex]
                        val lowerTile = if (lineIndex == board.lastIndex) null else board[lineIndex + 1][tileIndex]
                        val previousTile = if (tileIndex == 0) null else line[tileIndex - 1]
                        val nextTile = if (tileIndex == line.lastIndex) null else line[tileIndex + 1]

                        // corners
                        if (upperTile in cornerCases && previousTile in cornerCases) {
                            directions.add(Direction.RIGHT)
                            directions.add(Direction.DOWN)
                        } else if (upperTile in cornerCases && nextTile in cornerCases) {
                            directions.add(Direction.LEFT)
                            directions.add(Direction.DOWN)
                        } else if (lowerTile in cornerCases && previousTile in cornerCases) {
                            directions.add(Direction.RIGHT)
                            directions.add(Direction.UP)
                        } else if (lowerTile in cornerCases && nextTile in cornerCases) {
                            directions.add(Direction.LEFT)
                            directions.add(Direction.UP)
                        }

                        // calculate free directions
                        if (upperTile in listOf(Tile.Vertical, Tile.Corner.TopLeftCorner, Tile.Corner.TopRightCorner)) {
                            directions.add(Direction.UP)
                        }
                        if (lowerTile in listOf(
                                Tile.Vertical,
                                Tile.Corner.BottomRightCorner,
                                Tile.Corner.BottomLeftCorner
                            )
                        ) {
                            directions.add(Direction.DOWN)
                        }
                        if (previousTile in listOf(
                                Tile.Horizontal,
                                Tile.Corner.TopLeftCorner,
                                Tile.Corner.BottomLeftCorner
                            )
                        ) {
                            directions.add(Direction.LEFT)
                        }
                        if (nextTile in listOf(
                                Tile.Horizontal,
                                Tile.Corner.TopRightCorner,
                                Tile.Corner.BottomRightCorner
                            )
                        ) {
                            directions.add(Direction.RIGHT)
                        }

                        // eliminate blocked directions
                        if (upperTile in cornerCases + listOf(
                                Tile.Horizontal,
                                Tile.Corner.BottomRightCorner,
                                Tile.Corner.BottomLeftCorner
                            )
                        ) {
                            elimDirections.remove(Direction.UP)
                        }
                        if (lowerTile in cornerCases + listOf(
                                Tile.Horizontal,
                                Tile.Corner.TopLeftCorner,
                                Tile.Corner.TopRightCorner
                            )
                        ) {
                            elimDirections.remove(Direction.DOWN)
                        }
                        if (previousTile in cornerCases + listOf(
                                Tile.Vertical,
                                Tile.Corner.TopRightCorner,
                                Tile.Corner.BottomRightCorner
                            )
                        ) {
                            elimDirections.remove(Direction.LEFT)
                        }
                        if (nextTile in cornerCases + listOf(
                                Tile.Vertical,
                                Tile.Corner.TopLeftCorner,
                                Tile.Corner.BottomLeftCorner
                            )
                        ) {
                            elimDirections.remove(Direction.RIGHT)
                        }

                        if (directions.size == 2) {
                            tileForDirections(directions)?.let {
                                board[lineIndex][tileIndex] = it
                                printTimes[Pair(lineIndex, tileIndex)] = getPrintTime(lineIndex, tileIndex, it)
                                somethingChanged = true
                            }
                        } else if (elimDirections.size == 2) {
                            tileForDirections(elimDirections)?.let {
                                board[lineIndex][tileIndex] = it
                                printTimes[Pair(lineIndex, tileIndex)] = getPrintTime(lineIndex, tileIndex, it)
                                somethingChanged = true
                            }
                        }
                    } else if (
                        tile !in listOf(Tile.Obstruction, Tile.Damaged) &&
                        printTimes[Pair(lineIndex, tileIndex)] == null
                    ) {
                        printTimes[Pair(lineIndex, tileIndex)] = getPrintTime(lineIndex, tileIndex, tile)
                    }
                }
            }

            if (!somethingChanged) break
        }

        println(printTimes.values.sum())
    }

    val input =
        readInput("2026_Day09")
//        """
//        ..........
//        .|.F..|...
//        ..|....-..
//        ...L.F-..J
//        L...#...-.
//        .....-...|
//        ..7#L..|..
//        |.........
//        ..||..-.-.
//        ..........
//        """.trimIndent().lines()

    runAndMeasure {
        solveBoard(input)
    }
}