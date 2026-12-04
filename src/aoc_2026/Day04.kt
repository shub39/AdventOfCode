package aoc_2026

import readInput

fun main() {
    fun getTotalReqInstructions(barcodes: List<String>): Int {
        var instructions = 0

        for (code in barcodes) {
            // assume bad code
            var answer = code.length

            for (length in 1..code.length) {
                // store index and the corresponding valid char
                val slotChar = mutableMapOf<Int, Char>()
                var hasConflict = false

                for (index in code.indices) {
                    val ch = code[index]
                    if (ch == '?') continue

                    // slice indexes with each slice of length
                    val slot = index % length

                    if (slot in slotChar) {
                        if (slotChar[slot] != ch) {
                            // repeating str can't be of length
                            hasConflict = true
                            break
                        }
                    } else {
                        slotChar[slot] = ch
                    }
                }

                if (!hasConflict) {
                    answer = length
                    break
                }
            }

            instructions += answer
        }

        return instructions
    }

    val input = readInput("2026_Day04")
    val totalReqInstructions = getTotalReqInstructions(input)
    println("Total request instructions: $totalReqInstructions")

    val correctedInput = input.joinToString("")
    val correctTotalReqInstructions = getTotalReqInstructions(listOf(correctedInput))
    println("Corrected total request instructions: $correctTotalReqInstructions")
}