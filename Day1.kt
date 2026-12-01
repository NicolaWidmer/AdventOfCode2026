import java.io.File

fun main() {
    val lines = File("Input/Day1.in")
        .readLines()

    val occs = Array<Int>(1000) { 0 }

    for(line in lines) {
        val num = line.toInt()
        occs[num]++
    }

    val indsAndOccs = mutableListOf<Pair<Int, Int>>()

    for(i in 0 until occs.size) {
        if(occs[i] > 0){
            indsAndOccs.add(Pair(i, occs[i]))
        }
    }

    indsAndOccs.sortByDescending { it.second }

    println("ans1: ${indsAndOccs[0].first * indsAndOccs[1].first * indsAndOccs[2].first}")

    val n = indsAndOccs.size


    println("ans2: ${indsAndOccs[n-1].first * indsAndOccs[n-2].first * indsAndOccs[n-3].first}")
}