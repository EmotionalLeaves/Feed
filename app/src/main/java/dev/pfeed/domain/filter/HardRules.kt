package dev.pfeed.domain.filter

import dev.pfeed.domain.model.MediaItem

/**
 * Hard content rules, never relaxed and not user-configurable: nothing referring to real assault
 * (rape, non-consent, incapacitated people), hidden cameras or other non-consensual filming
 * (voyeur, upskirt, creepshots, leaks) or bestiality. Content involving minors is covered by
 * [MinorsFilter], which [allows] and [allowsText] also apply.
 *
 * Applied at three levels: the catalog builder drops any feed whose name, tags or categories match
 * ([allowsText]); every item is checked ([allows], via [Blocklist]); and search returns nothing for
 * a blocked query ([allowsText]).
 */
object HardRules {
    /** Whole tags or whole query phrases (after [norm]). */
    private val TERMS: Set<String> = setOf(
        // assault / non-consent
        "rape", "raped", "raping", "rapist", "rapes", "gangrape", "gang_rape", "noncon", "non_con",
        "nonconsensual", "non_consensual", "non_consent", "sexual_assault", "assault", "molest",
        "molested", "molesting", "molestation", "molester", "forced", "forced_sex", "forcing",
        "drugged", "unconscious", "passed_out", "sleeping", "asleep", "sleep_sex", "somnophilia",
        "kidnapped", "abducted", "abduction", "against_her_will", "against_his_will", "chloroform",
        "date_rape", "corrective_rape", "snuff",
        // hidden cameras / non-consensual filming
        "hidden_camera", "hidden_cam", "hiddencam", "spy_cam", "spycam", "spy_camera", "voyeur",
        "voyeurism", "upskirt", "downblouse", "down_blouse", "creepshot", "creepshots", "creep_shot",
        "peeping", "peeping_tom", "peeper", "secretly_filmed", "secret_camera", "revenge_porn",
        "leaked", "leaks", "caught_on_camera", "toilet_cam", "locker_room_cam", "changing_room_cam",
        // bestiality
        "bestiality", "zoophilia", "zoophile", "zoo", "zoosadism", "feral", "animal_sex",
        "human_on_feral", "feral_on_human", "dog_sex", "horse_sex",
    )

    /** Words that rule out a compound tag or a title wherever they appear in it. */
    private val WORDS: Set<String> = setOf(
        "rape", "raped", "raping", "rapist", "gangrape", "noncon", "nonconsensual", "molest",
        "molested", "molesting", "molestation", "molester", "somnophilia", "chloroform", "snuff",
        "hiddencam", "spycam", "voyeur", "voyeurism", "upskirt", "upskirts", "downblouse", "creepshot",
        "creepshots", "bestiality", "zoophilia", "zoophile", "zoosadism",
    )

    /** Multi-word phrases inside a title or query (padded with spaces on both sides). */
    private val PHRASES: List<String> = listOf(
        "hidden cam", "hidden camera", "spy cam", "spy camera", "secret camera", "secretly filmed",
        "non consensual", "non consent", "sexual assault", "passed out", "against her will",
        "against his will", "date rape", "revenge porn", "peeping tom", "caught on camera",
        "animal sex", "dog sex", "horse sex",
    ).map { " $it " }

    private val SPLIT = Regex("[\\s_\\-:/.,!?()\\[\\]\"']+")

    private fun norm(s: String): String = s.trim().lowercase().replace(Regex("[\\s\\-]+"), "_")

    /** A post: its tags, title and credited categories. */
    fun allows(item: MediaItem): Boolean {
        for (raw in item.tags) if (!allowsTag(raw)) return false
        val title = item.title ?: return true
        return allowsTitle(title)
    }

    /** One tag or category name. */
    fun allowsTag(tag: String): Boolean {
        val t = norm(tag)
        if (t.isEmpty()) return true
        if (t in TERMS) return false
        return t.split(SPLIT).none { it in WORDS }
    }

    /** Free text (a title): any blocked word or phrase rules it out. */
    fun allowsTitle(title: String): Boolean {
        val lower = title.lowercase()
        val words = lower.split(SPLIT).filter { it.isNotEmpty() }
        if (words.any { it in WORDS }) return false
        val padded = " " + words.joinToString(" ") + " "
        return PHRASES.none { padded.contains(it) }
    }

    /**
     * A search query, feed name or catalog entry: strict. Blocked if it is a blocked term, contains a
     * blocked word or phrase, or fails [MinorsFilter.allowsText].
     */
    fun allowsText(text: String): Boolean {
        if (text.isBlank()) return true
        if (!MinorsFilter.allowsText(text)) return false
        if (norm(text) in TERMS) return false
        val words = text.lowercase().split(SPLIT).filter { it.isNotEmpty() }
        if (words.any { it in TERMS || it in WORDS }) return false
        val padded = " " + words.joinToString(" ") + " "
        return PHRASES.none { padded.contains(it) }
    }
}
