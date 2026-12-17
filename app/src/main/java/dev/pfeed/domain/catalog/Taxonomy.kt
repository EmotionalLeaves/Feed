package dev.pfeed.domain.catalog

/**
 * One shared set of categories for every source, so "the same category" on different sites groups
 * together. A feed gets every category whose words appear in its name or its tag (and, from the
 * builder, in the tags of its first items), plus the ones its kind implies (a board's character tags
 * go under Characters). Browsing is category → subcategory → feed.
 *
 * Used by the catalog builder (to label feeds) and by the app (to show and search the tree).
 */
object Taxonomy {

    data class Category(val id: String, val name: String, val parent: String?, val words: Set<String> = emptySet())

    private fun top(id: String, name: String) = Category(id, name, null)
    private fun sub(parent: String, id: String, name: String, vararg words: String) =
        Category("$parent/$id", name, parent, words.toSet() + id.replace('-', '_'))

    val all: List<Category> = listOf(
        top("acts", "Acts"),
        sub("acts", "oral", "Oral", "blowjob", "fellatio", "deepthroat", "oral", "cunnilingus", "facefuck", "irrumatio", "69", "throatpie", "sucking"),
        sub("acts", "anal", "Anal", "anal", "butt_sex", "ass_fuck", "anal_sex", "atm", "ass_to_mouth", "gape", "gaping", "rimjob", "anilingus"),
        sub("acts", "sex", "Sex", "sex", "vaginal", "fucking", "hardcore", "penetration", "vaginal_penetration"),
        sub("acts", "group", "Group", "threesome", "foursome", "gangbang", "orgy", "group_sex", "ffm", "mmf", "ffm_threesome", "mmf_threesome", "double_penetration", "dp", "spitroast", "bukkake", "swingers"),
        sub("acts", "solo", "Solo & masturbation", "solo", "masturbation", "fingering", "female_masturbation", "jerking", "jerk_off", "joi", "solo_female", "solo_male"),
        sub("acts", "cum", "Cumshots & creampies", "cumshot", "cum", "facial", "creampie", "cum_in_mouth", "cum_inside", "cum_on_body", "swallow", "swallowing", "gokkun", "cum_drip", "excessive_cum", "cum_in_pussy", "cum_in_ass"),
        sub("acts", "hands-feet", "Handjobs, footjobs & titjobs", "handjob", "footjob", "titjob", "titfuck", "paizuri", "thigh_sex", "boobjob"),
        sub("acts", "squirt", "Squirting & orgasms", "squirt", "squirting", "orgasm", "female_ejaculation", "trembling"),
        sub("acts", "toys", "Toys", "dildo", "vibrator", "sex_toy", "toys", "butt_plug", "anal_beads", "fucking_machine", "hitachi", "strap_on", "strapon"),

        top("positions", "Positions"),
        sub("positions", "doggy", "Doggy style", "doggy", "doggystyle", "doggy_style", "sex_from_behind", "prone_bone"),
        sub("positions", "riding", "Riding", "cowgirl", "reverse_cowgirl", "riding", "cowgirl_position", "reverse_cowgirl_position"),
        sub("positions", "missionary", "Missionary & more", "missionary", "mating_press", "standing_sex", "full_nelson", "spooning", "piledriver", "lotus_position"),

        top("bodies", "Bodies"),
        sub("bodies", "breasts", "Breasts", "big_tits", "big_boobs", "big_breasts", "huge_breasts", "large_breasts", "huge_tits", "natural_tits", "natural_breasts", "boobs", "tits", "gigantic_breasts", "small_tits", "small_breasts", "nipples"),
        sub("bodies", "ass", "Ass", "big_ass", "ass", "booty", "pawg", "huge_ass", "ass_focus", "butt", "thick_ass", "twerk", "twerking"),
        sub("bodies", "curvy", "Curvy & BBW", "curvy", "thick", "bbw", "chubby", "plump", "thick_thighs", "wide_hips", "voluptuous", "ssbbw"),
        sub("bodies", "slim", "Slim & petite", "petite", "slim", "skinny", "slender", "small"),
        sub("bodies", "fit", "Fit & muscular", "fit", "muscular", "muscular_female", "abs", "fitness", "gym", "athletic"),
        sub("bodies", "hairy", "Hairy & shaved", "hairy", "hairy_pussy", "pubic_hair", "bush", "shaved", "shaved_pussy"),
        sub("bodies", "inked", "Tattoos & piercings", "tattoo", "tattoos", "tattooed", "piercing", "pierced", "pierced_nipples", "inked", "alt", "goth", "emo"),
        sub("bodies", "pregnant", "Pregnant & lactation", "pregnant", "lactation", "milk", "breast_milk"),

        top("people", "People"),
        sub("people", "lesbian", "Lesbian", "lesbian", "yuri", "girl_on_girl", "sapphic", "scissoring", "tribbing"),
        sub("people", "gay", "Gay", "gay", "yaoi", "bara", "twink", "bear", "male_on_male"),
        sub("people", "trans", "Trans", "trans", "transgender", "shemale", "tgirl", "ts", "ladyboy", "futanari", "futa", "femboy", "trap"),
        sub("people", "couples", "Couples", "couple", "couples", "real_couple", "homemade", "husband_and_wife"),
        sub("people", "mature", "MILF & mature", "milf", "mature", "mature_female", "cougar", "gilf", "mom", "stepmom"),
        sub("people", "amateur", "Amateur", "amateur", "homemade", "selfie", "mirror_selfie", "gonewild", "real", "onlyfans"),
        sub("people", "college", "College & 18+", "college", "18", "19", "barely_legal", "coed", "teen"),
        sub("people", "bisexual", "Bisexual", "bisexual", "bi", "mmf_bisexual"),

        top("looks", "Looks"),
        sub("looks", "asian", "Asian", "asian", "japanese", "korean", "chinese", "thai", "filipina", "vietnamese", "jav"),
        sub("looks", "ebony", "Ebony", "ebony", "black", "dark_skinned_female", "dark_skin", "bbc"),
        sub("looks", "latina", "Latina", "latina", "latin", "brazilian", "colombian", "mexican"),
        sub("looks", "indian", "Indian & desi", "indian", "desi", "bangladeshi", "pakistani"),
        sub("looks", "arab", "Arab & middle eastern", "arab", "middle_eastern", "persian", "turkish"),
        sub("looks", "interracial", "Interracial", "interracial", "bwc", "ir"),
        sub("looks", "blonde", "Blonde", "blonde", "blond", "blonde_hair"),
        sub("looks", "brunette", "Brunette", "brunette", "brown_hair", "black_hair"),
        sub("looks", "redhead", "Redhead", "redhead", "ginger", "red_hair"),
        sub("looks", "tan", "Tan & tanlines", "tan", "tanlines", "tan_lines", "gyaru"),

        top("kink", "Kink & fetish"),
        sub("kink", "bdsm", "BDSM & bondage", "bdsm", "bondage", "shibari", "rope", "restrained", "bound", "tied", "gag", "ball_gag", "blindfold", "collar", "leash", "chain", "handcuffs", "spanking", "whipping", "slave", "submissive", "sub"),
        sub("kink", "femdom", "Femdom", "femdom", "dominatrix", "mistress", "pegging", "facesitting", "face_sitting", "ballbusting", "cbt", "findom", "sissy"),
        sub("kink", "feet", "Feet", "feet", "foot", "foot_fetish", "soles", "toes", "footjob"),
        sub("kink", "latex", "Latex & leather", "latex", "leather", "rubber", "pvc", "bodysuit", "catsuit"),
        sub("kink", "rough", "Rough & CNC", "rough", "rough_sex", "forced", "cnc", "choking", "slapping", "struggle", "noncon", "rape_fantasy", "degradation", "humiliation"),
        sub("kink", "hypno", "Hypnosis & mind control", "hypnosis", "hypno", "mind_control", "brainwashing", "trance"),
        sub("kink", "cuckold", "Cuckold & hotwife", "cuckold", "cuck", "hotwife", "cheating", "netorare", "ntr", "wife_sharing"),
        sub("kink", "public", "Public & exhibitionism", "public", "exhibitionism", "public_indecency", "outdoor", "outdoors", "flashing", "nudist", "caught", "voyeur", "voyeurism"),
        sub("kink", "taboo", "Taboo role-play", "taboo", "stepsister", "stepbrother", "step_sister", "step_mom", "stepdad", "family_roleplay", "incest", "fauxcest"),
        sub("kink", "ahegao", "Ahegao & fucked silly", "ahegao", "fucked_silly", "drooling", "rolling_eyes"),
        sub("kink", "size", "Size & bulges", "size_difference", "stomach_bulge", "huge_penis", "large_penis", "big_dick", "bbc", "monster_cock", "x_ray", "cross_section"),
        sub("kink", "watersports", "Piss & messy", "piss", "pissing", "watersports", "golden_shower", "messy", "spit", "sloppy"),
        sub("kink", "smoking", "Smoking", "smoking", "cigarette"),
        sub("kink", "chastity", "Chastity & denial", "chastity", "orgasm_denial", "edging", "tease_and_denial"),

        top("outfits", "Outfits"),
        sub("outfits", "lingerie", "Lingerie", "lingerie", "panties", "thong", "bra", "garter_belt", "corset", "babydoll"),
        sub("outfits", "stockings", "Stockings & pantyhose", "stockings", "pantyhose", "thighhighs", "thigh_highs", "fishnets", "nylons", "tights"),
        sub("outfits", "cosplay", "Cosplay", "cosplay", "cosplayer", "costume"),
        sub("outfits", "uniform", "Uniforms", "uniform", "maid", "nurse", "nun", "office_lady", "secretary", "police", "military", "school_uniform", "cheerleader", "bunny_suit", "playboy_bunny"),
        sub("outfits", "swim", "Bikini & swimwear", "bikini", "micro_bikini", "swimsuit", "one_piece_swimsuit", "beach"),
        sub("outfits", "yoga", "Yoga pants & sportswear", "yoga_pants", "leggings", "sportswear", "gym_clothes", "spandex"),
        sub("outfits", "heels", "Heels & boots", "high_heels", "heels", "boots", "thigh_boots"),
        sub("outfits", "see-through", "See-through & wet", "see_through", "wet_clothes", "wet", "sheer", "torn_clothes"),

        top("drawn", "Drawn, 3D & AI"),
        sub("drawn", "hentai", "Hentai & anime", "hentai", "anime", "manga", "doujin", "doujinshi", "ecchi", "1girl", "1boy"),
        sub("drawn", "furry", "Furry & anthro", "furry", "anthro", "yiff", "scalie", "kemono", "feral"),
        sub("drawn", "3d", "3D & SFM", "3d", "sfm", "blender", "source_filmmaker", "koikatsu", "honey_select", "daz3d", "cgi"),
        sub("drawn", "comics", "Comics & doujins", "comic", "comics", "doujin", "doujinshi", "manga", "webcomic", "pool"),
        sub("drawn", "monster", "Monster girls & fantasy", "monster_girl", "succubus", "demon_girl", "elf", "dark_elf", "cat_girl", "fox_girl", "bunny_girl", "slime_girl", "lamia", "harpy", "orc", "goblin", "monster", "alien", "tentacles", "tentacle_sex", "tentacle"),
        sub("drawn", "ai", "AI-generated", "ai_generated", "ai", "stable_diffusion", "novelai", "midjourney", "ai_art"),
        sub("drawn", "pixel", "Pixel art & games", "pixel_art", "video_game", "game", "rule34", "rule_34"),
        sub("drawn", "artists", "Artists"),
        sub("drawn", "characters", "Characters"),
        sub("drawn", "franchises", "Series & franchises"),

        top("media", "Formats"),
        sub("media", "video", "Videos", "video", "videos", "full_video", "sound", "webm", "mp4"),
        sub("media", "gif", "GIFs & clips", "gif", "gifs", "animated", "clip", "loop", "redgifs"),
        sub("media", "pov", "POV", "pov", "point_of_view", "first_person"),
        sub("media", "vr", "VR", "vr", "virtual_reality", "180", "360"),
        sub("media", "compilation", "Compilations & PMV", "compilation", "pmv", "hmv", "cock_hero", "music"),
        sub("media", "photos", "Photo sets", "photo", "photos", "gallery", "set", "nude", "nudes", "erotic", "glamour", "pinup", "art_nude"),
        sub("media", "live", "Live cams", "live", "cam", "cams", "webcam", "camgirl", "chaturbate"),

        top("creators", "Creators"),
        sub("creators", "performers", "Performers & pornstars", "pornstar", "performer", "model"),
        sub("creators", "channels", "Studios & channels", "studio", "channel", "network"),
        sub("creators", "community", "Communities", "subreddit", "community", "hashtag"),
    )

