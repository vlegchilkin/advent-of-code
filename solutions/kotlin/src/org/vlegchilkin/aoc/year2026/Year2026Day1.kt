package org.vlegchilkin.aoc.year2026

import org.vlegchilkin.aoc.*


/**
* 2026/1: Dusty Shed
*/
class Year2026Day1(input: String) : Solution {
  private val lines = input.toList { it.toInt() }

  override fun partAB(): Pair<Int, Int> {
    val ascending = lines.groupingBy { it }.eachCount().toList().sortedBy { it.second }.map { it.first }
    val partA = ascending.takeLast(3).reduce { acc, i -> acc * i }
    val partB = ascending.take(3).reduce { acc, i -> acc * i }
    return partA to partB
  }

  companion object : Test(2026, 1, { Year2026Day1(it) })
}
