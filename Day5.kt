import java.io.File

var numbers = mutableSetOf<Int>()
var vis = mutableSetOf<Int>()

fun applyInst(inst:String, cur:Int):Int {
    if(inst == "[bksp]"){
        return cur/10
    }
    else if(inst == "[oct]"){
        var ans = 0
        var temp = cur

        var pow = 1
        while(temp > 0){
            ans += (temp%8)*pow
            temp /= 8
            pow *= 10
        }
        return ans
    }
    else if(inst[1] == '/'){
        return cur/inst[2].digitToInt()
    }
    else if(inst[1] == '*'){
        return cur*inst[2].digitToInt()
    }
    else if(inst.length == 3){
        return cur*10 + inst[1].digitToInt()
    }
    else{
        val from = inst[1].digitToInt()
        val to = inst[4].digitToInt()

        if(from == 0 && cur == 0){
            return to
        }

        var ans = 0
        var temp = cur

        var pow = 1
        while(temp > 0){
            val dig = temp%10
            if(dig == from){
                ans += to*pow
            }
            else{
                ans += dig*pow
            }
            temp /= 10
            pow *= 10
        }
        return ans
    } 
}

fun dfs1(cur:Int, step:Int, insts:List<String>){
    numbers.add(cur)

    if(step == 3){
        return
    }

    for(inst in insts){
        dfs1(applyInst(inst, cur),step+1,insts)
    }
}

fun dfs2(cur:Int, insts:List<String>){
    if(cur>9999) return
    if(vis.contains(cur)) return
    
    vis.add(cur)
    for(inst in insts){
        dfs2(applyInst(inst, cur),insts)
    }
}

fun main() {
    val line = File("Input/Day5.in")
        .readLines()[0]


    val insts =line.split(' ')

    dfs1(0,0,insts)
    var ans1 = 0
    for(i in numbers){
        ans1 += i
    }
    println("ans1: $ans1")

    dfs2(0,insts)
    var ans2 = 0
    for(i in vis){
        ans2 += i
    }
    println("ans2: $ans2")
    
}