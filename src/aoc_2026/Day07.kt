package aoc_2026

import readInput
import kotlin.math.abs
import kotlin.math.roundToInt
import kotlin.time.measureTime

private sealed interface Instruction {
    val target: String

    data class Position(
        override val target: String,
        val x: Int,
        val y: Int
    ) : Instruction

    data class RelativeDistance(
        override val target: String,
        val relative: String,
        val x: Int,
        val y: Int
    ) : Instruction

    data class MiddleDistance(
        override val target: String,
        val point1: String,
        val point2: String,
    ) : Instruction
}

private fun String.toInstruction(): Instruction {
    val split = this.split(" ")
    return when {
        split.contains("is") && split.contains("at") -> {
            val coords = split[3].split(",")
            Instruction.Position(
                target = split[0],
                x = coords[0].toInt(),
                y = coords[1].toInt()
            )
        }

        split.contains("is") && split.contains("from") -> {
            val coords = split[2].split(",")
            Instruction.RelativeDistance(
                target = split[0],
                relative = split[4],
                x = coords[0].toInt(),
                y = coords[1].toInt()
            )
        }

        else -> {
            Instruction.MiddleDistance(
                target = split[0],
                point1 = split[3],
                point2 = split[5],
            )
        }
    }
}

private fun buildValidInstructions(
    instructions: List<Instruction>,
    target: String,
): List<Instruction> {
    val validInstructions = mutableListOf<Instruction>()

    fun getValidInstructions(target: String) {
        val findTarget = instructions.find { it.target == target && it !in validInstructions }
            ?: instructions.find {
                when (it) {
                    is Instruction.MiddleDistance -> it.point1 == target || it.point2 == target
                    is Instruction.RelativeDistance -> it.relative == target
                    else -> false
                } && it !in validInstructions
            }
        findTarget?.let { validInstructions.add(it) }

        when (findTarget) {
            is Instruction.Position, null -> return
            is Instruction.MiddleDistance -> {
                getValidInstructions(findTarget.target)
                getValidInstructions(findTarget.point1)
                getValidInstructions(findTarget.point2)
            }

            is Instruction.RelativeDistance -> {
                getValidInstructions(findTarget.target)
                getValidInstructions(findTarget.relative)
            }
        }
    }

    getValidInstructions(target)

    return validInstructions
}

private fun getCoordinatesOfTarget(validInstructions: List<Instruction>, target: String): String {
    val reducedInstructions = mutableListOf<Instruction.Position>()

    validInstructions.reversed().forEach { instruction ->
        when (instruction) {
            is Instruction.Position -> reducedInstructions.add(instruction)
            is Instruction.MiddleDistance -> {
                val point1 = reducedInstructions.find { it.target == instruction.point1 }!!
                val point2 = reducedInstructions.find { it.target == instruction.point2 }!!
                reducedInstructions.add(
                    Instruction.Position(
                        target = instruction.target,
                        x = (point1.x + point2.x) / 2,
                        y = (point1.y + point2.y) / 2
                    )
                )
            }

            is Instruction.RelativeDistance -> {
                val relativePosition = reducedInstructions.find { it.target == instruction.relative }!!
                reducedInstructions.add(
                    Instruction.Position(
                        target = instruction.target,
                        x = instruction.x + relativePosition.x,
                        y = instruction.y + relativePosition.y
                    )
                )
            }
        }
    }

    return reducedInstructions.find { it.target == target }!!.let { "${it.x},${it.y}" }
}

// Gauss elimination helpers ==============================================================

data class LinearEquation(
    val coeffs: Map<String, Double>,
    val rhs: Double
)

