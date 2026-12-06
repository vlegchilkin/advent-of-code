package org.vlegchilkin.aoc.year2026

import org.vlegchilkin.aoc.*


/**
 * 2026/5: Rhythmic Factory
 */
class Year2026Day5(input: String) : Solution {
  private val buttons = input.trim().split(Regex("\\s+")).map { Button.parse(it.removeSurrounding("[", "]")) }

  sealed interface Button {
    fun apply(input: Int): Int

    data class Number(val digits: String) : Button {
      override fun apply(input: Int) = (input.toString() + digits).toInt() // prefix 0 are gone because of .toInt()
    }

    data class Multiply(val number: Int) : Button {
      override fun apply(input: Int) = input * number
    }

    data class Divide(val number: Int) : Button {
      override fun apply(input: Int) = input / number
    }

    data class Replace(val src: String, val dst: String) : Button {
      override fun apply(input: Int) = input.toString().replace(src, dst).toInt()
    }

    object Oct : Button {
      override fun apply(input: Int) = input.toString(8).toInt()
    }

    object Backspace : Button {
      override fun apply(input: Int) = input / 10
    }

    companion object {
      fun parse(text: String): Button = when {
        text == "oct" -> Oct
        text == "bksp" -> Backspace
        text.startsWith('*') -> Multiply(text.drop(1).toInt())
        text.startsWith('/') -> Divide(text.drop(1).toInt())
        "->" in text -> text.split("->", limit = 2).let { [src, dst] -> Replace(src, dst) }
        text.isNotEmpty() && text.all { it.isDigit() } -> Number(text)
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
        if (!limiter.invoke(x, deep)) continue
        if (seen.add(x)) {
          queue.addLast(x to deep + 1)
        }
      }
    }
    return seen
  }

  override fun partA(): Int {
    return possible { _, deep -> deep < 3 }.sum()
  }

  override fun partB(): Int {
    return possible { value, _ -> value <= 9999 }.sum()
  }

  companion object : Test(2026, 5, { Year2026Day5(it) })
}
