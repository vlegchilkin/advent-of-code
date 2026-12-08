package org.vlegchilkin.aoc.year2026

import org.vlegchilkin.aoc.*
import kotlin.math.roundToInt
import kotlin.math.sqrt


/**
 * 2026/8: Word Pass
 */
class Year2026Day8(input: String) : Solution {
  private val seed: String
  private val passwordStart: Int
  private val passwordLength: Int

  init {
    val params = input.toList { it.split(": ", limit = 2).let { [key, value] -> key to value } }.toMap()
    seed = params.getValue("Seed")
    passwordStart = params.getValue("Password start").toInt()
    passwordLength = params.getValue("Password length").toInt()
  }

  /**
   * Letter at a 0-based [index] of the extended string, without building it:
   * every letter past the seed is a copy of an earlier one, so map the index back until it lands in the seed.
   */
  private fun letterAt(index: Long): Char {
    fun len(n: Long) = seed.length + n * (n + 1) / 2  // string length after step n

    var i = index
    while (i >= seed.length) {
      var n = sqrt(2.0 * (i - seed.length + 1)).toLong()
      while (len(n) <= i) n++
      while (len(n - 1) > i) n--
      val k = i - len(n - 1)  // k-th letter appended on step n
      i = (n - 1) + (n - 1 - k)
    }
    return seed[i.toInt()]
  }

  override fun partAB(): Pair<String, String> {
    val buffer = StringBuilder(seed)
    var step = 1

    fun generate(size: Int) {
      while (buffer.length < size) {
        buffer.append(buffer.substring(step - 1, step + step - 1).reversed())
        step++
      }
    }

    generate(passwordStart + passwordLength)
    val partA = buffer.substring(passwordStart - 1, passwordStart + passwordLength - 1)

    val partBStart = passwordStart + 100_000_000_000_000
    val finalStep = sqrt(2.0 * partBStart + passwordLength).roundToInt()
    val finalBufferSize = seed.length + finalStep * (finalStep + 1L) / 2
    generate(finalStep * 2)

    val offset = finalBufferSize - partBStart - passwordLength
    val bufferPointer = (finalStep + offset).toInt()
    val partB = buffer.substring(bufferPointer, bufferPointer + passwordLength).reversed()

    // another solution without memory buffer
    repeat(passwordLength) { i ->
      assert(partB[i] == letterAt(partBStart - 1 + i))
    }

    return partA to partB
  }

  companion object : Test(2026, 8, { Year2026Day8(it) })
}