private fun buildAxisEquations(
    instructions: List<Instruction>,
    knownValues: Map<String, Int>,
    axisSelector: (Instruction.RelativeDistance) -> Int
): List<LinearEquation> {
    val equations = mutableListOf<LinearEquation>()

    // Anchor any already-known points on this axis: 1 * P = knownVal
    for ((point, value) in knownValues) {
        equations += LinearEquation(
            coeffs = mapOf(point to 1.0),
            rhs = value.toDouble()
        )
    }

    for (instruction in instructions) {
        when (instruction) {
            is Instruction.Position -> continue

            is Instruction.RelativeDistance -> {
                // target - relative = delta
                val delta = axisSelector(instruction).toDouble()
                val rawTerms = listOf(
                    instruction.target to 1.0,
                    instruction.relative to -1.0
                )
                equations += reduceKnownTerms(rawTerms, constantRhs = delta, knownValues = knownValues)
            }

            is Instruction.MiddleDistance -> {
                // target = (point1 + point2) / 2  =>  2*target - point1 - point2 = 0
                val rawTerms = listOf(
                    instruction.target to 2.0,
                    instruction.point1 to -1.0,
                    instruction.point2 to -1.0
                )
                equations += reduceKnownTerms(rawTerms, constantRhs = 0.0, knownValues = knownValues)
            }
        }
    }

    return equations
}

private fun reduceKnownTerms(
    rawTerms: List<Pair<String, Double>>,
    constantRhs: Double,
    knownValues: Map<String, Int>
): LinearEquation {
    var rhs = constantRhs
    val mergedCoeffs = mutableMapOf<String, Double>()

    for ((point, weight) in rawTerms) {
        val known = knownValues[point]
        if (known != null) {
            // Move known * weight to the right-hand side
            rhs -= weight * known.toDouble()
        } else {
            mergedCoeffs[point] = (mergedCoeffs[point] ?: 0.0) + weight
        }
    }

    // Drop near-zero coefficients (e.g., if point1 == point2 in MiddleDistance)
    val cleaned = mergedCoeffs.filterValues { abs(it) > 1e-9 }
    return LinearEquation(coeffs = cleaned, rhs = rhs)
}

private fun solveAxisWithGaussianElimination(
    instructions: List<Instruction>,
    knownValues: Map<String, Int>,
    isYAxis: Boolean = false
): Map<String, Int> {
    val equations = buildAxisEquations(
        instructions = instructions,
        knownValues = knownValues,
        axisSelector = { if (isYAxis) it.y else it.x }
    ).filter { it.coeffs.isNotEmpty() || abs(it.rhs) > 1e-9 }

    if (equations.isEmpty()) return knownValues

    val variables = equations
        .flatMap { it.coeffs.keys }
        .distinct()
        .sorted()

    val varToCol = variables.withIndex().associate { it.value to it.index }
    val numRows = equations.size
    val numCols = variables.size

    // Augmented matrix [A | b]
    val matrix = Array(numRows) { r ->
        DoubleArray(numCols + 1).apply {
            for ((name, coeff) in equations[r].coeffs) {
                val col = varToCol[name] ?: continue
                this[col] += coeff
            }
            this[numCols] = equations[r].rhs
        }
    }

    val eps = 1e-7
    val pivotRowForCol = IntArray(numCols) { -1 }
    var row = 0

    for (col in 0 until numCols) {
        if (row >= numRows) break

        // Partial pivoting: find row with largest |matrix[r][col]|
        var maxRow = row
        var maxVal = abs(matrix[row][col])
        for (r in row + 1 until numRows) {
            val candidate = abs(matrix[r][col])
            if (candidate > maxVal) {
                maxVal = candidate
                maxRow = r
            }
        }

        if (maxVal < eps) {
            // Column is free or underdetermined; skip
            continue
        }

        if (maxRow != row) {
            val tmp = matrix[row]
            matrix[row] = matrix[maxRow]
            matrix[maxRow] = tmp
        }

        pivotRowForCol[col] = row

        // Eliminate below pivot
        val pivot = matrix[row][col]
        for (r in row + 1 until numRows) {
            val factor = matrix[r][col] / pivot
            if (abs(factor) < eps) continue
            matrix[r][col] = 0.0
            for (c in col + 1..numCols) {
                matrix[r][c] -= factor * matrix[row][c]
            }
        }

        row++
    }

    // Back-substitution for pivot variables (free variables default to 0.0 if underdetermined)
    val solution = DoubleArray(numCols)
    for (col in numCols - 1 downTo 0) {
        val pRow = pivotRowForCol[col]
        if (pRow == -1) continue

        var sum = matrix[pRow][numCols]
        for (c in col + 1 until numCols) {
            sum -= matrix[pRow][c] * solution[c]
        }
        solution[col] = sum / matrix[pRow][col]
    }

    val result = knownValues.toMutableMap()
    for ((name, idx) in varToCol) {
        result[name] = solution[idx].roundToInt()
    }
    return result
}

