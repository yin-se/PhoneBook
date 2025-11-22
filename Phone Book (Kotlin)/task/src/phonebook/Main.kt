package phonebook

import java.io.File
import kotlin.math.floor
import kotlin.math.sqrt

fun main() {
    val directory = File("/Users/yinwang/Programming/HyperSkill/All-Projects/PhoneBookFiles/directory.txt").readLines()
    val target = File("/Users/yinwang/Programming/HyperSkill/All-Projects/PhoneBookFiles/find.txt").readLines()

    // Map：name -> number
    val directoryMap = directory.associate { line ->
        val number = line.substringBefore(" ")
        val name = line.substringAfter(" ")
        name to number
    }

    val dirForLinear = directoryMap
    val dirForBubble = directoryMap
    val dirForQuick = directoryMap

    val linearSearchTime = linearSearch(dirForLinear, target)
    println()

    combineBubbleSortAndJumpSearch(dirForBubble, target, linearSearchTime)
    println()

    combineQuickSortAndBinarySearch(dirForQuick, target)

    hashTableSearch(directory, target)
}

/* ======================== 1. 线性搜索 ======================== */

fun linearSearch(directoryMap: Map<String, String>, target: List<String>): Long {
    val startTime = System.currentTimeMillis()
    println("Start searching (linear search)...")

    var numberOfFound = 0
    for (i in target) {
        for (j in directoryMap.keys) {
            if (i == j) numberOfFound++
        }
    }

    val timeSpent = System.currentTimeMillis() - startTime
    val minutes = timeSpent / 60000
    val seconds = (timeSpent / 1000) % 60
    val milliseconds = timeSpent % 1000
    println(
        "Found $numberOfFound/${target.size} entries. " +
                "Time taken: ${minutes} min. ${seconds} sec. ${milliseconds} ms."
    )
    return timeSpent
}

/* ======================== 2. 冒泡 + 跳跃搜索 ======================== */

fun swap(lst: MutableList<Pair<String, String>>, i: Int, j: Int) {
    val temp = lst[i]
    lst[i] = lst[j]
    lst[j] = temp
}

/**
 * 带时间上限的冒泡排序。
 * @return Pair(实际耗时ms, 是否因为超时被STOPPED)
 */
fun bubbleSortWithLimit(
    lst: MutableList<Pair<String, String>>,
    timeLimitMs: Long
): Pair<Long, Boolean> {
    val startTime = System.currentTimeMillis()
    val n = lst.size
    var swapped: Boolean
    var pass = 0
    var stopped = false

    if (n <= 1) {
        val cost = System.currentTimeMillis() - startTime
        return cost to false
    }

    do {
        swapped = false
        // 每一轮可以少比较一个尾部元素
        for (i in 1 until (n - pass)) {
            if (lst[i - 1].first > lst[i].first) {
                swap(lst, i - 1, i)
                swapped = true
            }
        }
        pass++

        val now = System.currentTimeMillis()
        if (now - startTime > timeLimitMs) {
            stopped = true
            break
        }
    } while (swapped)

    val timeSpent = System.currentTimeMillis() - startTime
    return timeSpent to stopped
}

fun jumpSearch(lst: MutableList<Pair<String, String>>, value: String): String? {
    if (lst.isEmpty()) return null

    // 单元素特殊处理，避免 step = 0 的问题
    if (lst.size == 1) {
        return if (lst[0].first == value) lst[0].second else null
    }

    var currIndex = 0
    var prevIndex = 0
    val lastIndex = lst.size - 1
    val step = floor(sqrt(lastIndex.toDouble())).toInt()

    // 向前跳块
    while (lst[currIndex].first < value) {    // 升序：<
        if (currIndex == lastIndex) return null
        prevIndex = currIndex
        currIndex = minOf(currIndex + step, lastIndex)
    }

    // 在块内倒着线性搜索
    while (lst[currIndex].first > value) {    // 升序：>
        currIndex -= 1
        if (currIndex <= prevIndex) return null
    }

    return if (lst[currIndex].first == value) lst[currIndex].second else null
}

fun combineBubbleSortAndJumpSearch(
    directoryMap: Map<String, String>,
    target: List<String>,
    linearSearchTime: Long
) {
    println("Start searching (bubble sort + jump search)...")

    val directoryLst = directoryMap.toList().toMutableList()

    // 冒泡排序 + 时间上限（例如线性搜索时间的 10 倍）
    val timeLimitMs = linearSearchTime * 10
    val (bubbleSortTimeSpent, stopped) = bubbleSortWithLimit(directoryLst, timeLimitMs)

    val bubbleSortMinutes = bubbleSortTimeSpent / 60000
    val bubbleSortSeconds = (bubbleSortTimeSpent / 1000) % 60
    val bubbleSortMilliseconds = bubbleSortTimeSpent % 1000

    // 搜索阶段
    val searchStartTime = System.currentTimeMillis()
    var count = 0

    if (stopped) {
        // 排序太慢，直接回退到线性搜索
        for (name in target) {
            if (directoryMap.containsKey(name)) {
                count++
            }
        }
    } else {
        // 排序完成，用跳跃搜索
        for (name in target) {
            if (jumpSearch(directoryLst, name) != null) {
                count++
            }
        }
    }

    val searchTimeSpent = System.currentTimeMillis() - searchStartTime
    val searchMinutes = searchTimeSpent / 60000
    val searchSeconds = (searchTimeSpent / 1000) % 60
    val searchMilliseconds = searchTimeSpent % 1000

    val totalTime = bubbleSortTimeSpent + searchTimeSpent
    val totalMinutes = totalTime / 60000
    val totalSeconds = (totalTime / 1000) % 60
    val totalMilliseconds = totalTime % 1000

    println(
        "Found $count/${target.size} entries. " +
                "Time taken: ${totalMinutes} min. ${totalSeconds} sec. ${totalMilliseconds} ms."
    )
    println(
        "Sorting time: $bubbleSortMinutes min. $bubbleSortSeconds sec. $bubbleSortMilliseconds ms." +
                if (stopped) " - STOPPED, moved to linear search." else ""
    )
    println(
        "Searching time: $searchMinutes min. " +
                "$searchSeconds sec. $searchMilliseconds ms."
    )
}

