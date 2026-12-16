# Private Feed — critique (v6.30, 15 Dec 2026)

Read for this: the whole source tree (156 Kotlin files, ~40,000 lines including tests), the build files, both workflows, the manifest, README, SOURCES.md, CHANGELOG (325 versions) and the last 200 commits. Also checked: the last 15 CI runs, the published releases, and the screenshots the CI emulator takes of every screen.

## Verdict in one paragraph

This is not a broken app. It is a large, working app (the last emulator run passed all 13 instrumented tests) with a well-tested core: the site parsers, the minors filter, the recommendation engine, the player pool and the caches are good engineering. Its real problems sit around that core: **how it is signed and published** (the most serious), **how the UI layer is built** (a few giant files talking through two dozen global singletons), **how much it does** (325 releases of features stacked into one screen), and **slow, fragile CI**. A ground-up rewrite would throw away the part that works to fix the parts that don't. The plan at the end replaces the UI/state layer and the release pipeline, and keeps the tested core.

---

## 1. Feature inventory (parity checklist)

Status: ✅ works · ⚠️ works with caveats · ❌ broken / dead

### Feed
| Feature | Status |
|---|---|
| Vertical swipe feed, 4 modes: For You, Following, Live, Latest | ✅ |
| Fast first screen from the last session's unshown posts (PoolCache, 6 h) | ✅ |
| Video (HLS/MP4, up to 4K), images, GIFs, galleries, comics in one pager | ✅ |
| Gestures: tap pause, double-tap like, hold right side 2×, hold for menu, swipe left creator, swipe right save, pinch zoom/Wall, two-finger tap sound, three-finger panic, edge double-tap skip, edge slide brightness/volume | ⚠️ many overlap; see §2.5 |
| Hold menu: why it's here, not interested, hide tag/creator/site, open/copy link, report, loop a part, save frame, sleep timer, feel the sound, dim, take 20 for the road, comments (Reddit), incognito, more like this, hands-free, clean screen, cast, add to collection, export to Downloads | ✅ (≈20 actions) |
| Hands-free auto-advance | ✅ |
| Scrub bar with scene cuts, previews, rewinds → auto-moments | ✅ |
| Resume long videos, skip intros, smart volume, loop short clips | ✅ |
| Sharper copy (same upload in HD from another site), longer version | ✅ |
| Picture-in-picture, cast to TV (Chromecast) | ⚠️ cast fails for sites that only serve their own pages (documented) |
| Steer in words, This or That, mood dial, taste codes | ✅ |
| Wall (grid) view, Live grids | ✅ |
| Share-to-app: plays any shared link | ⚠️ the emulator screenshot for this step is a 0-byte file, so it isn't visually verified |

### Search & discovery
| Feature | Status |
|---|---|
| Search every source at once, streaming results, filters (type, length, source, HD only) | ✅ |
| Combos (`pov + redhead -toys`), did-you-mean, typeahead with site suggestions | ✅ |
| Discover rows (continue, top on sites, people you watch, often with, photo sets, rediscover saved, watch later, clips, creators for you, taste rows), Surprise me, Spotlight | ✅ |
| Performer recognition, performer pages, co-star graph, follow performer, faces as avatars | ✅ |
| Site pages, tag pages with related tags, creator pages with newest/longest/not-watched | ✅ |
| Follow a search | ✅ |

### Library
| Feature | Status |
|---|---|
| Saved, Liked, History (by day), Following; Find, Play all, Shuffle | ✅ |
| Collections, secret collections (`.name`), smart folders, week recap | ✅ |
| Offline copies of saved posts (videos on Wi-Fi), "take 20 for the road" | ✅ |

### Sources
| Source | Status |
|---|---|
| 49 tube sites, each switchable | ⚠️ inherently fragile scraping; Porntrex often blocked by its bot check |
| Live cams (CamSoda, Cam4, Flirt4Free) | ✅ |
| RedGIFs, Reddit (RSS), image boards (Gelbooru, Rule34, e621, Danbooru-style), Derpibooru/Furbooru, Mastodon, Coomer/Kemono, nhentai + 5 comic sites, BabeSource photo sets | ✅ (see §2.9 on Coomer/Kemono) |
| User-added RSS, direct links, Generic JSON mapper, local folder | ✅ |
| OAuth "API source" adapter | ❌ dead: needs six repo secrets that aren't set, so it never appears |
| Source health check, auto-skip of failing sites, encrypted DNS fallback, proxy (Orbot/HTTP/SOCKS) | ✅ |

### Privacy & security
| Feature | Status |
|---|---|
| Age gate | ✅ |
| PIN + biometric lock, lockout, wrong-PIN alert, emergency wipe PIN, calculator lock | ✅ |
| FLAG_SECURE always on, hide from recents, launcher disguise (Notes/Calculator/Browser), flip/shake to hide, Lock tile | ✅ |
| SQLCipher-encrypted database, private/incognito modes, blur previews | ✅ |
| Weekly encrypted backup to a chosen folder, settings export | ✅ |

