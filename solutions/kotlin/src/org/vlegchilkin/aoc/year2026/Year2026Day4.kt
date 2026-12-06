package org.vlegchilkin.aoc.year2026

import org.vlegchilkin.aoc.*


/**
 * 2026/4: Perilous Pier
 */
class Year2026Day4(input: String) : Solution {
  private val lines = input.toList { it }

  private fun pattern(code: String): Int = (1..code.length).first { m ->
    val n = (code.length + m - 1) / m
    (0..<m).all { j ->
      val symbol = (0..<n).fold(null as Char?) { acc, i ->
        if (acc == '#') return@fold '#'

        val current = code.getOrElse(i * m + j) { '?' }
        when {
          current == '?' -> acc
          acc == null || acc == current -> current
          else -> '#'
        }
      }

      symbol != '#'
    }
  }

  override fun partA(): Int {
    return lines.sumOf { code -> pattern(code) }
  }

  override fun partB(): Int {
    val code = lines.joinToString("")
    return pattern(code)
  }

  companion object : Test(2026, 4, { Year2026Day4(it) })
}
