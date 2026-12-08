package aoc_2026

import kotlin.ranges.until
import kotlin.time.measureTime

private fun main() {
    fun getPassword(
        seed: String,
        passStart: Int,
        passLength: Int
    ) {
        var passString = seed
        var iteration = 1
        while (passString.length < passStart + passLength) {
            val snippet = passString.slice((iteration - 1) until (iteration * 2 - 1))
            passString += snippet.reversed()
            iteration++
        }

        println(passString.slice((passStart - 1)..(passStart - 1 + passLength)))
    }

    fun getRidiculousPassword(
        seed: String,
        passStart: Int,
        passLength: Int
    ) {
        val newPassStart = passStart + 100_000_000_000_000
        var iterations = 1
        error("Not Done")
    }

    // test
    val seed = "abcde" // abcde
    val passStart = 60
    val passLength = 8

    // main
//    val seed = "rbpvndfg"
//    val passStart = 1626
//    val passLength = 16

    measureTime {
        getPassword(seed, passStart, passLength)
    }.let { println("Time Taken: $it") }

    measureTime {
        getRidiculousPassword(seed, passStart, passLength)
    }.let { println("Time Taken: $it") }
}