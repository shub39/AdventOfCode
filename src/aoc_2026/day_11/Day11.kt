package aoc_2026.day_11

import runAndMeasure

private sealed interface Condition {
    data class SmallerThan(val i: Long) : Condition
    data class LargerThan(val i: Long) : Condition
}

private sealed interface Instruction {
    val condition: Condition?
    data class Add(val i: Long, override val condition: Condition? = null) : Instruction
    data class Sub(val i: Long, override val condition: Condition? = null) : Instruction
}

private fun convertInput(input: List<String>): List<Instruction> {
    return input.map { line ->
        val parts = line.split(" ")
        when {
            parts.contains("+") -> {
                Instruction.Add(
                    i = parts[4].toLong(),
                    condition = if (parts.contains("<")) {
                        Condition.SmallerThan(parts.last().toLong())
                    } else if (parts.contains(">")) {
                        Condition.LargerThan(parts.last().toLong())
                    } else null
                )
            }
            parts.contains("-") -> {
                Instruction.Sub(
                    i = parts[2].toLong(),
                    condition = if (parts.contains("<")) {
                        Condition.SmallerThan(parts.last().toLong())
                    } else if (parts.contains(">")) {
                        Condition.LargerThan(parts.last().toLong())
                    } else null
                )
            }
            else -> error("Should not happen!")
        }
    }
}

private fun Instruction.operate(operand: Long): Long {
    when (condition) {
        is Condition.SmallerThan -> if (operand >= (condition as Condition.SmallerThan).i) return operand
        is Condition.LargerThan -> if (operand <= (condition as Condition.LargerThan).i) return operand
        else -> {}
    }

    return when (this) {
        is Instruction.Add -> operand + i
        is Instruction.Sub -> i - operand
    }
}

// return location from product id
private fun part1(input: List<Instruction>, target: Long): Long {
    var ans = target

    input.forEach { instruction ->
        ans = instruction.operate(ans)
    }

    return ans
}


// return location ids from item no
private fun part2(input: List<Instruction>, target: Long): List<Long> {
    var currentNumbers = setOf(target)

    input.reversed().forEach { instruction ->
    }

    return currentNumbers.toList()
}

private fun main() {
    val input =
//        readInput("2026_Day11")
        """
            acc = acc + 48 if acc < 460
            acc = 1538 - acc
            acc = 2109 - acc if acc > 1055
            acc = acc + 513
            acc = acc + -8 if acc > 1554
            acc = 3937 - acc
            acc = 4773 - acc if acc > 2385
            acc = acc + 1 if acc > 2380
            acc = 4765 - acc if acc < 2382
            acc = acc + -1 if acc < 2384
            acc = 4769 - acc if acc < 2385
            acc = acc + -359                
        """.trimIndent().lines()

    runAndMeasure("Part 1") {
        val convertedInput = convertInput(input)
        val ans = part1(convertedInput, 2026L)

        println(ans)
    }

    runAndMeasure("Part 2") {
        val convertedInput = convertInput(input)
        val ans = part2(convertedInput, 2026L)

        println(ans.size)
    }
}