### Settings, updates, diagnostics
| Feature | Status |
|---|---|
| ~50 settings across Feed, Look, Playback, Storage, Privacy, Network, Backup | ⚠️ too many; see §2.5 |
| Your taste screen (taste map, interests by time of day), Hidden & blocked | ✅ |
| Self-update from GitHub Releases with signature check, background worker | ⚠️ the signature check protects nothing; see §2.1 |
| Crash log in Settings → Help | ⚠️ last crash only, never offered on next launch, no non-fatal log |
| Data saver, battery saver, break reminder, weekly mix, "ready when you are" prefetch | ✅ |

---

## 2. What's wrong

Ordered by how much it hurts you.

### 2.1 The installed app is signed with a public key — **high**
- **What:** no signing secrets are set, so CI publishes the `sideload` build: app id `dev.pfeed.debug`, signed with `keystore/pfeed.jks`, whose file *and password* are committed to this public repo. The real `release` build (`dev.pfeed`) has never been shipped.
- **Why it matters:** anyone can build an APK that your phone accepts as an update of this app and that can read its data. The updater's "same signature" check passes for any APK signed with that key, so it proves nothing.
- **Root cause:** the key was committed early so updates would install over each other, and the repo was later made public (the README still says "keep the repository private").
- **Fixing it costs one reinstall:** a new key means Android treats it as a different app. The app already has encrypted backup and restore, so data can be carried across.

### 2.2 The repo is public — **high (privacy)**
- **What:** the repo, its release APKs and 325 changelog entries describing exactly what the app shows are public under your GitHub name.
- **Root cause:** the auto-updater reads `releases/latest` without a token, which only works on a public repo.
- **Fix:** make it private and bake a read-only update token into the build (your standard setup for private repos). That's your call, because it needs a token from you.

### 2.3 UI built as a few giant files plus global singletons — **medium (it's why changes keep breaking things)**
- **What:** `FeedScreen.kt` is 2,641 lines, `SearchScreen.kt` 1,942, `FeedViewModel.kt` 1,510 (about 80 public functions and a dozen public `MutableStateFlow`s). About 25 top-level `object`s hold mutable state and act as event buses between screens: `HandsFree`, `SleepTimer`, `SeekRequest`, `LoopPart`, `FrameGrab`, `VolumeKeys.turner` (a lambda that captures a composition), `SharedLink`, `OpenFeedMode`, `Pip`, `Dimmer`…
- **Why it hurts:** this state lives outside any lifecycle, isn't saved across process death, can't be unit-tested, and any screen can change it. It's also the source of "fix 5.xx compile" commits: every feature touches the same three files.
- **Root cause:** 325 incremental feature rounds, each adding a little to the existing files instead of new components.

### 2.4 Your place in the feed doesn't survive process death — **medium**
- **What:** the feed list only lives in memory. If Android kills the app in the background (common when a video app is backgrounded), you come back to a freshly ranked feed at the top, not to the post you were on. Filters on tag/creator pages are saved; the main feed position isn't.
- **Root cause:** `items` lives only in the ViewModel. PoolCache stores *unshown* posts for a quick first screen, never the current window.

### 2.5 Too much, in one place — **medium (UX, ADHD/OCD-friendliness)**
- ≈20 hold-menu actions, ~50 settings, 4 feed modes, 12+ gestures, 9+ Discover rows. Several gestures compete for the same touch (pinch zoom vs pinch-to-Wall, edge double-tap vs double-tap like, edge slides vs swipes).
- The first-run gesture card covers the first post. On a 360dp screen (CI screenshots), the "Following" tab label is clipped under the grid icon, filter chips and Settings section chips run off the edge, and "29 results · still searching…" wraps into a narrow column.
- **Root cause:** every release added a feature; none removed or regrouped one.

### 2.6 Database has no migration baseline — **medium (a data-loss trap)**
- **What:** still `version = 1` after 325 releases, `exportSchema = true` but `app/schemas/` was never committed. Almost everything is stored as JSON text blobs, and unrelated key/value data (feed cache, booru keys) is stored in the `credentials` table.
- **Why it hurts:** the first real schema change has nothing to migrate from. The blob design dodged migrations so far, at the cost of never being able to query or index the data.

### 2.7 Test hooks in production code — **low**
- `MainActivity` injects 15 dependencies only so the emulator test can reach them. `PoolCache.enabled` is a static test switch. Any app can launch the exported launcher alias with `dev.pfeed.ADULT_CONFIRMED=true` and skip the age gate.
- `onUserLeaveHint` calls `runBlocking` on the main thread to read DataStore (small ANR risk on a busy phone).

### 2.8 CI is slow and loses releases — **medium**
- 20–26 minutes per push: three full Gradle builds (debug, release, sideload), lint, and an emulator job. `--refresh-dependencies` on every run throws away the dependency cache.
- `cancel-in-progress` plus quick successive pushes means a cancelled run never publishes (6.29 was never released).
- Release notes depend on a hand-written CHANGELOG entry matching `versionName` exactly.
- `probe.yml` runs arbitrary Python passed in as a workflow input. Only people with write access can trigger it, but it's an open door.