    private val ETHNICITY = setOf("looks/asian", "looks/ebony", "looks/latina", "looks/indian", "looks/arab", "looks/interracial")

    private val byId: Map<String, Category> = all.associateBy { it.id }
    fun byId(id: String): Category? = byId[id]
    val tops: List<Category> = all.filter { it.parent == null }
    fun subsOf(top: String): List<Category> = all.filter { it.parent == top }

    /** word → subcategory ids it implies. */
    private val index: Map<String, Set<String>> = buildMap<String, MutableSet<String>> {
        for (c in all) if (c.parent != null) for (w in c.words) getOrPut(w) { mutableSetOf() } += c.id
    }

    private val SPLIT = Regex("[\\s\\-/:]+")

    private fun norm(s: String) = s.trim().lowercase().replace(Regex("[\\s\\-]+"), "_")

    /** Subcategories a single tag or name implies: the whole tag first, then its words. */
    fun categoriesOf(text: String): Set<String> {
        val n = norm(text)
        if (n.isEmpty()) return emptySet()
        index[n]?.let { return it }
        val out = HashSet<String>()
        for (w in n.split('_', ' ').filter { it.length >= 2 }) index[w]?.let { out += it }
        // Two-word runs ("big ass" in "big ass latina").
        val words = text.trim().lowercase().split(SPLIT, limit = 0).flatMap { it.split('_') }.filter { it.isNotEmpty() }
        for (i in 0 until words.size - 1) index[words[i] + "_" + words[i + 1]]?.let { out += it }
        return out
    }

