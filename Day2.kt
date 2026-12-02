import java.io.File

fun main() {

    val line = File("Input/Day2.in")
        .readLines()[0]

    var pattern = "roygbv"
    var occs = Array(6) {0}
    var ind = 0


    var ans1 = 0

    for(i in 0 until line.length) {
        var cur = line[i]
        for(j in 0 until pattern.length) {
            if(cur == pattern[j]) {
                
                if (j > ind){
                    ans1 += j - ind 
                }
                else{
                    ans1 += 6 - (ind - j)
                }

                occs[j]++
        
                ind = j
            }
        }
    }
        
    
    var ans2 = line.length * 6 - 5
    for(i in 1 until occs.size) {
        if(occs[i] != 0){
            ans2 = ans2 + i - 1 
            break
        }
    }

    println("ans1: $ans1")
    println("ans2: $ans2")

}