// ===========================================================================================

fun main() {
    data class Coord(val x: Int, val y: Int)

    fun getCoordinatesOfShovel(instructions: List<Instruction>): String {
        val validInstructions = buildValidInstructions(instructions, target = "SHOVEL")
        return getCoordinatesOfTarget(validInstructions, target = "SHOVEL")
    }

    fun getCoordinatesOfX(instructions: List<Instruction>): String {
        val validInstructions = instructions.toMutableList()
        val knownPoints = mutableMapOf<String, Coord>()

        validInstructions.filterIsInstance<Instruction.Position>().forEach {
            knownPoints[it.target] = Coord(it.x, it.y)
            validInstructions.remove(it)
        }
        while (knownPoints["X"] == null) {
            val instructionsToRemove = mutableListOf<Instruction>()

            for (instruction in validInstructions) {
                when (instruction) {
                    is Instruction.MiddleDistance -> {
                        val point1 = knownPoints[instruction.point1]
                        val point2 = knownPoints[instruction.point2]
                        val target = knownPoints[instruction.target]
                        if (point1 != null && point2 != null) {
                            knownPoints[instruction.target] = Coord(
                                x = (point1.x + point2.x) / 2,
                                y = (point1.y + point2.y) / 2
                            )
                            instructionsToRemove.add(instruction)
                        } else if (target != null && point1 != null) {
                            knownPoints[instruction.point2] = Coord(
                                x = (2 * target.x - point1.x),
                                y = (2 * target.y - point1.y)
                            )
                            instructionsToRemove.add(instruction)
                        } else if (target != null && point2 != null) {
                            knownPoints[instruction.point1] = Coord(
                                x = (2 * target.x - point2.x),
                                y = (2 * target.y - point2.y)
                            )
                            instructionsToRemove.add(instruction)
                        }
                    }

                    is Instruction.RelativeDistance -> {
                        val relativePosition = knownPoints[instruction.relative]
                        val targetPosition = knownPoints[instruction.target]
                        if (relativePosition != null) {
                            knownPoints[instruction.target] = Coord(
                                x = relativePosition.x + instruction.x,
                                y = relativePosition.y + instruction.y
                            )
                            instructionsToRemove.add(instruction)
                        } else if (targetPosition != null) {
                            knownPoints[instruction.relative] = Coord(
                                x = targetPosition.x - instruction.x,
                                y = targetPosition.y - instruction.y
                            )
                            instructionsToRemove.add(instruction)
                        }
                    }

                    else -> continue
                }
            }

            if (instructionsToRemove.isEmpty()) break

            instructionsToRemove.forEach {
                validInstructions.remove(it)
            }
        }

        // I used AI for guass elimination on the rest of the instructions because
        // implementing it myself would take a lot of time, maybe will do it myself later
        val solvedX = solveAxisWithGaussianElimination(
            instructions = validInstructions,
            knownValues = knownPoints.mapValues { it.value.x },
            isYAxis = false
        )
        val solvedY = solveAxisWithGaussianElimination(
            instructions = validInstructions,
            knownValues = knownPoints.mapValues { it.value.y },
            isYAxis = true
        )

        val xCoord = solvedX["X"] ?: error("X could not be determined")
        val yCoord = solvedY["X"] ?: error("X could not be determined")
        return "$xCoord,$yCoord"
    }

    val input = readInput("2026_Day07")
    val instructions = input.map { it.toInstruction() }

    measureTime {
        println("Coordinates Of Shovel: ${getCoordinatesOfShovel(instructions)}")
    }.let { println("Time taken: $it") }

    measureTime {
        println("Coordinates Of X: ${getCoordinatesOfX(instructions)}")
    }.let { println("Time taken: $it") }
}