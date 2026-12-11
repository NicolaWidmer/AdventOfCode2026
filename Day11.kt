import java.io.File
import java.util.TreeMap



class Interval(var min:Long,var max:Long,var count:Long){}

fun merge(intervals:MutableList<Interval>):MutableList<Interval>{
    val events = TreeMap<Long, Long>()
    for (interval in intervals) {
        events[interval.min] = (events[interval.min] ?: 0L) + interval.count
        events[interval.max + 1] = (events[interval.max + 1] ?: 0L) - interval.count
    }

    val res = mutableListOf<Interval>()
    var curCount = 0L
    var prevPos = Long.MIN_VALUE

    for ((pos, delta) in events) {
        if (curCount > 0L) {
            res.add(Interval(prevPos, pos - 1, curCount))
        }
        curCount += delta
        prevPos = pos
    }

    return res
}


fun apply(instr:List<String>,interval:Interval):List<Interval>{
    var inter = Interval(interval.min, interval.max, interval.count)
    var res = ArrayList<Interval>()


    if(instr.size > 5){
            val num = instr[8].toLong()
            if(instr[7] == "<"){
                if(num <= interval.min){
                    res.add(Interval(interval.min, interval.max, interval.count))
                    return res
                }
                else if(num <= interval.max){
                    res.add(Interval(num, interval.max, interval.count))
                    inter.max = num-1
                }
            }
            else{ // >
                if(num >= interval.max){
                    res.add(Interval(interval.min, interval.max, interval.count))
                    return res
                }
                else if(num >= interval.min){
                    res.add(Interval(interval.min, num, interval.count))
                    inter.min = num+1
                }            
            }
        }

    

    if(instr[2] == "acc"){
            val instrVal = instr[4].toLong()
            res.add(Interval(inter.min+instrVal, inter.max+instrVal, inter.count))
    }
    else{
            val instrVal = instr[2].toLong()
            res.add(Interval(instrVal-inter.max, instrVal-inter.min, inter.count))
    }

    return res
}


fun main() {
    val lines = File("Input/Day11.in")
        .readLines()

    var acc = 2026L

    for(line in lines) {
        val instr = line.split(" ")

        var doInstr = true

        if(instr.size > 5){
            val num = instr[8].toLong()
            if(instr[7] == "<"){
                doInstr = acc < num
            }
            else{
                doInstr = acc > num
            }
        }

        if(doInstr){
            if(instr[2] == "acc"){
                acc = acc + instr[4].toLong()
            }
            else{
                acc = instr[2].toLong() - acc
            }

        }
    }

    println("ans1: $acc")

    var curs = mutableListOf<Interval>()
    curs.add(Interval(Long.MIN_VALUE/2, Long.MAX_VALUE/2, 1))

    for(line in lines) {
        val instr = line.split(" ")
        var next = mutableListOf<Interval>()
        for(interval in curs){
            next.addAll(apply(instr, interval))
        }
        curs = merge(next)
    }

    for(interval in curs){
        if(interval.min<= 2026 && interval.max >= 2026){
            println("ans2: ${interval.count}")
        }
    }

    
}