package dev.pfeed.domain.filter

import dev.pfeed.domain.model.MediaItem

/**
 * Hard content rules: narrow, and aimed only at harm to real people. This is an adult app; fantasy,
 * fiction, role-play, kink and fetish content of every kind stays, whatever its category is called
 * ("forced", "rough", "spy", "voyeur", "sleeping"…). The test is: does this depict or refer to a
 * real person being harmed without their consent? If not, or if in doubt, it stays. Every false
 * positive is a bug.
 *
 * Blocked:
 *  1. Minors, real or depicted ([MinorsFilter], applied to drawn content too).
 *  2. Real non-consent, on content showing real people: revenge porn, hidden-camera footage, and
 *     private intimate images leaked or stolen from real people (not reposted commercial content). Deepfakes and celebrity fakes put a real,
 *     identifiable person in intimate content without consent, so they're blocked wherever they are.
 *  3. Real assault: content that says it is actual footage of sexual assault or violence.
 *  4. Bestiality with real animals (on content showing real people; drawn furry/feral stays).
 *
 * "Content showing real people" means photos and video (tube sites, RedGIFs, Reddit, photo sets,
 * live cams, Mastodon, Coomer, realbooru), plus drawn-board posts tagged as a real photo or person.
 *
 * Applied at three levels: the catalog builder drops a feed only when its own name or tag is one
 * of these ([allowsFeed]); every item is checked ([allows], via [Blocklist]); and search returns
 * nothing only for a query that can only mean one of these ([queryScope]).
 *
 * Kept narrow and specific: no whole categories of consensual content, no source judged by how it
 * operates. [HardRulesTest] pins every entry, so any change to the lists is deliberate.
 */
object HardRules {

    /** Real, identifiable people put in intimate content without consent: blocked everywhere. */
    internal val REAL_PERSON_FAKES: Set<String> = setOf(
        "deepfake", "deepfakes", "deep_fake", "celebrity_fake", "celebrity_fakes", "celeb_fake", "celeb_fakes",
    )

    /** Real non-consent (on real-people content): hidden-camera footage, revenge porn, leaks. */
    internal val REAL_NON_CONSENT: Set<String> = setOf(
        "hidden_camera", "hidden_cam", "hiddencam", "spycam", "spy_cam", "upskirt", "downblouse",
        "creepshot", "creepshots", "secretly_filmed", "toilet_cam", "locker_room_cam", "changing_room_cam",
        "revenge_porn", "leaked_nudes", "leaked_sex_tape", "stolen_nudes", "fappening",
        "the_fappening", "icloud_leak",
    )

    /** Content that says it's actual assault footage (on real-people content). */
    internal val REAL_ASSAULT: Set<String> = setOf(
        "real_rape", "actual_rape", "true_rape", "rape_footage", "real_assault", "assault_footage",
        "real_sexual_assault",
    )

    /** Bestiality with real animals (on real-people content). */
    internal val REAL_BESTIALITY: Set<String> = setOf(
        "bestiality", "zoophilia", "zoophile", "zoo", "zoosadism", "animal_sex", "dog_sex", "horse_sex",
    )

    /** Tags on a drawn board that mean the post is a real photo or shows a real person. */
    internal val REAL_PERSON_MARKERS: Set<String> = setOf("real_life", "real_person", "photo_(medium)", "irl")

    private val EVERYWHERE: Set<String> = REAL_PERSON_FAKES
    private val ON_REAL: Set<String> = REAL_NON_CONSENT + REAL_ASSAULT + REAL_BESTIALITY

    /** Sources whose posts are drawn or animated (the boards, comics), unless tagged otherwise. */
    private val DRAWN_SOURCES = setOf("booru", "nhentai", "comics", "philomena")
    /** Boards on a drawn engine that host real photos. */
    private val REAL_PHOTO_HOSTS = setOf("realbooru.com")

    private val SPLIT = Regex("[\\s_\\-:/.,!?\\[\\]\"']+")

    /** "hidden cam", "Hidden-Cam", "hidden_cam" → "hidden_cam". */
    private fun norm(s: String): String =
        s.trim().lowercase().split(SPLIT).filter { it.isNotEmpty() }.joinToString("_")

    /** Every run of up to four consecutive words in [s], joined with "_": a phrase anywhere in it. */
    private fun phrases(s: String, maxWords: Int = 4): Sequence<String> {
        val words = s.lowercase().split(SPLIT).filter { it.isNotEmpty() }
        return sequence {
            for (i in words.indices) for (n in 1..maxWords) {
                if (i + n > words.size) break
                yield(words.subList(i, i + n).joinToString("_"))
            }
        }
    }

    /** Whether a source (and, for boards, a host) carries photos or video of real people. */
    fun isRealSource(sourceId: String, host: String? = null): Boolean {
        if (sourceId !in DRAWN_SOURCES) return true
        val h = host?.lowercase()?.removePrefix("www.") ?: return false
        return h in REAL_PHOTO_HOSTS
    }

    /** Whether this post shows real people. */
    fun isRealPeople(item: MediaItem): Boolean {
        val host = item.pageUrl.substringAfter("://", "").substringBefore('/')
        if (isRealSource(item.sourceId, host)) return true
        return item.tags.any { norm(it) in REAL_PERSON_MARKERS }
    }

    /** A post: drop it only if a tag or its title clearly says it's one of the blocked kinds. */
    fun allows(item: MediaItem): Boolean {
        val real = isRealPeople(item)
        for (raw in item.tags) if (!allowsTag(raw, real)) return false
        val title = item.title ?: return true
        return allowsText(title, real, checkMinors = false, isTitle = true)
    }

    /** Single words too ordinary in a title to mean the tag ("sex at the zoo"); still blocked as tags. */
    private val NOT_ALONE_IN_TITLES = setOf("zoo")

    /** One tag or category name. */
    fun allowsTag(tag: String, realPeople: Boolean = true): Boolean {
        val t = norm(tag)
        if (t.isEmpty()) return true
        if (t in EVERYWHERE) return false
        return !(realPeople && t in ON_REAL)
    }

    /**
     * Free text: a feed name, tag query or title. Blocked if any phrase in it is a blocked term (and,
     * unless [checkMinors] is off, if it fails [MinorsFilter.allowsText]).
     */
    fun allowsText(text: String, realPeople: Boolean = true, checkMinors: Boolean = true, isTitle: Boolean = false): Boolean {
        if (text.isBlank()) return true
        if (checkMinors && !MinorsFilter.allowsText(text)) return false
        for (p in phrases(text)) {
            if (isTitle && p in NOT_ALONE_IN_TITLES) continue
            if (p in EVERYWHERE) return false
            if (realPeople && p in ON_REAL) return false
        }
        return true
    }

    /** A catalog feed: dropped only when its own name or tag is a blocked kind for its source. */
    fun allowsFeed(sourceId: String, host: String?, name: String): Boolean =
        allowsText(name, isRealSource(sourceId, host))

    enum class Scope { NONE, DRAWN_ONLY, ALL }

    /**
     * Where a search may look: nowhere (the query can only mean minors or a real person's fake),
     * only drawn sources (it can only mean one of the real-harm kinds, which fiction may still
     * show), or everywhere (everything else, including every generic adult term).
     */
    fun queryScope(query: String): Scope = when {
        !allowsText(query, realPeople = false) -> Scope.NONE
        !allowsText(query, realPeople = true) -> Scope.DRAWN_ONLY
        else -> Scope.ALL
    }
}
