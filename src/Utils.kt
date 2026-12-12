import kotlin.io.path.Path
import kotlin.io.path.readText
import kotlin.time.measureTime

/**
 * Reads lines from the given input txt file.
 */
fun readInput(name: String, allowTrim: Boolean = false) = Path("src/res/$name.txt")
    .readText()
    .let { if (allowTrim) it.trim() else it }
    .lines()

fun runAndMeasure(title: String = "Main", block: () -> Unit) {
    println("\n============ $title ============")
    measureTime {
        block()
    }.let { println("Time Taken: $it") }
    println("================================")
}