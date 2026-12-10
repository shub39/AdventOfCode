package aoc_2026.day_03

import readInput
import kotlin.math.abs

private fun main() {
    // (Straight, Diagonal)
    fun getSquares(forest: List<String>): Pair<Int, Int> {
        // find trees
        val trees = mutableSetOf<Pair<Int, Int>>()
        forest.forEachIndexed { row, line ->
            line.forEachIndexed { col, value ->
                if (value == '#') {
                    trees.add(col to row)
                }
            }
        }

        // find straight squares
        val straightSquares = mutableSetOf<Set<Pair<Int, Int>>>()
        trees.forEach { topStart ->
            trees.minus(topStart).filter { it.first == topStart.first }.forEach { topEnd ->
                // iterate to topStart and topEnd
                val corners = mutableSetOf<Pair<Int, Int>>()
                corners.add(topStart)

                val side = abs(topEnd.second - topStart.second)
                corners.add(topEnd)

                // find points vertically
                val bottomStart = trees
                    .minus(corners)
                    .filter { it.second == topStart.second }
                    .find { abs(it.first - topStart.first) == side }
                    ?: return@forEach
                corners.add(bottomStart)
                val bottomEnd = trees
                    .minus(corners)
                    .filter { it.second == topEnd.second }
                    .find { abs(it.first - topEnd.first) == side }
                    ?: return@forEach
                corners.add(bottomEnd)

                // add if they are on the same row
                if (bottomStart.first == bottomEnd.first) {
                    straightSquares.add(corners)
                }
            }
        }

        val diagonalSquares = mutableSetOf<Set<Pair<Int, Int>>>()
        for (topStart in trees) {
            for (topEnd in trees) {
                // skip points in the same row or column
                if (topStart.first == topEnd.first || topStart.second == topEnd.second) {
                    continue
                }

                val dx = topEnd.first - topStart.first
                val dy = topEnd.second - topStart.second

                // points after rotating 90deg in the same direction
                val bottomStart = (topStart.first - dy) to (topStart.second + dx)
                val bottomEnd = (topEnd.first - dy) to (topEnd.second + dx)

                // check if points exists
                if (bottomStart in trees && bottomEnd in trees) {
                    diagonalSquares.add(setOf(topStart, topEnd, bottomStart, bottomEnd))
                }
            }
        }

        return Pair(straightSquares.size, diagonalSquares.size)
    }

    val inputForest = readInput("2026_Day03_Forest")
    val result = getSquares(inputForest)
    println("Straight Squares: ${result.first}")
    println("Rotated Squares: ${result.second}")
    println("All Squares: ${result.first + result.second}")
}