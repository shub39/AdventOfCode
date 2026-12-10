import java.math.BigInteger
import java.security.MessageDigest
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

/**
 * Converts string to md5 hash.
 */
fun String.md5() = BigInteger(1, MessageDigest.getInstance("MD5").digest(toByteArray()))
    .toString(16)
    .padStart(32, '0')

/**
 * The cleaner shorthand for printing output.
 */
fun Any?.println() = println(this)

fun runAndMeasure(title: String = "Main", block: () -> Unit) {
    println("\n============ $title ============")
    measureTime {
        block()
    }.let { println("Time Taken: $it") }
    println("================================")
}