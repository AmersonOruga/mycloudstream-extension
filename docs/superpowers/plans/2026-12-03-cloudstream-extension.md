# Personal CloudStream Extension Implementation Plan

> **For agentic workers:** REQUIRED SUB-SKILL: Use superpowers:subagent-driven-development (recommended) or superpowers:executing-plans to implement this plan task-by-task. Steps use checkbox (`- [ ]`) syntax for tracking.

**Goal:** Build a personal CloudStream 3 extension repository at `/home/amerson/Projects/cloudstream-extension/` following `https://recloudstream.github.io/csdocs/devs/gettingstarted/`, containing all reachable, non-Cloudflare-blocked YarrList sites that match English-only Movies/TV and English-dub-only Anime.

**Architecture:** Standard CloudStream 3 Kotlin/Gradle multi-plugin repository (`com.lagradost.cloudstream3.gradle`) with `repo.json` for personal installation. A recon script classifies all 61 YarrList sites first; each passing site gets a `MainAPI` provider enforcing English-only or `DubStatus.Dubbed`-only filtering.

**Tech Stack:** Kotlin, Gradle (`com.lagradost.cloudstream3.gradle`), Jsoup, CloudStream 3 API, Python 3 (for YarrList recon).

**Spec:** [2026-12-03-cloudstream-extension-design.md](file:///home/amerson/Projects/cloudstream-extension/docs/superpowers/specs/2026-12-03-cloudstream-extension-design.md)

## Global Constraints
- Follow official CloudStream 3 extension docs: `https://recloudstream.github.io/csdocs/devs/gettingstarted/`.
- Movies & TV Series: English-only.
- Anime: English dub only (`DubStatus.Dubbed`; exclude sub-only entries).
- Include all YarrList sites that pass reachability, non-Cloudflare, and language/dub filters.

## Review Focus
- Sub-only anime episodes leaking into dub-only providers when a site mixes sub and dub on the same page.
- Non-English movies/TV entries leaking into search or home pages.
- Sites behind Cloudflare or JS-only SPAs failing silently instead of being excluded during recon.
- Broken `repo.json` / `plugins.json` URLs or missing `.cs3` build artifacts.
- Gradle build failures due to mismatched CloudStream3 / Android SDK versions.

---

### Task 1: Scaffold CloudStream 3 Plugin Repository

**Files:**
- Create: `build.gradle.kts`, `settings.gradle.kts`, `gradle.properties`, `repo.json` (from official CloudStream plugin template)

- [ ] **Step 1: Clone or initialize from the official CloudStream plugin template**
  Check `https://recloudstream.github.io/csdocs/devs/gettingstarted/plugin-template/` for the official template repo URL and copy its Gradle/repo structure into `/home/amerson/Projects/cloudstream-extension/`.
- [ ] **Step 2: Configure `repo.json` and `build.gradle.kts` for personal use**
  Set `name`, `description`, and `manifestVersion = 1` in `repo.json`.
- [ ] **Step 3: Verify Gradle wrapper works**
  Run: `./gradlew tasks`
  Expected: Exit code 0, CloudStream tasks (`make`, `deployWithAdb`, etc.) listed.
- [ ] **Step 4: Commit**
  `git add -A && git commit -m "chore: scaffold CloudStream 3 plugin repository"`

---

### Task 2: Deep Recon & Classification of All 61 YarrList Sites

**Files:**
- Create: `scripts/recon_yarrlist.py`
- Create: `docs/superpowers/specs/yarrlist-filtered.json`

- [ ] **Step 1: Write `scripts/recon_yarrlist.py`**
  Fetch `https://yarrlist.net/movies-and-tv-shows` and `https://yarrlist.net/anime-list`, probe each site for HTTP 200, absence of Cloudflare challenge, English-only / English-dub indicators, and whether it serves scrapeable HTML/JSON.
- [ ] **Step 2: Run recon and save `docs/superpowers/specs/yarrlist-filtered.json`**
  Run: `python3 scripts/recon_yarrlist.py`
  Expected: JSON output categorizing passing Movie/TV and Anime-Dub sites.
- [ ] **Step 3: Commit**
  `git add scripts/recon_yarrlist.py docs/superpowers/specs/yarrlist-filtered.json && git commit -m "chore: add YarrList recon and filtered site list"`

---

### Task 3: Shared Filtering Helpers

**Files:**
- Create: `shared/src/main/kotlin/com/personal/FilterUtils.kt` (or per-provider helper)
- Test: `shared/src/test/kotlin/com/personal/FilterUtilsTest.kt`

- [ ] **Step 1: Write failing unit tests for `FilterUtils`**
  Test `isEnglishDub(title/label)` and `isEnglishOnly(language/title)` edge cases (e.g., `"Episode 1 (Dub)"`, `"Episode 1 (Sub)"`, `"RAW"`, `"German"`).
- [ ] **Step 2: Run tests to verify failure**
  Run: `./gradlew test`
- [ ] **Step 3: Implement `FilterUtils`**
- [ ] **Step 4: Run tests to verify pass**
  Run: `./gradlew test`
- [ ] **Step 5: Commit**

---

### Task 4: Implement English-Only Movie & TV Providers

**Files:**
- Create: `<SiteName>Provider/build.gradle.kts`, `<SiteName>Provider/src/main/kotlin/com/personal/<SiteName>Provider.kt`, `<SiteName>Provider/src/main/kotlin/com/personal/<SiteName>Plugin.kt` for each passing Movie/TV site in `yarrlist-filtered.json`.

- [ ] **Step 1: Implement providers in batches, registering each in `settings.gradle.kts`**
- [ ] **Step 2: Run `./gradlew make` after each batch to verify compilation and `.cs3` packaging**
- [ ] **Step 3: Commit each batch**

---

### Task 5: Implement English-Dub-Only Anime Providers

**Files:**
- Create: `<AnimeSite>Provider/build.gradle.kts`, `<AnimeSite>Provider/src/main/kotlin/com/personal/<AnimeSite>Provider.kt`, `<AnimeSite>Provider/src/main/kotlin/com/personal/<AnimeSite>Plugin.kt` for each passing Anime site in `yarrlist-filtered.json`.

- [ ] **Step 1: Implement providers with strict `DubStatus.Dubbed` / English-dub filtering**
- [ ] **Step 2: Run `./gradlew make` to verify compilation and `.cs3` packaging**
- [ ] **Step 3: Commit**

---

### Task 6: Final Build & `repo.json` Verification

- [ ] **Step 1: Run `./gradlew make` across all providers**
- [ ] **Step 2: Verify `builds/plugins.json` and `.cs3` files are generated**
- [ ] **Step 3: Commit final artifacts**
