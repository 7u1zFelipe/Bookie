package com.luizfelipe.bookie.data

enum class ShelfOrder(val label: String) {
    ADDED("Adicionados por último"),
    READ_YEAR("Ano de leitura"),
}

data class ShelfGroup(val title: String?, val books: List<Book>)

/** Anos mais recentes primeiro; depois os lidos sem ano e os que ainda não foram lidos. */
fun ShelfOrder.group(books: List<Book>): List<ShelfGroup> {
    if (this == ShelfOrder.ADDED) return listOf(ShelfGroup(null, books))
    val (read, unread) = books.partition { it.status == ReadingStatus.READ }
    val years = read.groupBy { it.readYear }.toSortedMap(compareByDescending { it ?: 0 })
        .map { (year, group) -> ShelfGroup(if (year == null) "Lidos sem ano" else "Lidos em $year", group) }
    return if (unread.isEmpty()) years else years + ShelfGroup("Ainda não lidos", unread)
}