/* ======================== 3. 快排 + 二分搜索 ======================== */

fun exchange(lst: MutableList<Pair<String, String>>, l: Int, r: Int) {
    val temp = lst[l]
    lst[l] = lst[r]
    lst[r] = temp
}

fun partition(lst: MutableList<Pair<String, String>>, l: Int, r: Int): Int {
    val x = lst[r]
    var i = l - 1
    for (j in l until r) {
        if (lst[j].first < x.first) {
            i += 1
            exchange(lst, i, j)
        }
    }
    exchange(lst, i + 1, r)
    return i + 1
}

fun quickSort(lst: MutableList<Pair<String, String>>, l: Int, r: Int) {
    if (l < r) {
        val pivot = partition(lst, l, r)
        quickSort(lst, l, pivot - 1)
        quickSort(lst, pivot + 1, r)
    }
}

fun binarySearch(lst: MutableList<Pair<String, String>>, value: String): Int {
    var left = 0
    var right = lst.size - 1

    while (left <= right) {
        val middle = (left + right) / 2
        val midValue = lst[middle].first
        when {
            midValue == value -> return middle
            midValue > value -> right = middle - 1
            else -> left = middle + 1
        }
    }
    return -1
}

fun combineQuickSortAndBinarySearch(directoryMap: Map<String, String>, target: List<String>) {
    println("Start searching (quick sort + binary search)...")

    val directoryLst = directoryMap.toList().toMutableList()

    // Quick Sort 计时
    val sortStartTime = System.currentTimeMillis()
    if (directoryLst.isNotEmpty()) {
        quickSort(directoryLst, 0, directoryLst.size - 1)
    }
    val quickSortTimeSpent = System.currentTimeMillis() - sortStartTime
    val quickSortMinutes = quickSortTimeSpent / 60000
    val quickSortSeconds = (quickSortTimeSpent / 1000) % 60
    val quickSortMilliseconds = quickSortTimeSpent % 1000

    // Binary Search 计时
    val binarySearchStartTime = System.currentTimeMillis()
    var count = 0
    for (name in target) {
        if (binarySearch(directoryLst, name) != -1) {
            count++
        }
    }
    val binarySearchTimeSpent = System.currentTimeMillis() - binarySearchStartTime
    val binarySearchMinutes = binarySearchTimeSpent / 60000
    val binarySearchSeconds = (binarySearchTimeSpent / 1000) % 60
    val binarySearchMilliseconds = binarySearchTimeSpent % 1000

    val timeSpent = quickSortTimeSpent + binarySearchTimeSpent
    val minutes = timeSpent / 60000
    val seconds = (timeSpent / 1000) % 60
    val milliseconds = timeSpent % 1000

    println(
        "Found $count/${target.size} entries. " +
                "Time taken: ${minutes} min. ${seconds} sec. ${milliseconds} ms."
    )
    println(
        "Sorting time: ${quickSortMinutes} min. " +
                "${quickSortSeconds} sec. ${quickSortMilliseconds} ms."
    )
    println(
        "Searching time: ${binarySearchMinutes} min. " +
                "${binarySearchSeconds} sec. ${binarySearchMilliseconds} ms."
    )
}

fun hashTableSearch(lst: List<String>, target: List<String>) {
    println("Start searching (hash table)...")
    val startTime1 = System.currentTimeMillis()
    val dir = lst.associate { line ->
        val name = line.substringAfter(" ")
        val number = line.substringBefore(" ")
        name to number
    }.toMutableMap()
    val creatingTimeSpent = System.currentTimeMillis() - startTime1
    val startTime2 = System.currentTimeMillis()
    var count = 0
    for (name in target) {
        if (dir.containsKey(name)) count++
    }
    val searchingTimeSpent = System.currentTimeMillis() - startTime2
    val totalTimeSpent = creatingTimeSpent + searchingTimeSpent

    val creatingMinutes = creatingTimeSpent / 60000
    val creatingSeconds = (creatingTimeSpent / 1000) % 60
    val creatingMilliseconds = creatingTimeSpent % 1000

    val searchingMinutes = searchingTimeSpent / 60000
    val searchingSeconds = (searchingTimeSpent / 1000) % 60
    val searchingMilliseconds = searchingTimeSpent % 1000

    val minutes = totalTimeSpent / 60000
    val seconds = (totalTimeSpent / 1000) % 60
    val milliseconds = totalTimeSpent % 1000

    println("Found $count / ${target.size} entries. Time taken: $minutes min. $seconds sec. $milliseconds ms.\n" +
            "Creating time: $creatingMinutes min. $creatingSeconds sec. $creatingMilliseconds ms.\n" +
            "Searching time: $searchingMinutes min. $searchingSeconds sec. $searchingMilliseconds ms.")
}
