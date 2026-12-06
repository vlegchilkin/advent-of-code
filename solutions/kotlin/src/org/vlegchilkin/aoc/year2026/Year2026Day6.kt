package org.vlegchilkin.aoc.year2026

import org.vlegchilkin.aoc.*


/**
 * 2026/6: Obscured Airfield
 */
class Year2026Day6(input: String) : Solution {
  val graph: Graph<Int> = input.toList { line ->
    line.split("-").let { [src, dst] ->
      src.toInt() to dst.split(",").map { it.toInt() }
    }
  }.toMap()

  private fun <T : Any> Graph<T>.gridLayout(): CSpace<T> {
    fun neighbours(node: T) = this[node].orEmpty()
    keys.singleOrNull()?.let { return CSpace(0..0, 0..0, mutableMapOf((0 to 0) to it)) }

    // walk the border from one corner to the next one
    val corner = keys.first { neighbours(it).size == 2 }
    val border = generateSequence(corner to neighbours(corner).first()) { [prev, cur] ->
      if (neighbours(cur).size == 2) null
      else cur to neighbours(cur).first { it != prev && neighbours(it).size <= 3 }
    }
    val firstRow = listOf(corner) + border.map { it.second }

    // each next row is the not-yet-used neighbour of the cell above
    val rows = generateSequence(emptyList<T>() to firstRow) { [prev, cur] ->
      val used = (prev + cur).toSet()
      val next = cur.map { node -> neighbours(node).firstOrNull { it !in used } ?: return@generateSequence null }
      cur to next
    }.map { it.second }.toList()

    val data = mutableMapOf<C, T>()
    rows.forEachIndexed { r, row -> row.forEachIndexed { c, node -> data[r to c] = node } }
    return CSpace(rows.indices, firstRow.indices, data)
  }

  override fun partAB(): Pair<Int, String> {
    val undirected = graph.undirected()
    val layout = undirected.gridLayout()
    val [low, hi] = layout.keys.minmax()
    val pos = low + (hi - low) / 2
    val partA = layout.getValue(pos)
    //undirected.draw(
    //  (Test.ROOT_PATH / "2026/day/6/puzzle.png").toFile(),
    //  positions = layout.uniqueObjects(),
    //)
    
    val fixed = listOf((47 to 30), (29 to 59), (56 to 35))

    val [x,y] = layout.orientations().firstNotNullOf { space ->
      val shifted = space.shift(fixed[0] - space.find(1)!!)
      if (shifted.find(2) == fixed[1] && shifted.find(3) == fixed[2]) shifted.find(2026)!! else null
    }
    return partA to "$x,$y"
  }

  companion object : Test(2026, 6, { Year2026Day6(it) })
}
