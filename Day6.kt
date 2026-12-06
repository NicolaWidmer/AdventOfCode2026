import java.io.File
import kotlin.math.sqrt
import kotlin.math.abs

fun l1(x1: Int, y1: Int, x2: Int, y2: Int): Int {
    return abs(x1 - x2) + abs(y1 - y2)
}

fun bfs(g: Array<MutableList<Int>>, start: Int, n: Int): Array<Int> {
    val dist = Array<Int>(n+1) { -1 }
    var last = mutableListOf(start)
    dist[start] = 0
    while(last.size > 0){
        val next: MutableList<Int> = mutableListOf()

        for( u in last){
            for(v in g[u]){
                if(dist[v] == -1){
                    next.add(v)
                    dist[v] = dist[u] + 1
                }
            }
        }

        last = next
    }
    return dist
}

fun swap(arr: Array<Int>, i: Int, j: Int) {
    val tmp = arr[i]
    arr[i] = arr[j]
    arr[j] = tmp
}

fun perms(arr: Array<Int>, l: Int, r: Int, res: MutableList<MutableList<Int>>) {
    if (l == r) {
        res.add(arr.toMutableList())
    } else {
        for (i in l..r) {
            swap(arr, l, i)
            perms(arr, l + 1, r, res)
            swap(arr, l, i)
        }
    }
}

fun main() {
    val lines = File("Input/Day6.in")
        .readLines()

    val n = 2*lines.size

    var g = Array<MutableList<Int>>(n+1) { mutableListOf() }


    for(line in lines) {
        val parts = line.split("-")
        val from = parts[0].toInt()
        val toParts = parts[1].split(",")
        for(toPart in toParts){
            val to = toPart.toInt() 
            g[from].add(to)
            g[to].add(from)
        }
    }

    var min = n
    var ans1 = 0

    for(i in 0 until n+1){
        if(g[i].size == 0) continue

        val dist = bfs(g, i, n)

        val minDist = dist.filter { it != -1 }.maxOrNull() ?: 0

           
        if(minDist < min){
            min = minDist
            ans1 = i
        }
        
    }

    println("ans1: $ans1")

    // Part 2

    val numberOfNodes = g.filter() { it.size > 0 }.size

    val gridSize = sqrt(numberOfNodes.toDouble()).toInt()

    println("gridSize: $gridSize")
    println("numberOfNodes: $numberOfNodes")

    val knownCords = Array<Pair<Int, Int>>(4) { Pair(0,0) }
    knownCords[1] = Pair(47,30)
    knownCords[2] = Pair(29,59)
    knownCords[3] = Pair(56,35)

    val target = 2026


    val corners: MutableList<Int> = mutableListOf()
    for(i in 0 until n+1){
        if(g[i].size == 2) corners.add(i)
    }

    val cornerDistSets = Array<Array<MutableSet<Int>>>(corners.size) {
        Array<MutableSet<Int>>(2*gridSize-1) { mutableSetOf() }
    }

    val permutations: MutableList<MutableList<Int>> = mutableListOf()
    perms(Array<Int>(corners.size) { it }, 0, corners.size - 1, permutations)

    for(d in 0 until corners.size){
        val dist = bfs(g, corners[d], n)
        for(i in 0 until n+1){
            if(dist[i] != -1) cornerDistSets[d][dist[i]].add(i)
        }
    }

    outer@ for(p in permutations){
        // p[0] has relative coordinates (0,0), 
        // p[1] has relative coordinates (0, girdSize - 1)
        // p[2] has relative coordinates (gridSize - 1, 0)
        // p[3] has relative coordinates (gridSize - 1, gridSize - 1)

        if(!cornerDistSets[p[0]][2*gridSize - 2].contains(corners[p[3]])) continue

        val cords = mutableMapOf<Int, Pair<Int, Int>>()


        for(x in 0 until gridSize){
            for(y in 0 until gridSize){
                val posCords = cornerDistSets[p[0]][l1(0, 0, x, y)].intersect(
                    cornerDistSets[p[1]][l1(0, gridSize - 1, x, y)].intersect(
                    cornerDistSets[p[2]][l1(gridSize - 1, 0, x, y)].intersect(
                    cornerDistSets[p[3]][l1(gridSize - 1, gridSize - 1, x, y)]
                    )))
                if(posCords.size != 1) continue@outer

                cords.put(posCords.first(), Pair(x, y))
            }
        }


        val rowOffset = knownCords[1].first - cords[1]!!.first
        for(i in 2 until 4){
            if(knownCords[i].first - cords[i]!!.first != rowOffset) continue@outer
        }
        val colOffset = knownCords[1].second - cords[1]!!.second
        for(i in 2 until 4){
            if(knownCords[i].second - cords[i]!!.second != colOffset) continue@outer
        }

        val ansrow = cords[target]!!.first + rowOffset
        val anscol = cords[target]!!.second + colOffset
        println("ans2: $ansrow,$anscol")

    }

    

}