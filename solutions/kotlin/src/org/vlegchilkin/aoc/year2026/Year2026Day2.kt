package org.vlegchilkin.aoc.year2026

import org.vlegchilkin.aoc.*


/**
* 2026/2: Fulminating Farmland
*/
class Year2026Day2(input: String) : Solution {
  private val program = input.trim()

  override fun partA(): Any {
    val waypoints = "roygbv"
    val index = waypoints.withIndex().associate { [i, ch] -> ch to i }
    val finalPos = program.fold(0) { pos, c ->
      pos + (checkNotNull(index[c]) - pos - 1).mod(waypoints.length) + 1
    }
    return finalPos
  }

  override fun partB(): Any {
    val counters = program.toList().groupingBy { it }.eachCount()
    var overflow = -1
    var total = 0
    for (c in "rvbgyo") {
      val amount = counters.getOrDefault(c, 0)
      if (amount > 0) {
        total += amount * 6 - overflow - 1
      }
      overflow = if (amount == 0) overflow + 1 else 0
    }
    return total
  }

  companion object : Test(2026, 2, { Year2026Day2(it) })
}
