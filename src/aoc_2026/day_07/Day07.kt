package aoc_2026.day_07

import readInput
import kotlin.collections.iterator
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
        val findTarget = instructions.find { it.target == target }
        findTarget?.let { validInstructions.add(it) }

        when (findTarget) {
            is Instruction.Position, null -> return
            is Instruction.MiddleDistance -> {
                getValidInstructions(findTarget.point1)
                getValidInstructions(findTarget.point2)
            }

            is Instruction.RelativeDistance -> {
                getValidInstructions(findTarget.relative)
            }
        }
    }

    getValidInstructions(target)

    return validInstructions
}

private fun getCoordinatesOfTarget(
    validInstructions: List<Instruction>,
    target: String
): String {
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

private fun main() {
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

        return "// I can't"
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