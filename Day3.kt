import java.io.File

fun main() {

    val lines = File("Input/Day3.in")
        .readLines()

    var ans1 = 0

    val n = lines.size
    val m = lines[0].length

    var count = 0

    for(i in 0 until n) {
        for(j in 0 until m) {
            if(lines[i][j] == '#') {
                count++
                for(k in j+1 until m) {
                    if(lines[i][k] == '#') {
                        val dist = k-j
                        if(i+dist < n && lines[i+dist][j] == '#' && lines[i+dist][k] == '#') {
                            ans1++
                        }
                    }
                }
            }
            
        }
    }

    println("count: $count")

    println("ans1: $ans1")

    var ans2 = ans1

    for(i in 0 until n) {
        for(j in 0 until m) {
            if(lines[i][j] == '#') {
                for(l in 0 until i){
                    for(k in j+1 until m) {
                        if(lines[l][k] == '#') {
                            val dx = k - j
                            val dy = i - l 
                            if(k + dy < m && l+dx < n && lines[l+dx][k+dy] == '#'
                            && j + dy < m && i+dx < n && lines[i+dx][j+dy] == '#') {
                                ans2++
                            }
                            
                        }
                }
            }
            }
            
        }
    }

    println("ans2: $ans2")



}