    /**
     * Every subcategory for a feed: from its own name (always), plus the ones that most of its first
     * items share ([itemTags]: one list per item), plus what its kind implies. At most [max].
     */
    fun label(name: String, kind: FeedKind, itemTags: List<List<String>> = emptyList(), drawn: Boolean = false, max: Int = 4): List<String> {
        val own = categoriesOf(name).toMutableList()
        when (kind) {
            FeedKind.ARTIST -> own += "drawn/artists"
            FeedKind.CHARACTER -> own += "drawn/characters"
            FeedKind.FRANCHISE -> own += "drawn/franchises"
            FeedKind.PERFORMER -> own += "creators/performers"
            FeedKind.CHANNEL -> own += "creators/channels"
            FeedKind.COMMUNITY -> own += "creators/community"
            else -> Unit
        }
        if (drawn && own.none { it.startsWith("drawn/") }) own += "drawn/hentai"
        if (itemTags.isNotEmpty()) {
            val counts = HashMap<String, Int>()
            for (tags in itemTags) tags.flatMap { categoriesOf(it) }.toSet().forEach { counts[it] = (counts[it] ?: 0) + 1 }
            // Drawn boards tag clothes and settings with words like "japanese" or "black": a feed there
            // goes under an ethnicity only if its own name says so.
            if (drawn) counts.keys.removeAll { it in ETHNICITY }
            val need = (itemTags.size + 1) / 2
            counts.entries.filter { it.value >= need }.sortedByDescending { it.value }.forEach { own += it.key }
        }
        return own.distinct().take(max)
    }
}

/** What a feed is on its site. */
enum class FeedKind(val code: String) {
    TAG("tag"), CATEGORY("category"), ARTIST("artist"), CHARACTER("character"), FRANCHISE("franchise"),
    PERFORMER("performer"), CHANNEL("channel"), COMMUNITY("community"), SEARCH("search"), POOL("pool"), USER("user");

    companion object {
        fun of(code: String): FeedKind = entries.firstOrNull { it.code == code } ?: TAG
    }
}
