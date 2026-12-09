import java.io.File

enum class State{
    UNKNOWN,OPEN,CLOSED
}

fun loopLen(fromI:Int,fromJ:Int,i:Int,j:Int,count:Int,grid:Array<Array<Char>>,vis:Array<Array<Int>>):Int{
    
    if(vis[i][j] == 0) return count
    if(vis[i][j] == 1) return -1
    
    if(fromI != -2)
        vis[i][j] = 1
    else    
        vis[i][j] = 0

    if(grid[i][j] == 'L'){
        if(fromI == i-1){
            return loopLen(i,j,i,j+1,count+1,grid,vis)
        }
        else{
            return loopLen(i,j,i-1,j,count+1,grid,vis)
        }
    }
    else if(grid[i][j] == 'J'){
        if(fromI == i-1){
            return loopLen(i,j,i,j-1,count+1,grid,vis)
        }
        else{
            return loopLen(i,j,i-1,j,count+1,grid,vis)
        }
    }
    else if(grid[i][j] == '7'){
        if(fromI == i+1){
            return loopLen(i,j,i,j-1,count+1,grid,vis)
        }
        else{
            return loopLen(i,j,i+1,j,count+1,grid,vis)
        }
    }
    else if(grid[i][j] == 'F'){
        if(fromI == i+1){
            return loopLen(i,j,i,j+1,count+1,grid,vis)
        }
        else{
            return loopLen(i,j,i+1,j,count+1,grid,vis)
        }
    }
    else if(grid[i][j] == '|'){
        if(fromI == i-1){
            return loopLen(i,j,i+1,j,count+1,grid,vis)
        }
        else{
            return loopLen(i,j,i-1,j,count+1,grid,vis)
        }
    }
    else if(grid[i][j] == '-'){
        if(fromJ == j-1){
            return loopLen(i,j,i,j+1,count+1,grid,vis)
        }
        else{
            return loopLen(i,j,i,j-1,count+1,grid,vis)
        }
    }

    return -1
}

fun isFeasible(grid:Array<Array<Char>>):Boolean{
    val n = grid.size
    val m = grid[0].size

    var targetLoopLen = n*m
    for(i in 0 until n){
        for(j in 0 until m){
            if(grid[i][j] == '#'){
                targetLoopLen--
            }
        }
    }

    var vis = Array<Array<Int>>(n){ Array<Int>(m){-1} }

    for(i in 0 until n){
        for(j in 0 until m)if(vis[i][j] == -1 && grid[i][j] != '#'){

            val loopLength = loopLen(-2,-2,i,j,0,grid,vis)
            vis[i][j] = 1
            //println("i: $i j: $j")
            //println("loopLength: $loopLength targetLoopLen: $targetLoopLen")
            
            if(loopLength != -1 && loopLength != targetLoopLen){
                    return false
            }
        }
    }

    return true
}

fun getStateUp(i:Int,j:Int,n:Int,m:Int,grid:Array<Array<Char>>):State{
    if(i == 0) return State.CLOSED

    val chr = grid[i-1][j]

    if(chr == '.') return State.UNKNOWN
    if(chr == '#' || chr == 'J'
    || chr == 'L' || chr == '-') return State.CLOSED

    return State.OPEN
}

fun getStateDown(i:Int,j:Int,n:Int,m:Int,grid:Array<Array<Char>>):State{
    if(i == n-1) return State.CLOSED

    val chr = grid[i+1][j]

    if(chr == '.') return State.UNKNOWN
    if(chr == '#' || chr == 'F'
    || chr == '7' || chr == '-') return State.CLOSED

    return State.OPEN
}

fun getStateLeft(i:Int,j:Int,n:Int,m:Int,grid:Array<Array<Char>>):State{
    if(j == 0) return State.CLOSED

    val chr = grid[i][j-1]

    if(chr == '.') return State.UNKNOWN
    if(chr == '#' || chr == 'J'
    || chr == '7' || chr == '|') return State.CLOSED

    return State.OPEN
}

fun getStateRight(i:Int,j:Int,n:Int,m:Int,grid:Array<Array<Char>>):State{
    if(j == m-1) return State.CLOSED

    val chr = grid[i][j+1]

    if(chr == '.') return State.UNKNOWN
    if(chr == '#' || chr == 'L'
    || chr == 'F' || chr == '|') return State.CLOSED

    return State.OPEN
}

fun charVal(chr:Char):Int{
    when(chr){
        '|' -> return 2
        '-' -> return 3
        'F' -> return 5
        '7' -> return 7
        'L' -> return 11
        'J' -> return 13
        else -> return 0
    }
}

fun restoreGrid(n:Int,m:Int,grid:Array<Array<Char>>,oldGrid:Array<Array<Char>>){
    for(i in 0 until n){
        for(j in 0 until m){
            grid[i][j] = oldGrid[i][j]
        }
    }
}

