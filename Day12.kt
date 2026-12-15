import java.io.File
import java.util.*

val INF = Long.MAX_VALUE / 4

data class State(val dist: Long, val i: Int, val j: Int, val k: Int)

fun cords(dir:Int,n:Int):Pair<Int,Int>{
    // 0 is W, 1 is S, 2 is E, 3 is N
    if(dir == 0) return Pair(n/2,0)
    if(dir == 2) return Pair(n/2,n-1)
    if(dir == 1) return Pair(n-1,n/2)
    if(dir == 3) return Pair(0,n/2)
    return null
}

fun bfs(room:List<String>,from:Int,to:Int):Long{

    val n = room.size
    var dist = Array(n){
        LongArray(n){-1L}
    }
    val (toI,toJ) = cords(to,n)
    val (fromI,fromJ) = cords(from,n)
    
    val q = ArrayDeque<Pair<Int,Int>>()

    q.add(Pair(fromI,fromJ))
    dist[fromI][fromJ] = 0L
    while(q.isNotEmpty()){
        val (i,j) = q.removeFirst()
        if(i == toI && j == toJ) return dist[i][j]

        val dI = intArrayOf(0,1,0,-1)
        val dJ = intArrayOf(1,0,-1,0)
        
        for(k in 0..3){
            val ni = i + dI[k]
            val nj = j + dJ[k]
            if(ni < 0 || nj < 0 || ni >= n || nj >= n) continue
            //println("$ni $nj $n ${room[ni]}")
            if(room[ni][nj] != '#' && dist[ni][nj] == -1L){
                dist[ni][nj] = dist[i][j] + 1L
                q.add(Pair(ni,nj))
            }
        }   
    }
    return INF
    
}


fun rec(depth:Int,cha:Char,from:Int,to:Int,dp:Array<Array<Array<HashMap<Char,Long>>>>,charToMund:HashMap<Char,List<String>>,charToRec:HashMap<Char,List<String>>): Long{
    // 0 is W, 1 is S, 2 is E, 3 is N

    if(dp[depth][from][to].containsKey(cha)) return dp[depth][from][to][cha]!!

    val n = charToRec[cha]!!.size

    var ans = INF
    if(depth == 9) ans = bfs(charToMund[cha]!!,from,to)
    else{
        val (toI,toJ) = cords(to,n)
        val (fromI,fromJ) = cords(from,n)
        val room = charToRec[cha]!!

        val dists = Array(n){
            Array(n){
                LongArray(4){
                    INF
                }
            }
        }

        val q = PriorityQueue<State>(compareBy { it.dist })

        for(i in 0 until 4){
            if(i == from) continue
            val dist = rec(depth+1,room[fromI][fromJ],from,i,dp,charToMund,charToRec)
            
            dists[fromI][fromJ][i] = dist
            q.add(State(dist,fromI,fromJ,i))
            
        }
        dists[fromI][fromJ][from] = 0L

        
        while(q.isNotEmpty()){
            val (dist, i, j, k) = q.poll()
            if(dist > dists[i][j][k]) continue
            if(i == toI && j == toJ && k == to){
                ans = dist
                break
            } 

            var ni = -1
            var nj = -1
            if(k == 0){
                ni = i
                nj = j-1
            }
            else if(k == 1){
                ni = i+1
                nj = j
            }
            else if(k == 2){
                ni = i
                nj = j+1
            }
            else if(k == 3){
                ni = i-1
                nj = j
            }

            if(ni < 0 || ni >= n || nj < 0 || nj >= n) continue

            val enter = (k + 2) % 4
            for (nextOut in 0..3) {
                if (nextOut == enter) continue
                val step = rec(depth + 1, room[ni][nj], enter, nextOut, dp, charToMund, charToRec)
                val nextDist = dist + 1L + step
                if (nextDist < dists[ni][nj][nextOut]) {
                    dists[ni][nj][nextOut] = nextDist
                    q.add(State(nextDist, ni, nj, nextOut))
                }
            }
            
        }

        
    }

    dp[depth][from][to][cha] = ans

    return ans
}

fun main() {
    val lines = File("Input/Day12.in").readText()

    val rooms = lines.split("Room ")

    val charToMund = HashMap<Char, List<String>>()
    val charToRec = HashMap<Char, List<String>>()

    var chars = mutableListOf<Char>()


    for(i in 1 until rooms.size) {
        val room = rooms[i]
        val cha = room[1]

        val split = room.split("\n\n")

        charToRec[cha] = split[1].lines()
        charToMund[cha] = split[2].lines()
        chars.add(cha)
        
    }
    var dp :Array<Array<Array<HashMap<Char,Long>>>> = Array(10){
        Array(4){
            Array(4){
                HashMap<Char,Long>()
            }
        }
    }

    println("ans1: ${rec(0,'T',0,2,dp,charToMund,charToRec)}")
}