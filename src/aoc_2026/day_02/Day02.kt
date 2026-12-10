package aoc_2026.day_02

import readInput
import kotlin.text.iterator

private fun main() {
    val pathUnit = "roygbvroygbv"
    val priority = "rvbgyo"

    fun countDistance(program: String): Int {
        var dist = 0
        var currentLetter = 'r'
        for (c in program) {
            if (currentLetter == c) dist += 6

            if (currentLetter != c) {
                val first = pathUnit.indexOf(currentLetter)
                val second = pathUnit.drop(first).indexOf(c)

                dist += second

                currentLetter = c
            }
        }
        return dist
    }

    fun rearrangeProgram(program: String): String {
        return program
            .associateWith { char -> program.count { it == char } }
            .asSequence()
            .sortedBy { (v, _) -> priority.indexOf(v) }
            .joinToString(separator = "") {
                "${it.key}".repeat(it.value)
            }
    }

    // tests
    println("--- Tests ---")
    println(countDistance("obbvb")) // should be 16
    println(countDistance("roygbv")) // should be 11
    println(countDistance("vbgyor")) // should be 30
    println(countDistance("vvvvvv")) // should be 35

    println(rearrangeProgram("rybryb")) // should be rrbbyy
    println(countDistance(rearrangeProgram("vrvbvg"))) // should be 33
    println(countDistance(rearrangeProgram("groovyyoyo"))) // should be 55
    println(countDistance(rearrangeProgram("roygbvroygbvroygbv"))) // should be 103


    // question
    println("--- Question ---")
    val program = readInput("2026_Day02_Program").first()
    println(countDistance(program))
    val rearrangedProgram = rearrangeProgram(program)
    println(countDistance(rearrangedProgram))
}