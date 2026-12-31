package ir.jaamebaade.jaamebaade_client.utility

/**
 * Match common Persian clitics written joined, with a ZWNJ, or with a space.
 * Keep the existing FTS index intact: both spellings are queried as alternatives.
 */
internal fun buildPersianFtsQuery(query: String): String {
    val tokens = Regex("[\\p{L}\\p{N}]+").findAll(query.normalizedForSearch())
        .map { it.value }.toList()
    val prefixes = listOf("نمی", "می")
    val suffixes = listOf("ترین", "های", "ها", "تر")
    fun term(token: String) = "\"$token*\""
    fun alternatives(joined: String, first: String, second: String) =
        "(${term(joined)} OR \"$first $second*\")"
    val result = mutableListOf<String>()
    var i = 0
    while (i < tokens.size) {
        val token = tokens[i]
        val next = tokens.getOrNull(i + 1)
        if (next != null && (token in prefixes || next in suffixes)) {
            result += alternatives(token + next, token, next)
            i += 2
            continue
        }
        val prefix = prefixes.firstOrNull { token.startsWith(it) && token.length > it.length + 1 }
        val suffix = suffixes.firstOrNull { token.endsWith(it) && token.length > it.length + 1 }
        result += when {
            prefix != null -> alternatives(token, prefix, token.removePrefix(prefix))
            suffix != null -> alternatives(token, token.removeSuffix(suffix), suffix)
            else -> term(token)
        }
        i++
    }
    return result.joinToString(" ")
}
