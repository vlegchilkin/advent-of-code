package org.vlegchilkin.aoc.year2026

import org.vlegchilkin.aoc.*
import kotlin.math.min


/**
 * 2026/3: Foggy Forest
 */
class Year2026Day3(input: String) : Solution {
  private val space = input.toCSpace { it == '#' }

  override fun partA(): Int {
    val corners = listOf(Direction.S, Direction.E, Direction.SE)
    val total = space.keys.sumOf { a ->
      val maxSize = min(space.rows.last - a.first, space.cols.last - a.second)
      (1..maxSize).count { i -> corners.all { a + it * i in space } }
    }
    return total
  }

  override fun partB(): Int {
    return space.keys.combinations(2).count { [a, b] ->
      val ab = b - a
      val side = ab.clockwise()
      ab.second > 0 && b + side in space && a + side in space
    }
  }

  companion object : Test(2026, 3, { Year2026Day3(it) })
}