### 2.9 Sources that redistribute paid creator content — **flag**
- Coomer/Kemono mirror creators' paywalled posts without their consent. Everything else is either the site's own public listing or user-uploaded tube content. Worth deciding whether you want that source on.

### 2.10 Diagnostics are thin — **low**
- Only the last crash is kept, it's never offered on the next launch, and non-fatal errors (a source failing, a video refusing to play) aren't logged anywhere you can copy.

---

## 3. What's worth keeping

- **All the site adapters and parsers** (`source/**`), each with unit tests against real page snippets. This is the hardest-won part of the app.
- **The minors filter** and the always-on adult-only filtering.
- **The recommendation stack** (`domain/reco/**`): taste engine, ranker, spread rules, dedup, same-scene matching, with its simulation tests.
- **PlayerPool** (fixed decoder pool, no leaked players), **MediaCache**, **Preloader**, **PoolCache** idea, image-memory cap.
- **The privacy feature set** (lock, calculator lock, disguise, panic, FLAG_SECURE, SQLCipher) and the backup/export.
- **The emulator smoke test with monkey + heap + frame stats**: a better safety net than most apps have.
- **Visual identity:** dark, coral-pink brand colour, Plus Jakarta Sans. It reads as deliberate.

---

## 4. Plan

### Recommended: rebuild the app shell, keep the core
1. **Release pipeline first.** New permanent release key in GitHub secrets, app id `dev.pfeed`, private repo with a baked read-only update token, one optimized build per push (≈8–10 min), unit tests as a gate, emulator run on a schedule/PR rather than every push, release notes from commits. The first install is a one-time switch: back up in the old app → install the new one → restore. After that it never happens again.
2. **New UI/state layer.** One immutable `UiState` per screen; feature components in their own files (player overlay, hold menu, scrub bar, comic reader, hands-free…); the global singletons replaced by a `PlaybackSession` owned by the activity and scoped state holders. Feed window + position persisted so process death lands you on the same post.
3. **Room schema v2** with exported schemas and a written, tested migration from v1; key/value data moved out of `credentials`.
4. **Declutter:** hold menu down to ~6 top actions with "More"; settings regrouped into 5 sections with search; gesture conflicts removed; first-run tips shown one at a time beside the content, not over it.
5. **Diagnostics:** rolling error log (crashes + non-fatal), offered on the next launch after a crash, one-tap copy.
6. Keep `source/**`, `domain/**`, `player/**` and their tests as they are.

### Alternative: full from-scratch rewrite
Everything above plus re-implementing the 49 site adapters, the taste engine and ~20 hold-menu features. Weeks of work and a long period where the new app does less than the old one. Not recommended.

---

## 5. What 7.0 changed (rebuild of the shell, core kept)

Decision taken with the owner: keep the existing signing key (the new build installs over the current app with no data loss), keep the repo public, rebuild the shell around the tested core.

| Critique point | 7.0 |
|---|---|
| 2.1 Public signing key | **Kept by choice.** Rotating needs a one-time reinstall; still recommended. |
| 2.2 Public repo | **Kept by choice.** |
| 2.3 Giant files, global singletons | `FeedScreen.kt` split into six focused files (2,641 → ~1,000 lines for the screen itself). Test-only fields moved out of `MainActivity` into a Hilt entry point. The session-wide playback switches (hands-free, sleep timer, loop/clip requests…) were checked one by one: each is cleared after use, so they stay as they are. |
| 2.4 Place lost on process death | Fixed: the main feed's window and position, and every viewer / "more like this" list, are kept in the database and restored. |
| 2.5 Too much in one place | Hold menu: everyday actions first, the rest folded into three groups. Playback settings fold 11 finer options behind one row. Gesture tips are one small pill at a time. Feed tabs no longer slide under the icons. Search's count stays on one line. On reading the gesture code, the conflicts it seemed to have (pinch zoom vs Wall, edge taps vs double-tap) are already arbitrated, so they were left alone. |
| 2.6 No migration baseline | Schemas exported and committed; database v2 with a written migration and an emulator `MigrationTest`; no destructive fallback. Key/value state moved to its own `kv` table. |
| 2.7 Test hooks, main-thread disk read | Fixed (entry point; PiP setting mirrored instead of `runBlocking`). The age-gate test extra stays: it only skips a confirmation the user already gave, behind the app lock. |
| 2.8 Slow CI, lost releases | Build job ~7 min (one optimized build instead of three, no forced dependency refresh); emulator job unchanged. `main` runs queue instead of cancelling; release notes fall back to commit messages. |
| 2.10 Thin diagnostics | Rolling problem log (sources, playback, updates) plus last crash; offered once on the next launch after a crash; copy/share from Settings → Help → Diagnostics. Links are reduced to their site. |
| Offline | A quiet "Offline" mark on the feed; loaded posts keep playing. |

**Found after 7.0 (cycle 2):** web pages were parsed on the main thread whenever a screen's ViewModel called a source directly (stream resolving, Discover rows, "longer / sharper copy" lookups, live checks). On a slow phone that freezes the screen; the monkey test caught one ANR from it. Fixed in 7.2.
