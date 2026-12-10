package aoc_2026.day_10

import runAndMeasure

private sealed interface Tile {
    data object Path : Tile // .
    data object Crystal : Tile // #
    data object Robot : Tile // @
    data object Shelter : Tile // S
}

private fun Char.toTile(): Tile {
    return when (this) {
        '.' -> Tile.Path
        '#' -> Tile.Crystal
        '@' -> Tile.Robot
        'S' -> Tile.Shelter
        else -> error("Invalid character: $this")
    }
}

private fun Tile.toChar(): Char {
    return when (this) {
        Tile.Crystal -> '#'
        Tile.Robot -> '@'
        Tile.Shelter -> 'S'
        Tile.Path -> '.'
    }
}

private typealias Region = List<List<Tile>>

private data class Coord(val x: Int, val y: Int)

private fun convertInput(input: List<String>): List<Region> {
    val regions = mutableListOf<Region>()
    val currentRegion = mutableListOf<List<Tile>>()

    fun flushRegion() {
        if (currentRegion.isNotEmpty()) {
            regions.add(currentRegion.toList()) // or currentRegion.toList() if Region is a typealias
            currentRegion.clear()
        }
    }

    for (line in input) {
        if (line.isBlank()) {
            flushRegion()
        } else {
            currentRegion.add(line.map { it.toTile() })
        }
    }
    flushRegion()

    return regions
}

private fun Coord.getNeighbours(): Set<Coord> {
    return setOf(
        Coord(this.x - 1, this.y),
        Coord(this.x + 1, this.y),
        Coord(this.x, this.y - 1),
        Coord(this.x, this.y + 1)
    )
}

private fun part1(input: List<Region>): Long {
    var product = 1L

    input.forEach { region ->
        val robots = mutableSetOf<Coord>()
        val shelters = mutableSetOf<Coord>()
        val paths = mutableSetOf<Coord>()

        region.forEachIndexed { lineIndex, line ->
            line.forEachIndexed { tileIndex, tile ->
                when (tile) {
                    is Tile.Robot -> robots.add(Coord(lineIndex, tileIndex))
                    is Tile.Shelter -> shelters.add(Coord(lineIndex, tileIndex))
                    is Tile.Path -> paths.add(Coord(lineIndex, tileIndex))
                    else -> {}
                }
            }
        }

        var pathSize = 0
        robots.forEach { robot ->
            fun findShortestPath(
                start: Coord,
            ): Int? {
                val queue = ArrayDeque<Pair<Coord, Int>>()
                val visited = mutableSetOf<Coord>()

                queue.add(start to 0)
                visited.add(start)

                while (queue.isNotEmpty()) {
                    val [current, steps] = queue.removeFirst()

                    for (neighbour in current.getNeighbours()) {
                        if (neighbour in shelters) {
                            shelters.remove(neighbour)
                            paths.removeAll(visited)
                            return steps + 1
                        }
                        if (neighbour in paths && neighbour !in visited) {
                            visited.add(neighbour)
                            queue.add(neighbour to steps + 1)
                        }
                    }
                }

                return null
            }

            findShortestPath(robot)?.let { pathSize += it }
        }

        product *= pathSize
    }

    println(product)

    return product
}

private fun part2(input: List<Region>): Long {
    var product = 1L

    input.forEach { region ->
        val robots = mutableSetOf<Coord>()
        val shelters = mutableSetOf<Coord>()
        val paths = mutableSetOf<Coord>()

        region.forEachIndexed { lineIndex, line ->
            line.forEachIndexed { tileIndex, tile ->
                when (tile) {
                    is Tile.Robot -> robots.add(Coord(lineIndex, tileIndex))
                    is Tile.Shelter -> shelters.add(Coord(lineIndex, tileIndex))
                    is Tile.Path -> paths.add(Coord(lineIndex, tileIndex))
                    else -> {}
                }
            }
        }

        val queue = ArrayDeque<Pair<Coord, Int>>()
        val visited = mutableSetOf<Coord>()


    }

    println(product)

    return product
}

private fun main() {
    val input =
//        readInput("2026_Day10")
        """
            ###################
            #@#...#@....#@....#
            #.#.#.#.###.#.#####
            #...#.#.#.#.#.#...#
            #.#####.#.#.#.#.#.#
            #....S#...#S#...#S#
            ###################

            #########################
            #@..#.#@....#@..#.#@....#
            #.###.#.#####.#.#.#####.#
            #.....#.#...#.#.#.#.#...#
            #####.#.#.###.###.#.#.###
            #....S#....S#....S#....S#
            #########################

            #########################
            #@..#...#@....#.#@......#
            #.#.#.#.#.#####.#.#.#####
            #.#...#.#.#.....#.#.....#
            #.#######.#.###.#.#####.#
            #...#...#.#...#.#.#...#.#
            #.#.#.###.###.#.#.###.#.#
            #.#....S#.....#S#...#..S#
            #########################
        """.trimIndent().lines()

    runAndMeasure("Part 1") {
        val regions = convertInput(input)
        part1(regions)
    }

    runAndMeasure("Part 2") {
        val regions = convertInput(input)
        part2(regions)
    }
}