package dev.pfeed.domain.search

/**
 * What people type, mapped to the words sites and tags actually use: abbreviations, slang, other
 * languages, emoji and everyday descriptions ("two girls on a couch"). Each line is
 * `term: meaning, meaning, …`; a term can be several words. Search treats every meaning as an
 * alternative for that part of the query (see [QueryPlan]).
 *
 * Grow it: a search that finds little is kept on the phone (Settings → Search → Searches that found
 * little), and each such query is a missing line here.
 *
 * Never here: anything about minors, real non-consent, hidden cameras, leaks or animals. Those stay
 * blocked (HardRules, MinorsFilter) whatever the dictionary says.
 */
object SearchDictionary {

    private const val RAW = """
# abbreviations and acronyms
pov: point of view, first person
joi: jerk off instruction, jerk off instructions
cei: cum eating instruction, cum eating
jav: japanese adult video, japanese
bbw: big beautiful woman, big beautiful women, plump, chubby
ssbbw: super size bbw, bbw
bbc: big black cock, interracial
bwc: big white cock, interracial
bdc: big dick
bbg: big beautiful girl, bbw
pawg: phat ass white girl, big ass, thick
milf: mom, mature, cougar, mother
gilf: granny, mature, grandma
dilf: daddy, mature man, older man
milfs: milf
dp: double penetration
dap: double anal
dvp: double vaginal
tp: triple penetration
bj: blowjob, oral, blow job
bjs: blowjob
hj: handjob, hand job
fj: footjob, foot job
tj: titjob, titfuck, tit job
rj: rimjob, rimming, rim job
cim: cum in mouth
cob: cum on body
atm: ass to mouth
atogm: ass to mouth
cfnm: clothed female naked male
cmnf: clothed male naked female
gfe: girlfriend experience, girlfriend
bf: boyfriend
gf: girlfriend
ir: interracial
mmf: threesome, two guys, bisexual
ffm: threesome, two girls
fmm: threesome, two guys
mff: threesome, two girls
mfm: threesome
mmmf: gangbang, group
3some: threesome
4some: foursome
5some: group sex, orgy
bdsm: bondage, domination, submission, fetish
bd: bondage
ts: trans, transgender, tgirl, shemale
tg: trans, transgender
tgirl: trans, transgender, shemale
ladyboy: trans, kathoey, shemale
cd: crossdresser, crossdressing
asmr: whisper, soft spoken
sfm: source filmmaker, 3d, animation
3d: 3d animation, cgi, sfm, blender
cgi: 3d, animation
hmv: hentai music video, pmv
pmv: porn music video, music video, compilation
cmv: compilation
comp: compilation
of: onlyfans
ofs: onlyfans
ig: instagram model
jo: jerk off, masturbation
wank: masturbation, jerk off
fap: masturbation, jerk off
ff: fisting
dt: deepthroat, deep throat
sph: small penis humiliation
cbt: cock and ball torture
ruined: ruined orgasm
fd: femdom
gb: gangbang
bts: behind the scenes
rp: roleplay
cnc: roleplay, rough
nsfw: porn, nude
xxx: porn
irl: real, amateur
oc: original character
hd: high definition
4k: ultra hd, 4k
vr: virtual reality, 180, 360
nn: non nude, tease
wam: wet and messy, messy
tf: transformation

# acts
blowjob: oral, blow job, sucking, fellatio
blow job: blowjob
oral: blowjob, cunnilingus, licking, oral sex
fellatio: blowjob
cunnilingus: pussy licking, eating pussy, oral
eating pussy: cunnilingus, pussy licking
pussy eating: cunnilingus, pussy licking
face sitting: facesitting, face sit
facesitting: face sitting, smothering
face fuck: facefuck, throat fuck, deepthroat
throat fuck: deepthroat, face fuck
throatpie: deepthroat, cum in throat
sloppy: messy, sloppy blowjob, drool
handjob: hand job, jerking, stroking
footjob: foot job, feet
titjob: titfuck, tit fuck, boob job, paizuri
titfuck: titjob
boobjob: titjob
rimming: rimjob, ass licking, anilingus
rimjob: rimming
anilingus: rimming
anal: ass fuck, anal sex, butt fuck, sodomy
assfuck: anal
buttfuck: anal
butt sex: anal
creampie: internal cumshot, cum inside, nakadashi
anal creampie: creampie, anal
cumshot: cum shot, cum, facial, jizz
cum shot: cumshot
facial: cum on face, cumshot
bukkake: facial, group, cum
cum swap: snowball, cum swapping
snowball: cum swap, snowballing
swallow: cum swallow, swallowing, cum in mouth
squirt: squirting, female ejaculation, gush
squirting: squirt
fisting: fist, fisted
pegging: strapon, femdom
strapon: strap on, pegging
strap on: strapon
69: sixty nine, oral
scissoring: tribbing, lesbian
tribbing: scissoring
fingering: finger, fingered
masturbation: solo, masturbating, touching herself, jerking off
solo: masturbation, solo girl
dildo: toy, sex toy, dildo riding
vibrator: toy, hitachi, magic wand
toys: sex toy, dildo, vibrator
riding: cowgirl, on top
cowgirl: riding, reverse cowgirl
reverse cowgirl: cowgirl, riding
doggy: doggystyle, doggy style, from behind
doggystyle: doggy
missionary: missionary position
spooning: spoon
standing: standing sex
69ing: 69
edging: tease, denial
tease: teasing, striptease
strip: striptease, stripping, undressing
striptease: strip, stripper
lap dance: lapdance, grinding
grinding: dry humping, lap dance
dry humping: grinding
kissing: kiss, making out
making out: kissing, passionate
spanking: spank, spanked
choking: choke, rough
gagging: gag, deepthroat
deepthroat: deep throat, throat fuck, gagging
deep throat: deepthroat
gangbang: gang bang, group, orgy
gang bang: gangbang
orgy: group sex, gangbang, party
group: group sex, orgy, threesome
threesome: 3some, three way, mmf, ffm
foursome: 4some, group
gloryhole: glory hole
glory hole: gloryhole
cuckold: cuck, hotwife, wife sharing
cuck: cuckold
hotwife: cuckold, wife sharing, swinger
swingers: swinger, wife swap, swapping
wife swap: swingers, swapping
cheating: cheat, unfaithful, affair
affair: cheating
massage: oil, massage parlor, rubdown
nuru: massage, oil
oiled: oil, oily, massage
bondage: tied, rope, bound, restraint
shibari: rope bondage, bondage, rope
tied up: bondage, tied
domination: dominant, dom, femdom, maledom
submission: submissive, sub, slave
femdom: female domination, mistress, dominatrix
mistress: femdom, dominatrix
dominatrix: femdom, mistress
maledom: male domination, dominant
humiliation: degradation, humiliated
worship: foot worship, body worship
foot worship: feet, foot fetish
smothering: face sitting
breeding: creampie, impregnation
cumming: orgasm, cum
orgasm: cumming, climax, orgasms
multiple orgasms: orgasm
ruined orgasm: orgasm denial
licking: lick, oral
sucking: blowjob, suck
fucking: sex, hardcore
sex: fucking, hardcore, intercourse
hardcore: rough, hard, intense
rough: rough sex, hardcore, aggressive
gentle: sensual, slow, soft
lovemaking: sensual, romantic, passionate
sensual: romantic, passionate, intimate, slow
passionate: romantic, sensual, intense
romantic: sensual, passionate, couple
quickie: quick, fast
pissing: pee, golden shower, watersports
watersports: pissing, pee
pee: pissing
farting: fart
spitting: spit
lactation: lactating, breast milk, milking
lactating: lactation
milking: lactation, prostate
prostate: prostate massage, milking
sounding: urethral
tickling: tickle
cosplay: costume, cosplayer
roleplay: role play, fantasy, scenario
casting: audition, casting couch, interview
interview: casting
audition: casting
compilation: comp, compilation video, best of
pmv: porn music video
hypno: hypnosis, trance
hypnosis: hypno
joi game: joi
tribute: cum tribute

# people and bodies
big tits: busty, big boobs, big breasts, huge tits, large breasts, oppai
big boobs: big tits
big breasts: big tits
huge tits: big tits
busty: big tits
natural tits: natural, real tits, natural boobs
natural: natural tits, natural body
small tits: tiny tits, small boobs, petite
tiny tits: small tits
small boobs: small tits
fake tits: implants, fake boobs, silicone
big ass: booty, phat ass, thick, bubble butt, big butt
big butt: big ass
booty: big ass, ass
bubble butt: big ass
phat ass: big ass
thick: curvy, thicc, big ass, voluptuous
thicc: thick, curvy
curvy: thick, voluptuous, hourglass
voluptuous: curvy
chubby: bbw, plump, chunky
plump: chubby, bbw
fat: bbw, chubby
skinny: slim, petite, thin
slim: skinny, petite
thin: skinny
petite: small, slim, tiny
tiny: petite
tall: long legs, amazon
short: petite
fit: athletic, toned, fitness, muscular
athletic: fit
muscular: muscle, buff, fit, abs
muscle: muscular
bodybuilder: muscular, muscle
abs: muscular, fit
hairy: hairy pussy, bush, natural, unshaved
bush: hairy
unshaved: hairy
shaved: shaved pussy, bald, smooth
tattoo: tattooed, tattoos, inked
tattooed: tattoo
inked: tattoo
pierced: piercing, piercings
piercing: pierced
redhead: ginger, red hair, red head
ginger: redhead
red hair: redhead
blonde: blond
blond: blonde
brunette: brown hair, dark hair
black hair: brunette
glasses: nerd, specs
nerd: glasses, geek
goth: gothic, alt, emo
emo: goth, alt
alt: alternative, goth, tattoo
punk: alt
hippie: natural
mature: older, milf, cougar, experienced
older: mature
cougar: milf, mature
granny: gilf, old, mature
grandma: granny
mom: milf, mother, mommy
mommy: mom, milf
stepmom: step mom, stepmother, milf
step mom: stepmom
stepsister: step sister, stepsis
stepsis: stepsister
step sister: stepsister
stepbro: step brother, stepbrother
stepdad: step dad, stepfather, daddy
step dad: stepdad
daddy: dad, older man, dilf
wife: married, housewife, hotwife
housewife: wife, homemaker
girlfriend: gf, couple
boyfriend: bf
couple: real couple, amateur couple, lovers
amateur: homemade, real, amateur couple
homemade: amateur
pornstar: porn star, star
camgirl: webcam, cam, camming
webcam: cam, camgirl, live
cam: webcam
stripper: strip club, striptease
nurse: medical, uniform
doctor: medical, exam
teacher: professor, classroom
secretary: office, boss
boss: office, secretary
maid: french maid, uniform
cheerleader: uniform
babysitter: nanny
nanny: babysitter
yoga: flexible, yoga pants
flexible: yoga, gymnast, splits
gymnast: flexible
latina: latin, hispanic, mexican, colombian
latin: latina
hispanic: latina
ebony: black, african
black: ebony
asian: japanese, chinese, korean, thai, filipina
japanese: jav, japan, asian
chinese: china, asian
korean: korea, asian
thai: thailand, asian
filipina: pinay, philippines, asian
pinay: filipina
vietnamese: vietnam, asian
indian: desi, india, bhabhi
desi: indian
arab: arabic, middle eastern
middle eastern: arab
persian: iranian, middle eastern
russian: russia, european
european: euro
euro: european
german: germany, deutsch
french: france
british: uk, english
czech: czech republic, european
brazilian: brazil, latina
colombian: colombia, latina
mexican: mexico, latina
white: caucasian
interracial: ir, bbc, mixed race
trans: transgender, tgirl, ts, shemale, transsexual
transgender: trans
shemale: trans
futa: futanari, dickgirl
futanari: futa
femboy: crossdresser, sissy, trap
sissy: femboy, crossdresser
crossdresser: crossdressing, femboy
gay: men, male, gay sex
lesbian: lesbians, girl on girl, lesbo, sapphic
lesbo: lesbian
girl on girl: lesbian
sapphic: lesbian
bisexual: bi
bi: bisexual
twink: gay, slim
bear: gay, hairy
straight: couple

# clothing and things
lingerie: underwear, bra, panties
panties: underwear, lingerie
stockings: nylons, thigh highs, pantyhose
nylons: stockings, pantyhose
pantyhose: tights, nylons
tights: pantyhose
heels: high heels, stilettos
high heels: heels
latex: rubber, pvc, catsuit
rubber: latex
leather: fetish
uniform: cosplay
yoga pants: leggings, tight pants
leggings: yoga pants
bikini: swimsuit, beach
swimsuit: bikini
dress: skirt
skirt: miniskirt
corset: lingerie
collar: bdsm, submission
gag: ball gag, gagging
blindfold: blindfolded
handcuffs: cuffs, bondage
feet: foot fetish, toes, soles, foot
foot: feet
toes: feet
soles: feet
legs: long legs
armpits: armpit
belly: tummy, belly button
pregnant: preggo, pregnancy
preggo: pregnant

# places and scenarios
outdoor: outside, outdoors, nature, public
outside: outdoor
outdoors: outdoor
public: outdoor, exhibitionist, flashing, risky
flashing: public, exhibitionist
exhibitionist: public, flashing
beach: outdoor, bikini, nude beach
nude beach: nudist, beach
nudist: naturist, nude
car: car sex, backseat
backseat: car
shower: bath, wet, bathroom
bath: bathtub, shower
bathroom: shower
pool: swimming pool, poolside
office: boss, secretary, work
kitchen: home
couch: sofa, living room
sofa: couch
bed: bedroom
bedroom: bed
hotel: hotel room
gym: workout, fitness, sports
workout: gym, fitness
party: orgy, group
club: party, nightclub
camping: outdoor, tent
forest: outdoor, woods
woods: forest, outdoor
sauna: steam
locker room: gym
classroom: teacher
library: books
dorm: college
college: dorm, university, coed
coed: college
first time: debut, first, amateur
caught: busted, caught in the act
morning: wake up
wake up: morning
vacation: holiday, travel
holiday: vacation
two girls: lesbian, threesome, girl on girl, ffm
two guys: threesome, mmf, double penetration
three girls: lesbian, foursome, group
two women: lesbian, threesome
girls: lesbian
couch sex: couch
taboo: family roleplay, stepmom, stepsister
neighbor: neighbour
neighbour: neighbor
delivery: pizza
landlord: rent
stranger: hookup, pickup
hookup: stranger, tinder
pickup: hookup, stranger
tinder: hookup
blind date: date
date: dating

# styles and genres
hentai: anime, cartoon, manga
anime: hentai, cartoon
cartoon: animation, hentai, animated
animation: animated, cartoon, 3d
manga: doujin, doujinshi, hentai
doujin: doujinshi, manga
doujinshi: doujin
comic: comics, manga
furry: anthro, yiff
anthro: furry
yiff: furry
monster: monster girl, tentacle
monster girl: monster
tentacle: tentacles, monster
elf: fantasy
fantasy: elf, roleplay
ai: ai generated, ai art
ai generated: ai
rule34: rule 34, parody
parody: rule34
vintage: retro, classic, 70s, 80s
retro: vintage
classic: vintage
artistic: art, erotic
erotic: sensual, artistic
softcore: erotic, sensual
glamour: glam, model
fetish: kink
kink: fetish, kinky
kinky: kink
taboo roleplay: taboo
funny: humor, fails
music: pmv
slow motion: slowmo
close up: closeup
closeup: close up

# moods and descriptions
hot: sexy
sexy: hot
cute: adorable, sweet
beautiful: gorgeous, pretty
gorgeous: beautiful
pretty: beautiful
wild: crazy, intense
intense: hardcore
naughty: dirty, slutty
dirty: naughty, dirty talk
dirty talk: talking dirty, dirty talking
moaning: moans, loud
loud: moaning, screaming
quiet: silent
real: amateur, real couple, homemade
shy: first time, nervous
horny: hot
slutty: slut
slut: slutty, whore
whore: slut

# other languages
oppai: big tits
kyonyu: big tits
bakunyu: huge tits
nakadashi: creampie
paizuri: titjob
fera: blowjob
gyaru: gal, tanned
hitozuma: wife, married
jukujo: mature, milf
omorashi: pee, wetting
ecchi: hentai, lewd
ahegao: orgasm face
tetas: tits, big tits
culo: ass
culona: big ass
madura: mature, milf
maduras: mature
casera: homemade, amateur
casero: homemade, amateur
mamada: blowjob
corrida: cumshot
trio: threesome
lesbianas: lesbian
rubia: blonde
morena: brunette
pelirroja: redhead
gorda: bbw
esposa: wife
infiel: cheating
puta: slut
sexo: sex
seins: tits, big tits
cul: ass
salope: slut
amatrice: amateur
fellation: blowjob
sodomie: anal
rousse: redhead
brune: brunette
femme: wife, woman
plan a trois: threesome
titten: tits, big tits
arsch: ass
reif: mature
oma: granny
dreier: threesome
blasen: blowjob
deutsch: german
hausfrau: housewife
rothaarig: redhead
bunda: ass
peitos: tits
gostosa: hot
tette: tits
pompino: blowjob
matura: mature
bhabhi: indian, desi, wife
russkoe: russian
domashnee: homemade, russian

# more acts, kinks and terms
blowbang: blowjob, group
double blowjob: blowjob, threesome
sloppy head: sloppy, blowjob
head: blowjob, oral
throating: deepthroat
balls deep: deep, hardcore
creampie compilation: creampie, compilation
cumshot compilation: cumshot, compilation
cum on tits: cumshot, tits
cum on ass: cumshot, ass
cum on feet: cumshot, feet
pull out: cumshot
huge cumshot: cumshot
messy: sloppy, wet and messy
drool: sloppy, spit
spit roast: threesome, mmf
eiffel tower: threesome, mmf
train: gangbang
reverse gangbang: group, orgy
lesbian strapon: strapon, lesbian
tribadism: scissoring
boob sucking: breast sucking, tits
nipple play: nipples
nipples: nipple, tits
puffy nipples: nipples
big nipples: nipples
pussy: vagina, pussy licking
big dick: big cock, huge cock, monster cock
big cock: big dick
huge cock: big dick
monster cock: big dick
small dick: small penis
uncut: foreskin, uncircumcised
bulge: big dick
cock worship: blowjob, worship
ball sucking: balls, licking
balls: ball sucking
thighs: thick thighs, legs
thigh job: thighjob
thighjob: thigh job
armpit: armpits
navel: belly
butthole: anus, asshole
gape: gaping, anal
gaping: gape, anal
prolapse: gaping
anal toys: anal, toys
butt plug: plug, anal toys
plug: butt plug
anal beads: anal toys
fucking machine: machine, toys
sybian: toys, riding
magic wand: vibrator, hitachi
hitachi: magic wand, vibrator
remote vibrator: vibrator, public
chastity: chastity cage, denial
orgasm denial: edging, denial
mutual masturbation: masturbation, couple
jerking: masturbation, handjob
stroking: handjob, masturbation
cumming together: orgasm, couple
moaning orgasm: orgasm, moaning
shaking orgasm: orgasm
real orgasm: orgasm, amateur
female orgasm: orgasm
male orgasm: cumshot
loud moaning: moaning
dirty talking: dirty talk
roleplay sex: roleplay
fantasy roleplay: roleplay, fantasy
nurse roleplay: nurse
teacher roleplay: teacher
boss roleplay: boss, office
maid roleplay: maid
stepfamily: taboo
step fantasy: taboo
sugar daddy: older man, daddy
age gap: older man
older woman: mature, milf
older man: dilf, mature man
cougar sex: cougar
virgin: first time
debut: first time
first anal: anal, first time
first lesbian: lesbian, first time
exam: doctor
gyno: doctor, exam
spa: massage
happy ending: massage, handjob
public sex: public, outdoor
caught masturbating: caught, masturbation
voyeur roleplay: roleplay
exhibitionism: exhibitionist
nude: naked
naked: nude
topless: tits
bottomless: pussy
see through: sheer
sheer: see through
wet: shower, pool
oil: oiled
bubble bath: bath
hot tub: jacuzzi, pool
jacuzzi: hot tub
balcony: outdoor
rooftop: outdoor
park: outdoor, public
train sex: public
plane: public
elevator: public
fitting room: changing room, public
changing room: fitting room
stairs: home
garage: home
barn: outdoor, farm
farm: outdoor
night: dark
sunrise: morning
after party: party
festival: party, public
bachelor party: party, stripper
bachelorette: party, stripper
cosplayer: cosplay
superhero: cosplay
princess: cosplay, fantasy
witch: cosplay, fantasy
vampire: fantasy
demon: fantasy, monster
succubus: demon, fantasy
alien: monster, fantasy
robot: android
android: robot
mermaid: fantasy
catgirl: neko, cosplay
neko: catgirl
bunny: bunny girl, cosplay
bunny girl: bunny
kitsune: fox girl
fox girl: kitsune
dragon: monster, fantasy
orc: monster, fantasy
goblin: monster
slime: monster
gamer: gaming, gamer girl
gamer girl: gamer
streamer: gamer, webcam
egirl: alt, gamer girl
tomboy: short hair
short hair: pixie cut
long hair: hair
braids: hair
ponytail: hair
curly hair: curly
dreadlocks: hair
bald: shaved
freckles: redhead
dimples: cute
tan: tanned, tan lines
tan lines: tan, bikini
tanned: tan
pale: white
olive skin: tan
dark skin: ebony

# emoji
🍑: ass, big ass, booty
🍆: dick, cock, big dick
💦: cumshot, cum, squirt
👅: licking, oral
🍒: tits
🍈: tits, big tits
👄: blowjob, lips
💋: kissing
🦶: feet
👠: heels
🐙: tentacle
👭: lesbian
👬: gay
🌈: gay
🔥: hot
😈: naughty, kinky
⛓: bondage
🩲: underwear
👙: bikini
"""

