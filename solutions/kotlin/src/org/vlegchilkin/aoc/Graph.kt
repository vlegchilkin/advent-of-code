package org.vlegchilkin.aoc

typealias Graph<T> = Map<T, Collection<T>>

fun <T> Graph<T>.topologicalSort(nodes: Collection<T>): List<T> {
  val remains = nodes.toMutableSet()
  val reverseOrdered = mutableListOf<T>()

  fun dfs(nodes: Collection<T>) {
    nodes.forEach { node ->
      if (!remains.remove(node)) return@forEach
      this[node]?.let { dfs(it) }
      reverseOrdered.add(node)
    }
  }

  dfs(nodes)

  return reverseOrdered.asReversed()
}

fun <T> Graph<T>.topologicalTransitiveSort(nodes: Collection<T>): List<T> {
  return topologicalSort(keys).filter { nodes.contains(it) }
}

fun <T> Graph<T>.components(): List<Set<T>> {
  val result = mutableListOf<Set<T>>()
  val unprocessed = this.keys.toMutableSet()
  while (unprocessed.isNotEmpty()) {
    val start = unprocessed.first().also { unprocessed.remove(it) }
    val pack = mutableSetOf<T>()
    val queue = ArrayDeque(listOf(start))
    while (queue.isNotEmpty()) {
      val node = queue.removeFirst()
      pack.add(node)
      this[node]?.forEach {
        if (unprocessed.remove(it)) queue.add(it)
      }
    }
    result.add(pack)
  }
  return result
}
/**
 * Renders the graph to an image using Graphviz (`dot` must be on PATH).
 * Format is taken from the file extension (png, svg, pdf, ...).
 * If every edge has a reverse edge, the graph is drawn as undirected.
 * With [positions] (row, col) the nodes are pinned to those cells and `neato` is used for rendering.
 */
fun <T> Graph<T>.draw(
  file: java.io.File,
  layout: String = "dot",
  positions: Map<T, C>? = null,
  label: (T) -> String = { it.toString() },
): java.io.File {
  fun q(s: String) = "\"" + s.replace("\\", "\\\\").replace("\"", "\\\"") + "\""

  val nodes = topologicalSort((keys + values.flatten()).toSet())
  val order = nodes.withIndex().associate { (i, n) -> n to i }
  val undirected = all { (from, tos) -> tos.all { this[it]?.contains(from) == true } }

  val dot = buildString {
    appendLine(if (undirected) "graph G {" else "digraph G {")
    appendLine("  ordering=out;")
    appendLine("  node [shape=circle];")
    nodes.forEach { node ->
      val pos = positions?.get(node)?.let { (row, col) -> ", pos=\"$col,${-row}!\"" } ?: ""
      appendLine("  n${order[node]} [label=${q(label(node))}$pos];")
    }
    nodes.forEach { from ->
      val a = order.getValue(from)
      this@draw[from].orEmpty().map { order.getValue(it) }.sorted().forEach { b ->
        if (!undirected) appendLine("  n$a -> n$b;")
        else if (a <= b) appendLine("  n$a -- n$b;")
      }
    }
    appendLine("}")
  }

  file.absoluteFile.parentFile?.mkdirs()
  val engine = if (positions != null) "neato" else layout
  val process = ProcessBuilder(engine, "-T${file.extension.ifEmpty { "png" }}", "-o", file.absolutePath)
    .redirectErrorStream(true)
    .start()
  process.outputStream.bufferedWriter().use { it.write(dot) }
  val output = process.inputStream.bufferedReader().readText()
  check(process.waitFor() == 0) { "Graphviz failed: $output" }
  return file
}

/** Makes every edge bidirectional; nodes without edges are kept. */
fun <T> Graph<T>.undirected(): Graph<T> {
  val result = keys.associateWithTo(mutableMapOf<T, MutableSet<T>>()) { mutableSetOf() }
  forEach { [from, tos] ->
    tos.forEach { to ->
      result.getValue(from).add(to)
      result.getOrPut(to) { mutableSetOf() }.add(from)
    }
  }
  return result
}
