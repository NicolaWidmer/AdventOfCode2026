import java.io.File

fun solve(line:String):Int {
    for(l in 1 until line.length+1) {
        
        var is_valid = true
        var cur = line.toCharArray()

        for(j in 0 until line.length) {
            if(cur[j] == '?') {
                continue
            }
            
            if(cur[j] != cur[j%l] && cur[j%l] != '?') {
                is_valid = false
                break
            }

            cur[j%l] = cur[j] 
        }
        if (is_valid) {
            return l
        }
    }
    return 0
}
fun main() {
    val lines = File("Input/Day4.in")
        .readLines()

    var ans1 = 0

    for(line in lines) {
        ans1 += solve(line) 
    }
    
    println("ans1: $ans1")

    var cur = ""
    for(line in lines) {
        cur += line 
    }

    println("ans2: ${solve(cur)}")
}