package aoc_2026.day_06

import readInput
import kotlin.time.measureTime

private fun convertInput(input: List<String>): Map<Int, List<Int>> {
    return input.associate { string ->
        val (key, value) = string.split("-")
        key.toInt() to value.split(",").map { it.toInt() }
    }
}

private fun rotate90(matrix: Array<IntArray>): Array<IntArray> {
    val n = matrix.size
    return Array(n) { r ->
        IntArray(n) { c ->
            matrix[n - 1 - c][r]
        }
    }
}

private fun flipHorizontal(matrix: Array<IntArray>): Array<IntArray> {
    val n = matrix.size
    return Array(n) { r ->
        IntArray(n) { c ->
            matrix[r][n - 1 - c]
        }
    }
}

private fun allOrientations(matrix: Array<IntArray>): List<Array<IntArray>> {
    val orientations = mutableListOf<Array<IntArray>>()
    var current = matrix

    repeat(4) {
        orientations.add(current)
        current = rotate90(current)
    }

    current = flipHorizontal(matrix)
    repeat(4) {
        orientations.add(current)
        current = rotate90(current)
    }

    return orientations
}

private fun main() {
    data class Coord(val x: Int, val y: Int)

    var matrix = emptyArray<IntArray>()

    fun getMiddleLightID(lights: Map<Int, List<Int>>): Int {
        val adjMap = mutableMapOf<Int, MutableSet<Int>>()

        // create a map of element -> adjacent elements
        lights.forEach { (u, neighbors) ->
            adjMap.getOrPut(u) { mutableSetOf() }.addAll(neighbors)
            neighbors.forEach { v ->
                adjMap.getOrPut(v) { mutableSetOf() }.add(u)
            }
        }

        // starting corners will have 2 adj
        val startingCorner = adjMap.entries.first { it.value.size == 2 }.key
        val visited = mutableSetOf(startingCorner)

        // calculating the first row
        val firstRow = mutableListOf(startingCorner)
        var current = adjMap[startingCorner]!!.first()
        while (true) {
            visited.add(current)
            firstRow.add(current)
            if (adjMap[current]!!.size == 2) break
            current = adjMap[current]!!.first { it !in visited && adjMap[it]!!.size <= 3 }
        }

        val side = firstRow.size
        matrix = Array(side) { IntArray(side) }
        for (c in 0 until side) matrix[0][c] = firstRow[c]

        // populating the rest rows
        for (r in 1 until side) {
            val leftMost = adjMap[matrix[r - 1][0]]!!.first { it !in visited }
            matrix[r][0] = leftMost
            visited.add(leftMost)

            for (c in 1 until side) {
                val above = adjMap[matrix[r - 1][c]]!!
                val left = adjMap[matrix[r][c - 1]]!!
                val nextCell = above.first { it in left && it !in visited }
                matrix[r][c] = nextCell
                visited.add(nextCell)
            }
        }

        return matrix[side / 2][side / 2]
    }

    fun findWithMatrix(
        p1: Pair<Int, Coord>,
        p2: Pair<Int, Coord>,
        p3: Pair<Int, Coord>,
        target: Int
    ): String {
        // find the coordinates
        fun findPos(grid: Array<IntArray>, target: Int): Pair<Int, Int> {
            for (r in grid.indices) {
                for (c in grid[r].indices) {
                    if (grid[r][c] == target) return r to c
                }
            }
            error("Target $target not found")
        }

        for (grid in allOrientations(matrix)) {
            val (r1, c1) = findPos(grid, p1.first)
            val (r2, c2) = findPos(grid, p2.first)
            val (r3, c3) = findPos(grid, p3.first)

            // match the difference between given set of coords
            val matches2 = (c2 - c1 == p2.second.x - p1.second.x)
                    && (r2 - r1 == p2.second.y - p1.second.y)
            val matches3 = (c3 - c1 == p3.second.x - p1.second.x)
                    && (r3 - r1 == p3.second.y - p1.second.y)

            if (matches2 && matches3) {
                val (rTarget, cTarget) = findPos(grid, target)
                val finalX = p1.second.x + (cTarget - c1)
                val finalY = p1.second.y + (rTarget - r1)
                return "$finalX,$finalY"
            }
        }

        error("No matching orientation found")
    }

    val input = readInput("2026_Day06")
    val convertedInput = convertInput(input)

    measureTime {
        println("Part one: ${getMiddleLightID(convertedInput)}")
    }.let { println("Time: $it") }

    measureTime {
        val result = findWithMatrix(
            Pair(1, Coord(47, 30)),
            Pair(2, Coord(29, 59)),
            Pair(3, Coord(56, 35)),
            2026
        )
        println("Part two: $result")
    }.let { println("Time: $it") }
}