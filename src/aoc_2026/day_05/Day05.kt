package aoc_2026.day_05

import kotlin.time.measureTime

private sealed interface Button {
    data class Append(val value: Int) : Button
    data class Multiply(val value: Int) : Button
    data class Divide(val value: Int) : Button
    data class Replace(val oldValue: Char, val newValue: Char) : Button
    data object Octal : Button
    data object Backspace : Button
}

private fun String.toButton(): Button {
    return when {
        contains("*") -> Button.Multiply(get(2).digitToInt())
        contains("/") -> Button.Divide(get(2).digitToInt())
        contains("->") -> Button.Replace(get(1), get(4))
        contains("oct") -> Button.Octal
        contains("bksp") -> Button.Backspace
        else -> Button.Append(get(1).digitToInt())
    }
}

private fun Button.isValidStarter(): Boolean {
    return this is Button.Append || (this is Button.Replace && this.oldValue == '0')
}

private fun Int.operate(button: Button): Int {
    return when (button) {
        is Button.Multiply -> this * button.value
        is Button.Divide -> this / button.value
        is Button.Replace -> {
            this.toString()
                .replace(button.oldValue, button.newValue)
                .toInt()
        }

        is Button.Octal -> this.toString(8).toInt()
        is Button.Backspace -> this / 10
        is Button.Append -> (this * 10) + button.value
    }
}

private fun main() {
    fun sumOfNumbersReachableWithAtMost3Buttons(input: List<String>): Int {
        val buttons = input.map { it.toButton() }.sortedBy { !it.isValidStarter() }
        val validStarters = buttons.filter { it.isValidStarter() }

        val allCombos = mutableListOf<List<Button>>()
        for (starter in validStarters) {
            for (button in buttons.plus("")) {
                for (button2 in buttons.plus("")) {
                    val combo = mutableListOf(starter)
                    if (button is Button) combo.add(button)
                    if (button2 is Button) combo.add(button2)
                    allCombos.add(combo)
                }
            }
        }

        return allCombos.map { combo ->
            var value = 0
            combo.forEach { value = value.operate(it) }
            value
        }.distinct().sum()
    }

    fun sumOfNumbersWithAnyCombinationOfButtonsButLessThan5Digits(input: List<String>): Int {
        val buttons = input.map { it.toButton() }.sortedBy { !it.isValidStarter() }
        val validStarters = buttons.filter { it.isValidStarter() }

        val allSums = mutableSetOf<Int>()
        fun recursiveComboOperation(value: Int) {
            if (value !in 0..9999 || value in allSums) return

            allSums.add(value)
            for (button in buttons) {
                recursiveComboOperation(value.operate(button))
            }
        }

        for (starter in validStarters) {
           recursiveComboOperation(0.operate(starter))
        }

        return allSums.sum()
    }

    val input = "[*7] [*8] [bksp] [0->1] [1->9] [oct] [8] [/2] [9]".split(" ")

    measureTime {
        println("Part 1: ${sumOfNumbersReachableWithAtMost3Buttons(input)}")
    }.let { println("Time: $it") }

    measureTime {
        println("Part 2: ${sumOfNumbersWithAnyCombinationOfButtonsButLessThan5Digits(input)}")
    }.let { println("Time: $it") }
}