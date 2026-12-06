package org.vlegchilkin.aoc.year2026

import org.vlegchilkin.aoc.*


/**
 * 2026/5: Rhythmic Factory
 */
class Year2026Day5(input: String) : Solution {
  private val buttons = input.trim().split(Regex("\\s+")).map { Button.parse(it.removeSurrounding("[", "]")) }

  fun interface Button {
    fun apply(input: Int): Int

    companion object {
      fun parse(text: String): Button = when {
        text == "oct" -> Button { it.toString(8).toInt() }
        text == "bksp" -> Button { it / 10 }
        text.startsWith('*') -> text.drop(1).toInt().let { n -> Button { it * n } }
        text.startsWith('/') -> text.drop(1).toInt().let { n -> Button { it / n } }
        "->" in text -> text.split("->", limit = 2).let { [src, dst] -> Button { it.toString().replace(src, dst).toInt() } }
        text.isNotEmpty() && text.all { it.isDigit() } -> Button { (it.toString() + text).toInt() } // prefix 0 are gone because of .toInt()
        else -> error("Unknown button: $text")
      }
    }
  }

  private fun possible(limiter: (Int, Int) -> Boolean): Set<Int> {
    val seen = mutableSetOf(0)
    val queue = ArrayDeque(listOf(0 to 0))
    while (queue.isNotEmpty()) {
      val [num, deep] = queue.removeFirst()
      for (button in buttons) {
        val x = button.apply(num)
        if (!limiter(x, deep + 1)) continue
        if (seen.add(x)) {
          queue.addLast(x to deep + 1)
        }
      }
    }
    return seen
  }

  override fun partA(): Int {
    return possible { _, deep -> deep <= 3 }.sum()
  }

  override fun partB(): Int {
    return possible { value, _ -> value <= 9999 }.sum()
  }

  companion object : Test(2026, 5, { Year2026Day5(it) })
}
