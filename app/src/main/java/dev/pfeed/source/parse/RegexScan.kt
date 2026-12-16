package dev.pfeed.source.parse

/**
 * Every match of this regex in [input], like [Regex.findAll], but with one matcher for the whole
 * input.
 *
 * On Android, Kotlin's `findAll` makes a fresh matcher for every next match, and each one copies the
 * entire input into the native regex engine. For a 500 KB listing page with a hundred videos that's
 * a hundred copies of the page: seconds of work and a burst of native memory. A captured ANR stack
 * showed exactly that loop. This walks the page once.
 */
fun Regex.scan(input: CharSequence): Sequence<MatchResult> = sequence {
    val m = toPattern().matcher(input)
    while (m.find()) yield(Snapshot(m.toMatchResult()))
}

/** A finished match, detached from the matcher (which moves on). */
private class Snapshot(private val r: java.util.regex.MatchResult) : MatchResult {
    override val range: IntRange = r.start() until r.end()
    override val value: String = r.group()
    override val groupValues: List<String> = List(r.groupCount() + 1) { i -> r.group(i) ?: "" }
    override val groups: MatchGroupCollection = object : MatchGroupCollection, AbstractCollection<MatchGroup?>() {
        override val size: Int get() = r.groupCount() + 1
        override fun iterator(): Iterator<MatchGroup?> = (0 until size).map { get(it) }.iterator()
        override fun get(index: Int): MatchGroup? = r.group(index)?.let { MatchGroup(it, r.start(index) until r.end(index)) }
    }
    override fun next(): MatchResult? = null
}