    /** Term → meanings, both lowercase and letters, digits and spaces only (emoji kept as typed). */
    val entries: Map<String, List<String>> = parse(RAW)

    /** Every word the dictionary knows, for typo correction. */
    val words: Set<String> = buildSet {
        for ((k, v) in entries) {
            k.split(' ').filter { it.length >= 3 }.forEach(::add)
            v.forEach { m -> m.split(' ').filter { it.length >= 3 }.forEach(::add) }
        }
    }

    /** The longest term is this many words. */
    val longestTerm: Int = entries.keys.maxOf { it.split(' ').size }

    fun meanings(term: String): List<String> = entries[term].orEmpty()

    private fun parse(raw: String): Map<String, List<String>> {
        val out = LinkedHashMap<String, MutableList<String>>()
        for (line in raw.lineSequence()) {
            val t = line.trim()
            if (t.isEmpty() || t.startsWith("#")) continue
            val colon = t.indexOf(':')
            if (colon <= 0) continue
            val key = QueryPlan.clean(t.substring(0, colon))
            if (key.isEmpty()) continue
            val values = t.substring(colon + 1).split(',').map { QueryPlan.clean(it) }.filter { it.isNotEmpty() && it != key }
            val list = out.getOrPut(key) { ArrayList() }
            values.forEach { if (it !in list) list += it }
        }
        return out
    }
}