fun backtrack(n:Int,m:Int,grid:Array<Array<Char>>):Boolean{

    val oldGrid = Array<Array<Char>>(n){ Array<Char>(m){'.'} }
    for(i in 0 until n){
        for(j in 0 until m){
            oldGrid[i][j] = grid[i][j]
        }
    }

    //printGrid(n,m,grid)

    if(!fillGrid(n,m,grid)){
        //println("not fillable")
        restoreGrid(n,m,grid,oldGrid)
        return false
    }
    //println("filled forced parts")
    //printGrid(n,m,grid)
    if(!isFeasible(grid)){
        //println("not feasible")
        restoreGrid(n,m,grid,oldGrid)
        return false
    }

    var i = -1
    var j = -1
    for(ii in 0 until n){
            for(jj in 0 until m){
                if(grid[ii][jj] == '.'){
                    i = ii
                    j = jj
                }
        }
    }

    if(i == -1) return true

    val down = getStateDown(i,j,n,m,grid)
    val right = getStateRight(i,j,n,m,grid)

    // openCount < 2 closedCount < 2 sum at least 2 by choice of i and j -> cases 1 open 1 closed always down and right

    if(down == State.OPEN && right == State.CLOSED){
        //println("trying to fill $i $j with |")

        grid[i][j] = '|'
        if(backtrack(n,m,grid)) return true
        //println("trying to fill $i $j with 7")
        grid[i][j] = '7'
        if(backtrack(n,m,grid)) return true
        grid[i][j] = '.'
    }
    if(down == State.CLOSED && right == State.OPEN){
        //println("trying to fill $i $j with L")
        grid[i][j] = 'L'
        if(backtrack(n,m,grid)) return true
        //println("trying to fill $i $j with -")
        grid[i][j] = '-'
        if(backtrack(n,m,grid)) return true
        grid[i][j] = '.'
    }

    restoreGrid(n,m,grid,oldGrid)
    
    return false
}

fun fillGrid(n:Int,m:Int,grid:Array<Array<Char>>):Boolean{

    var hasChanged = true

    while(hasChanged){
        hasChanged = false

        for(i in 0 until n){
            for(j in 0 until m){
                if(grid[i][j] == '.'){
                    val up = getStateUp(i,j,n,m,grid)
                    val down = getStateDown(i,j,n,m,grid)
                    val left = getStateLeft(i,j,n,m,grid)
                    val right = getStateRight(i,j,n,m,grid)

                    var openCount = 0
                    var closedCount = 0

                    if(up == State.OPEN) openCount++ 
                    if(down == State.OPEN) openCount++ 
                    if(left == State.OPEN) openCount++ 
                    if(right == State.OPEN) openCount++ 

                    if(up == State.CLOSED) closedCount++
                    if(down == State.CLOSED) closedCount++
                    if(left == State.CLOSED) closedCount++
                    if(right == State.CLOSED) closedCount++

                    if(openCount > 2 || closedCount > 2){
                        return false
                    }

                    if(openCount == 2) {
                        hasChanged = true
                        if(up == State.OPEN && down == State.OPEN) grid[i][j] = '|'
                        if(left == State.OPEN && right == State.OPEN) grid[i][j] = '-'
                        if(up == State.OPEN && left == State.OPEN) grid[i][j] = 'J'
                        if(up == State.OPEN && right == State.OPEN) grid[i][j] = 'L'
                        if(down == State.OPEN && left == State.OPEN) grid[i][j] = '7'
                        if(down == State.OPEN && right == State.OPEN) grid[i][j] = 'F'
                    }
                    else if(closedCount == 2) {
                        hasChanged = true
                        if(up == State.CLOSED && down == State.CLOSED) grid[i][j] = '-'
                        if(left == State.CLOSED && right == State.CLOSED) grid[i][j] = '|'
                        if(up == State.CLOSED && left == State.CLOSED) grid[i][j] = 'F'
                        if(up == State.CLOSED && right == State.CLOSED) grid[i][j] = '7'
                        if(down == State.CLOSED && left == State.CLOSED) grid[i][j] = 'L'
                        if(down == State.CLOSED && right == State.CLOSED) grid[i][j] = 'J'
                    }

                }
            }
        }
    }

    return true
}

fun calcTime(n:Int,m:Int,grid:Array<Array<Char>>):Long{
    var ans = 0L

    for(i in 0 until n){
        for(j in 0 until m){
            ans += charVal(grid[i][j])*(1+i+1000L*j)
        }
    }
    return ans
}

fun printGrid(n:Int,m:Int,grid:Array<Array<Char>>) {
    for(i in 0 until n){
        for(j in 0 until m){
            print(grid[i][j])
        }
        println()
    }
}

fun main() {
    val lines = File("Input/Day9.in")
        .readLines()

    val n = lines.size
    val m = lines[0].length

    var grid = Array<Array<Char>>(n){ Array<Char>(m){'.'} }


    for(i in 0 until n){
        for(j in 0 until m){
            grid[i][j] = lines[i][j]
        }
    }

    fillGrid(n,m,grid)
    //printGrid(n,m,grid)

    println("ans1: ${calcTime(n,m,grid)}")

    backtrack(n,m,grid)
    //printGrid(n,m,grid)

    println("ans2: ${calcTime(n,m,grid)}")
}