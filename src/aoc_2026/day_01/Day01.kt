package aoc_2026.day_01

import readInput

private fun main() {
    fun findProductOfMostCommon3(lines: List<String>): Int {
        val numberInput = lines.map { it.toInt() }
        return numberInput
            .associateWith { no -> numberInput.count { it == no } }
            .asSequence()
            .sortedByDescending { (_, v) -> v }
            .take(3)
            .map { (k, _) -> k }
            .fold(1) { a, b -> a * b }
    }

    fun findProductOfLeastCommon3(lines: List<String>): Int {
        val numberInput = lines.map { it.toInt() }
        return numberInput
            .associateWith { no -> numberInput.count { it == no } }
            .asSequence()
            .sortedBy { (_, v) -> v }
            .take(3)
            .map { (k, _) -> k }
            .fold(1) { a, b -> a * b }
    }

    // test input
    println("--- Test ---")
    val testInput = readInput("2026_Day01_test")
    println("Most Common 3 : ${findProductOfMostCommon3(testInput)}") // must be equal to 186276
    println("Least Common 3 : ${findProductOfLeastCommon3(testInput)}") // must be equal to 193050

    // question
    println("--- Question ---")
    val input = readInput("2026_Day01")
    println("Most Common 3 : ${findProductOfMostCommon3(input)}")
    println("Least Common 3 : ${findProductOfLeastCommon3(input)}")
}
