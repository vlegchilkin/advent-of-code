package org.vlegchilkin.aoc.year2026

import com.microsoft.z3.*
import org.vlegchilkin.aoc.*


/**
 * 2026/7: Lava Flows
 */
class Year2026Day7(input: String) : Solution {
  @JvmInline
  value class Name(val value: String) {
    override fun toString() = value
  }

  sealed interface Rule {
    val name: Name

    data class At(override val name: Name, val pos: C) : Rule
    data class Offset(override val name: Name, val delta: C, val from: Name) : Rule
    data class Between(override val name: Name, val a: Name, val b: Name) : Rule
  }

  private val rules: List<Rule> = input.toList { line ->
    val [rawName, rest] = line.split(" is ", limit = 2)
    val name = Name(rawName)
    when {
      rest.startsWith("at ") -> {
        Rule.At(name, rest.removePrefix("at ").toC())
      }
      rest.startsWith("between ") -> rest.removePrefix("between ").split(" and ").let { [a, b] ->
        Rule.Between(name, Name(a), Name(b))
      }
      else -> rest.split(" from ").let { [delta, from] ->
        Rule.Offset(name, delta.toC(), Name(from))
      }
    }
  }

  private fun String.toC(): C = split(",").let { [x, y] -> x.toInt() to y.toInt() }

  override fun partA(): Any {
    val seen = rules.filterIsInstance<Rule.At>().associate { it.name to it.pos }.toMutableMap()
    val shovel = Name("SHOVEL")
    while (shovel !in seen) {
      val before = seen.size
      for (rule in rules) {
        val n = seen[rule.name]
        when (rule) {
          is Rule.At -> {}
          is Rule.Offset -> {
            val f = seen[rule.from]
            when {
              n == null && f != null -> seen[rule.name] = f + rule.delta
              n != null && f == null -> seen[rule.from] = n - rule.delta
            }
          }
          is Rule.Between -> {
            val a = seen[rule.a]
            val b = seen[rule.b]
            when {
              n == null && a != null && b != null -> seen[rule.name] = (a + b) / 2
              n != null && a != null && b == null -> seen[rule.b] = n * 2 - a
              n != null && a == null && b != null -> seen[rule.a] = n * 2 - b
            }
          }
        }
      }
      check(seen.size > before) { "stuck: $shovel can't be reached" }
    }
    val [x,y] = seen.getValue(shovel)
    return "$x,$y"
  }

  override fun partB(): Any = Context().use { ctx ->
    // one real variable pair per location; reals, because a midpoint can be a half (e.g. JBWC)
    val vars = mutableMapOf<Name, Pair<RealExpr, RealExpr>>()
    fun v(name: Name) = vars.getOrPut(name) { ctx.mkRealConst("${name}_x") to ctx.mkRealConst("${name}_y") }
    fun num(value: Int) = ctx.mkReal(value)

    val solver = ctx.mkSolver()
    rules.forEach { rule ->
      val [x, y] = v(rule.name)
      when (rule) {
        is Rule.At -> {
          solver.add(ctx.mkEq(x, num(rule.pos.first)), ctx.mkEq(y, num(rule.pos.second)))
        }
        is Rule.Offset -> {
          val [fx, fy] = v(rule.from)
          solver.add(
            ctx.mkEq(x, ctx.mkAdd(fx, num(rule.delta.first))),
            ctx.mkEq(y, ctx.mkAdd(fy, num(rule.delta.second))),
          )
        }
        is Rule.Between -> {
          val [ax, ay] = v(rule.a)
          val [bx, by] = v(rule.b)
          solver.add(
            ctx.mkEq(ctx.mkMul(num(2), x), ctx.mkAdd(ax, bx)),
            ctx.mkEq(ctx.mkMul(num(2), y), ctx.mkAdd(ay, by)),
          )
        }
      }
    }

    check(solver.check() == Status.SATISFIABLE) { "rules contradict each other" }
    val [tx, ty] = v(Name("X"))
    val rx = solver.model.eval(tx, false)
    val ry = solver.model.eval(ty, false)

    // the rules must pin X down: no other position may satisfy them
    solver.add(ctx.mkOr(ctx.mkNot(ctx.mkEq(tx, rx)), ctx.mkNot(ctx.mkEq(ty, ry))))
    check(solver.check() == Status.UNSATISFIABLE) { "X is not uniquely determined" }

    "$rx,$ry"
  }

  companion object : Test(2026, 7, { Year2026Day7(it) })
}
