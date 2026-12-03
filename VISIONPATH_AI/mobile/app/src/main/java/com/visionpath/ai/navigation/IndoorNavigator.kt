package com.visionpath.ai.navigation

import org.json.JSONObject
import java.util.PriorityQueue
import kotlin.math.abs
import kotlin.math.atan2
import kotlin.math.hypot

data class IndoorNode(val id: String, val x: Double, val y: Double)

/** One spoken instruction, e.g. "Turn left, then walk forward 12 meters". */
data class IndoorStep(val text: String, val distanceM: Double, val turn: Turn)

enum class Turn { NONE, LEFT, RIGHT, AROUND }

/**
 * Indoor map = graph of named points (entrance, junctions, rooms) with coordinates in meters.
 * Same JSON format as the web dashboard: {"nodes":[{"id","x","y"}], "edges":[["a","b"]]}.
 */
class IndoorMap(val nodes: Map<String, IndoorNode>, private val neighbours: Map<String, List<String>>) {

    fun shortestPath(startId: String, goalId: String): List<IndoorNode>? {
        val start = nodes[startId] ?: return null
        val goal = nodes[goalId] ?: return null
        val best = HashMap<String, Double>().apply { put(startId, 0.0) }
        val cameFrom = HashMap<String, String>()
        val open = PriorityQueue<Pair<String, Double>>(compareBy { it.second })
        open.add(startId to dist(start, goal))

        while (open.isNotEmpty()) {
            val (id, _) = open.poll()!!
            if (id == goalId) {
                val path = ArrayList<IndoorNode>()
                var cur: String? = goalId
                while (cur != null) { path.add(nodes.getValue(cur)); cur = cameFrom[cur] }
                return path.reversed()
            }
            for (n in neighbours[id].orEmpty()) {
                val g = best.getValue(id) + dist(nodes.getValue(id), nodes.getValue(n))
                if (g < (best[n] ?: Double.MAX_VALUE)) {
                    best[n] = g
                    cameFrom[n] = id
                    open.add(n to g + dist(nodes.getValue(n), goal))
                }
            }
        }
        return null
    }

    private fun dist(a: IndoorNode, b: IndoorNode) = hypot(a.x - b.x, a.y - b.y)

    companion object {
        fun fromJson(json: JSONObject): IndoorMap {
            val nodes = LinkedHashMap<String, IndoorNode>()
            val arr = json.getJSONArray("nodes")
            for (i in 0 until arr.length()) {
                val o = arr.getJSONObject(i)
                nodes[o.getString("id")] = IndoorNode(o.getString("id"), o.getDouble("x"), o.getDouble("y"))
            }
            val adj = HashMap<String, MutableList<String>>()
            val edges = json.getJSONArray("edges")
            for (i in 0 until edges.length()) {
                val e = edges.getJSONArray(i)
                val a = e.getString(0)
                val b = e.getString(1)
                adj.getOrPut(a) { ArrayList() }.add(b)
                adj.getOrPut(b) { ArrayList() }.add(a)
            }
            return IndoorMap(nodes, adj)
        }

        /** Turns a path into spoken steps; straight-ahead segments are merged. */
        fun instructions(path: List<IndoorNode>): List<IndoorStep> {
            if (path.size < 2) return emptyList()
            data class Seg(val dx: Double, val dy: Double, val len: Double)
            val segs = path.zipWithNext { a, b -> Seg(b.x - a.x, b.y - a.y, hypot(b.x - a.x, b.y - a.y)) }

            val steps = ArrayList<IndoorStep>()
            var turn = Turn.NONE
            var length = segs[0].len
            for (i in 1 until segs.size) {
                val p = segs[i - 1]
                val c = segs[i]
                // x = east, y = north. Positive cross product = counter-clockwise = left.
                val cross = p.dx * c.dy - p.dy * c.dx
                val dot = p.dx * c.dx + p.dy * c.dy
                val angle = Math.toDegrees(atan2(cross, dot))
                if (abs(angle) < 30) {
                    length += c.len
                } else {
                    steps.add(makeStep(turn, length))
                    turn = when {
                        abs(angle) > 150 -> Turn.AROUND
                        angle > 0 -> Turn.LEFT
                        else -> Turn.RIGHT
                    }
                    length = c.len
                }
            }
            steps.add(makeStep(turn, length))
            return steps
        }

        private fun makeStep(turn: Turn, meters: Double): IndoorStep {
            val walk = "walk forward ${Math.round(meters)} meters"
            val text = when (turn) {
                Turn.NONE -> walk.replaceFirstChar { it.uppercase() }
                Turn.LEFT -> "Turn left, then $walk"
                Turn.RIGHT -> "Turn right, then $walk"
                Turn.AROUND -> "Turn around, then $walk"
            }
            return IndoorStep(text, meters, turn)
        }
    }
}
