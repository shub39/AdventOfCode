package aoc_2026.day_08

import kotlin.math.sqrt
import kotlin.ranges.until
import kotlin.time.measureTime

private fun main() {
    // calculate the sum of n natural no.
    fun getTri(n: Long): Long = if (n % 2 == 0L) {
        (n / 2L) * (n + 1L)
    } else {
        n * ((n + 1L) / 2L)
    }

    // get the nth char
    fun getNth(n: Long, seed: String): Char {
        val l = seed.length.toLong()

        // the index lies within seed, base case to reach
        if (n < l) return seed[n.toInt()]

        // quadratic formula to estimate where s might be
        // s(s+1)/2 ~= needed
        // s^2 + s ~= 2 * needed
        val needed = n - l
        var s = (((sqrt(8.0 * needed.toDouble() + 1.0) - 1.0) / 2.0).toLong())
            .coerceAtLeast(1L)

        // get s between the possible steps
        while (l + getTri(s - 2L) > n) s--
        while (n >= l + getTri(s - 1L)) {
            if (n < l + getTri(s)) break
            s++
        }

        // range where s might be from
        val blockStart = l + getTri(s - 1L)
        val idx = n - blockStart
        val newIdx = s + s - 2L - idx

        // recurse till we hit an index on seed
        return getNth(newIdx, seed)
    }

    fun getPassword(
        seed: String,
        passStart: Long,
        passLength: Int,
        offset: Long = 0
    ) {
        val ans = StringBuilder(passLength)
        for (i in 0 until passLength) {
            ans.append(getNth(passStart + offset + i - 1, seed))
        }
        println(ans)
    }

    // main
    val seed = "rbpvndfg"
    val passStart = 1626L
    val passLength = 16

    measureTime {
        getPassword(seed, passStart, passLength)
    }.let { println("Time Taken: $it") }

    measureTime {
        getPassword(seed, passStart, passLength, 100_000_000_000_000)
    }.let { println("Time Taken: $it") }
}