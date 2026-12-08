import java.io.File

fun rec(seed:List<Char>, ind:Long):Char{
    if(ind < seed.size) return seed[ind.toInt()]

    var l = 0L
    var r = 1000000000L

    while(r-l > 1){
        val m = (l+r)/2
        val midVal = m*(m+1)/2 + seed.size
        
        if(ind < midVal){
            r = m
        }
        else{
            l = m
        }
    }

    val i = ind - (l*(l+1)/2 + seed.size)

    return rec(seed, 2*l - i)

}

fun main() {
    val lines = File("Input/Day8.in")
        .readLines()

    val seed = lines[0].split(": ")[1].toList()

    val start = lines[1].split(": ")[1].toInt()
    val len = lines[2].split(": ")[1].toInt()

    var cur = seed
    var round = 0

    while(cur.size < start+len){
        var next = ArrayList<Char>()
        for(i in 0 until cur.size){
            next.add(cur[i])
        }
        for(i in 0 until round+1){
            next.add(cur[2*round-i])
        }
        cur = next
        round++      
    }

    print("ans1: ")
    for(i in 0 until len){
        print(cur[start+i-1])
    }
    println()

    val delta = 100000000000000L

    print("ans2: ")
    for(i in 0 until len){
        print(rec(seed,start+i+delta-1))
    }
    println()

}