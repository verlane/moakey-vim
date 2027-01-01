package dev.bsb.moakeyvim.suggestion

interface UserWordStore {
    suspend fun topN(prefix: String, limit: Int, minCount: Int = 1): List<String>
    suspend fun topNChosung(pattern: String, limit: Int, minCount: Int = 1): List<String> = emptyList()
    fun increment(word: String)
    fun ensureMinCount(word: String, minCount: Int) = Unit
    fun decrement(word: String)
    fun remove(word: String)
    fun contains(word: String): Boolean
    fun entries(): List<Pair<String, Int>>
    fun importWords(words: Map<String, Int>)
    fun addToBlacklist(word: String)
    fun removeFromBlacklist(word: String)
    fun blacklist(): Set<String>
    fun clear()
    fun flush() = Unit
    fun pruneOlderThan(days: Int): Int = 0
}

/**
 * 학습 단어 [old]를 [new]로 바꾼다. 사용 횟수를 이어받되 바로 추천되도록 [minCount] 이상으로 맞추고,
 * 추천 안 함으로 지정돼 있었다면 해제한다. 기본 사전에만 있는 [old]는 사전에 그대로 남는다.
 */
fun UserWordStore.replaceWord(old: String, new: String, minCount: Int) {
    val oldWord = old.trim()
    val newWord = new.trim()
    if (newWord.isEmpty() || newWord == oldWord) return
    // 영어 저장소는 소문자로 저장하므로 대소문자를 구분하지 않고 찾는다
    val count = entries()
        .filter { (word, _) -> word.equals(oldWord, ignoreCase = true) || word.equals(newWord, ignoreCase = true) }
        .maxOfOrNull { it.second } ?: 0
    remove(oldWord)
    removeFromBlacklist(newWord)
    importWords(mapOf(newWord to maxOf(count, minCount)))
}

class NoOpUserWordStore : UserWordStore {
    override suspend fun topN(prefix: String, limit: Int, minCount: Int): List<String> = emptyList()
    override fun increment(word: String) = Unit
    override fun decrement(word: String) = Unit
    override fun remove(word: String) = Unit
    override fun contains(word: String): Boolean = false
    override fun entries(): List<Pair<String, Int>> = emptyList()
    override fun importWords(words: Map<String, Int>) = Unit
    override fun addToBlacklist(word: String) = Unit
    override fun removeFromBlacklist(word: String) = Unit
    override fun blacklist(): Set<String> = emptySet()
    override fun clear() = Unit
}

class InMemoryUserWordStore : UserWordStore {
    private val words = mutableMapOf<String, Int>()
    private val blacklistSet = mutableSetOf<String>()

    fun countOf(word: String): Int = words[word] ?: 0

    override fun increment(word: String) {
        if (word.isBlank()) return
        words[word] = (words[word] ?: 0) + 1
    }

    override fun ensureMinCount(word: String, minCount: Int) {
        if (word.isBlank()) return
        val current = words[word] ?: 0
        if (current < minCount) words[word] = minCount
    }

    override fun decrement(word: String) {
        val count = words[word] ?: return
        if (count <= 1) words.remove(word) else words[word] = count - 1
    }

    override fun remove(word: String) {
        words.remove(word)
    }

    override fun contains(word: String): Boolean = words.containsKey(word)

    override fun entries(): List<Pair<String, Int>> = words.entries.map { it.key to it.value }

    override fun importWords(words: Map<String, Int>) {
        words.forEach { (word, count) -> if (word.isNotBlank()) this.words[word] = count }
    }

    override fun addToBlacklist(word: String) {
        blacklistSet.add(word)
    }

    override fun removeFromBlacklist(word: String) {
        blacklistSet.remove(word)
    }

    override fun blacklist(): Set<String> = blacklistSet.toSet()

    override suspend fun topN(prefix: String, limit: Int, minCount: Int): List<String> {
        if (prefix.isEmpty()) return emptyList()
        return words.entries
            .filter { it.key.startsWith(prefix) && it.value >= minCount && it.key !in blacklistSet }
            .sortedByDescending { it.value }
            .take(limit)
            .map { it.key }
    }

    override suspend fun topNChosung(pattern: String, limit: Int, minCount: Int): List<String> {
        if (pattern.isEmpty()) return emptyList()
        return words.entries
            .filter { (word, count) ->
                count >= minCount &&
                word !in blacklistSet &&
                HangulSyllable.matchesChosungPattern(word, pattern)
            }
            .sortedByDescending { it.value }
            .take(limit)
            .map { it.key }
    }

    override fun clear() {
        words.clear()
        blacklistSet.clear()
    }
}
