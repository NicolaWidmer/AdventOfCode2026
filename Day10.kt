import java.io.File
import java.util.*

val inf = 1e9.toInt()

fun heuristic(state:List<Int>,dists:Array<Array<Int>>):Int{
    val m = dists[0].size
    var ans = 0
    for (pos in state) {
        ans = maxOf(ans, dists[pos / m][pos % m])
    }
    return ans
}

fun astar(lines:List<String>,dists:Array<Array<Int>>):Int{

    val n = lines.size
    val m = lines[0].length

    val start = mutableListOf<Int>()

    for(i in 0 until n){
        for(j in 0 until m){
            if(lines[i][j] == '@'){
                start.add(i * m + j)
            }
        }
    }

    val num_bots = start.size
    val dist = HashMap<List<Int>,Int>()
    dist[start] = 0

    val q = PriorityQueue<Pair<Int,Pair<Int,List<Int>>>>(
        compareBy { it.first }
    )
    q.add(Pair(heuristic(start,dists),Pair(0,start)))

    val dx = intArrayOf(0,0,1,-1)
    val dy = intArrayOf(1,-1,0,0)

    while(q.isNotEmpty()){
        val curr = q.poll()
        val currState = curr.second.second
        val currVal = curr.second.first
        val currDist = dist[currState]!!

        if(currVal != currDist){
            continue
        }

        var isDone = true

        for(pos in currState){
            val currI = pos / m
            val currJ = pos % m
            if(lines[currI][currJ] != 'S'){
                isDone = false
                break
            }
        }

        if(isDone) return currDist

        for(k in 0 until 4){
            val nextState = ArrayList<Int>(num_bots)
            for(rNum in 0 until num_bots){
                val pos = currState[rNum]
                val currI = pos / m
                val currJ = pos % m
                val ni = currI + dx[k]
                val nj = currJ + dy[k]
                if(lines[ni][nj] == '#'){
                    nextState.add(pos)
                }
                else{
                    nextState.add(ni * m + nj)
                }
            }
            if(dist[nextState] == null || dist[nextState]!! > currDist + 1){
                dist[nextState] = currDist + 1
                q.add(Pair(currDist + 1 + heuristic(nextState,dists),Pair(currDist + 1,nextState)))
            }
        }
    }


    return -1

}

fun bfs(i:Int,j:Int,lines:List<String>,dist:Array<Array<Int>>):Int{

    val q = LinkedList<Pair<Int,Int>>()
    q.add(Pair(i,j))
    
    dist[i][j] = 0

    var ans = -1

    while(q.isNotEmpty()){
        val curr = q.poll()
        val currI = curr.first
        val currJ = curr.second
        val currDist = dist[currI][currJ]

        if(lines[currI][currJ] == '@'){
            ans = currDist
        }

        val dx = intArrayOf(0,0,1,-1)
        val dy = intArrayOf(1,-1,0,0)

        for(k in 0 until 4){
            val ni = currI + dx[k]
            val nj = currJ + dy[k]
            if(lines[ni][nj] != '#' && dist[ni][nj] == inf){
                dist[ni][nj] = currDist + 1
                q.add(Pair(ni,nj))
            }
        }
    }

    return ans

}

fun main() {
    val regions = File("Input/Day10.in")
        .readText().split("\n\n") 

    var ans1 = 1L

    var ans2 = 1L

    for(region in regions){
        val lines = region.lines()
        var cur = 0
        val dist = Array(lines.size){
        Array(lines[0].length){
            inf
        }
    }
        for(i in 0 until lines.size) {
            val n = lines[i].length
            for(j in 0 until n)if(lines[i][j] == 'S'){
    

                cur += bfs(i,j,lines,dist)
            }
        }

        ans1 *= cur

        ans2 *= astar(lines,dist)
    }

    println("ans1: $ans1")

    println("ans2: $ans2")
    
}