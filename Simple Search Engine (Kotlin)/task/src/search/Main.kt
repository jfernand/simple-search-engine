package search

import java.io.File


fun main(args: Array<String>) {
    val people: List<String> = readData(args)
//    val people = listOf("John Bob", "Alex Boob", "Bob Michael", "Michael CEna", "Alice John")
    val map = people.index()
    System.err.println(map)
    System.err.println(people)
    while (true) {
        menu()
        val choice = readInt() ?: break
        when (choice) {
            1 -> find(people, map)
            2 -> people.printall()
            else -> break
        }
//        println("Enter the number of search queries: ")
//        val nQueries = readInt() ?: return
//        repeat(nQueries) {
//            println("Enter data to search people: ")
//            val query = readln().lowercase()
//            people.filter { it.lowercase().contains(query) }.forEach { println(it) }
//        }
    }
    println("Bye!")
}

fun readInt(): Int? = try {
    readln().trim().toInt()
} catch (e: NumberFormatException) {
    println("Invalid input")
    null
}

fun menu() {
    println("=== Menu ===")
    println(
        """1. Search information.
2. Print all data.
0. Exit."""
    )
}

fun find(people: List<String>, index: Map<String, List<Int>>) {
    println("Select a matching strategy: ALL, ANY, NONE")
    val strategy = parseStrategy() ?: return
    println("Enter a name or email to search all suitable people: ")
    val query = readln().lowercase().trim().split(" ")
    when (strategy) {
        Strategy.Any -> index.findAny(query).report(people)
        Strategy.All -> index.findAll(query).report(people)
        Strategy.None -> index.findNone(query, people.indices.toSet()).report(people)
    }
}

private fun Map<String, List<Int>>.findNone(query: List<String>, allIndices: Set<Int>): Set<Int> =
    allIndices.subtract(query.flatMap { term -> get(term) ?: emptyList() }.toSet())

private fun Map<String, List<Int>>.findAll(query: List<String>): Set<Int> =
    query.flatMap { term ->
        filter { (key, line) ->
            println("term: $term, record: $key,$line")
            term.equals(key, ignoreCase = true)
        }.values
    }.map { it.toSet() }.reduce { a, b -> a.intersect(b) }

private fun Map<String, List<Int>>.findAny(query: List<String>): Set<Int> =
    query.flatMap { term ->
        filter { (key, line) ->
            println("term: $term, record: $key,$line")
            term.equals(key, ignoreCase = true)
        }.flatMap { (key, line) -> line }
    }.toSortedSet()

fun Set<Int>.report(people: List<String>) {
    println("$size people found")
    forEach { println(people[it]) }
}

fun List<String>.printall() {
    println("=== List of people ===")
    forEach { println(it) }
}

fun readData(args: Array<String>): List<String> =
    File(args[args.indexOf("-data") + 1])
        .readLines()

fun List<String>.index(): MutableMap<String, List<Int>> {
    val map = mutableMapOf<String, List<Int>>()
    for ((lineNo, line) in withIndex()) {
        val keys = line.split(" ").map { it.lowercase() }
        map.mergeAll(keys.doIndex(lineNo))
    }
    return map
}

private fun MutableMap<String, List<Int>>.mergeAll(other: Map<String, List<Int>>) {
    other.forEach { (line, keys) ->
        merge(line, keys) { old, new -> old.plus(new) }
    }
}

fun List<String>.doIndex(line: Int): Map<String, List<Int>> {
    val map = mutableMapOf<String, List<Int>>()
    forEach { key ->
        map.putIfAbsent(key, listOf())
        map[key] = map[key]!!.plus(line)
    }
    return map
}

enum class Strategy {
    Any,
    All,
    None
}

fun parseStrategy(): Strategy? {
    return when (readln().trim().lowercase()) {
        "any" -> Strategy.Any
        "all" -> Strategy.All
        "none" -> Strategy.None
        else -> null
    }
}