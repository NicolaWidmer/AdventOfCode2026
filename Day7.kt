import java.io.File
import kotlin.math.abs
import kotlin.math.roundToInt

var g: HashMap<String, MutableList<String>> = HashMap()

// Gaussian solver written by Gemini rest of the code by me
fun gauss(mat: Array<Array<Int>>, x: Array<Int>): Array<Int> {
    val rows = mat.size
    if (rows == 0) return emptyArray()
    val cols = mat[0].size
    val eps = 1e-9

    val a = Array(rows) { r ->
        DoubleArray(cols + 1) { c ->
            if (c < cols) mat[r][c].toDouble() else x[r].toDouble()
        }
    }

    val pivotRow = IntArray(cols) { -1 }
    var row = 0

    for (col in 0 until cols) {
        if (row >= rows) break

        var sel = row
        for (r in row + 1 until rows) {
            if (abs(a[r][col]) > abs(a[sel][col])) {
                sel = r
            }
        }
        if (abs(a[sel][col]) < eps) continue

        val tmp = a[row]
        a[row] = a[sel]
        a[sel] = tmp
        pivotRow[col] = row

        val pivot = a[row][col]
        for (j in col..cols) {
            a[row][j] /= pivot
        }

        for (r in 0 until rows) {
            if (r != row && abs(a[r][col]) > eps) {
                val factor = a[r][col]
                for (j in col..cols) {
                    a[r][j] -= factor * a[row][j]
                }
            }
        }
        row++
    }

    val ans = Array(cols) { 0 }
    for (col in 0 until cols) {
        if (pivotRow[col] != -1) {
            ans[col] = a[pivotRow[col]][cols].roundToInt()
        }
    }
    return ans
}


fun rec(name:String):Pair<Int, Int> {
    if(g[name] == null) {
        return Pair(0, 0)
    }

    var insts = g[name]!!

    if(insts[1].equals("between")){
        val p1 = rec(insts[2])
        val p2 = rec(insts[4])

        return Pair((p1.first + p2.first)/2, (p1.second + p2.second) /2)
    }
    else if(insts[1].equals("at")){
        val cords = insts[2].split(",")    
        
        return Pair(cords[0].toInt(), cords[1].toInt())
    }
    else{
        val p = rec(insts[3])
        val delta = insts[1].split(",")

        return Pair(p.first + delta[0].toInt(), p.second + delta[1].toInt())
    }


}

fun main() {
    val lines = File("Input/Day7.in")
        .readLines()


    for(line in lines) {
       val words = line.split(" ")

       val from = words[0]
       var rest:MutableList<String> = mutableListOf()
       for(i in 1 until words.size){
            rest.add(words[i])
       }

       g[from] = rest

    }

    println("ans1: ${rec("SHOVEL")}")

    val n = lines.size

    var ind = 0
    var nameToIndex: HashMap<String, Int> = HashMap()
    fun getIndex(name: String): Int = nameToIndex.getOrPut(name) { ind++ }

    for (line in lines) {
        val words = line.split(" ")
        getIndex(words[0])
        if (words[2] == "between") {
            getIndex(words[3])
            getIndex(words[5])
        } else if (words[2] != "at") {
            getIndex(words[4])
        }
    }

    var mat = Array(n) {
        Array(ind) {
            0
        }
    }

    var x = Array(n) { 0 }
    var y = Array(n) { 0 }

    for (l in 0 until n) {
        val line = lines[l]
        val words = line.split(" ")
        val i = getIndex(words[0])

        if(words[2].equals("between")){
            // x = (p1.x +p2.x)/2 -> 2x -  p1.x - p2.x = 0
            
            val p1 = getIndex(words[3])
            val p2 = getIndex(words[5])

            mat[l][i] = 2
            mat[l][p1] = -1
            mat[l][p2] = -1

        }
        else if(words[2].equals("at")){
            // x = cord

            val cords = words[3].split(",")
            
            mat[l][i] = 1

            x[l] = cords[0].toInt()
            y[l] = cords[1].toInt()
            
        }
        else{
            // x = p.x + dx -> x - p.x = dx

            val p = getIndex(words[4])
            val delta = words[2].split(",")

            mat[l][i] = 1
            mat[l][p] = -1

            x[l] = delta[0].toInt()
            y[l] = delta[1].toInt()

        }

    }

    val solvex = gauss(mat, x)
    val solvey = gauss(mat, y)


    println("ans2: (${solvex[getIndex("X")]},${solvey[getIndex("X")]})")   

}