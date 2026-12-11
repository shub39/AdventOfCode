package aoc_2026.day_11

import readInput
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

private data class LongRange(val start: Long, val end: Long)

private fun List<LongRange>.mergeRanges(): List<LongRange> {
    if (isEmpty()) return emptyList()

    val sorted = sortedBy { it.start }
    return buildList {
        add(sorted.first())
        for (range in sorted.drop(1)) {
            val (start, end) = last()
            if (range.start <= end + 1) {
                this[lastIndex] = LongRange(start, maxOf(end, range.end))
            } else {
                add(range)
            }
        }
    }
}

private fun LongRange.intersect(other: LongRange): LongRange? {
    val s = maxOf(start, other.start)
    val e = minOf(end, other.end)
    return if (s <= e) LongRange(s, e) else null
}

private fun Instruction.reverseOperate(operand: LongRange): List<LongRange> {
    val possibles = mutableListOf<LongRange>()

    val [trueDomain, falseDomain] = when (val cond = condition) {
        is Condition.SmallerThan -> {
            LongRange(Long.MIN_VALUE, cond.i - 1) to LongRange(cond.i, Long.MAX_VALUE)
        }
        is Condition.LargerThan -> {
            LongRange(cond.i + 1, Long.MAX_VALUE) to LongRange(Long.MIN_VALUE, cond.i)
        }
        null -> {
            LongRange(Long.MIN_VALUE, Long.MAX_VALUE) to null
        }
    }

    val inverted = when (this) {
        is Instruction.Add -> LongRange(operand.start - i, operand.end - i)
        is Instruction.Sub -> LongRange(i - operand.end, i - operand.start)
    }
    inverted.intersect(trueDomain)?.let { possibles.add(it) }

    if (falseDomain != null) {
        operand.intersect(falseDomain)?.let { possibles.add(it) }
    }

    return possibles.mergeRanges()
}

// return location ids from item no
private fun part2(input: List<Instruction>, target: Long): Long {
    var currentNumbers = listOf(LongRange(target, target))

    input.reversed().forEach { instruction ->
        currentNumbers = currentNumbers
            .map { instruction.reverseOperate(it) }
            .flatMap { it.toList() }
            .mergeRanges()
    }

    return currentNumbers.sumOf { (val start, val end) -> end - start + 1 }
}

private fun main() {
    val input =
        readInput("2026_Day11")
//        """
//            acc = acc + 48 if acc < 460
//            acc = 1538 - acc
//            acc = 2109 - acc if acc > 1055
//            acc = acc + 513
//            acc = acc + -8 if acc > 1554
//            acc = 3937 - acc
//            acc = 4773 - acc if acc > 2385
//            acc = acc + 1 if acc > 2380
//            acc = 4765 - acc if acc < 2382
//            acc = acc + -1 if acc < 2384
//            acc = 4769 - acc if acc < 2385
//            acc = acc + -359
//        """.trimIndent().lines()

    runAndMeasure("Part 1") {
        val convertedInput = convertInput(input)
        val ans = part1(convertedInput, 2026L)

        println(ans)
    }

    runAndMeasure("Part 2") {
        val convertedInput = convertInput(input)
        val ans = part2(convertedInput, 2026L)

        println(ans)
    }
}