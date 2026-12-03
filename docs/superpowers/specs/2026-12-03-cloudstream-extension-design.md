# Personal CloudStream Extension Design

## Intent
Build a personal CloudStream 3 extension repository at `/home/amerson/Projects/cloudstream-extension/` containing only the user's preferred sources:
- **Movies & TV Series:** English-only
- **Anime:** English dub only

Sources are selected and filtered from `https://yarrlist.net/movies-and-tv-shows` and `https://yarrlist.net/anime-list`.

## Goals & Non-Goals
- **Goals:**
  - Standard CloudStream 3 Kotlin/Gradle multi-plugin repository following `https://recloudstream.github.io/csdocs/devs/gettingstarted/` (plugin template, `MainAPI` providers, and `repo.json`).
  - Include **all** reachable, non-Cloudflare-blocked YarrList sites that fit the filter:
    - **Movies & TV Series:** English-only `MainAPI` providers.
    - **Anime:** English-dub-only `MainAPI` providers (enforcing `DubStatus.Dubbed` / dub-only filtering so sub-only episodes are excluded).
  - Build-ready `.cs3` plugin output + `repo.json` for personal installation.
- **Non-Goals:**
  - Sites that are dead, heavily Cloudflare-gated, or non-English / sub-only.

## Approaches Considered
1. **Recon-first curated providers (Chosen):** Probe the 61 YarrList URLs for reachability and bot protection, select the top 2–3 Movie/TV and 2–3 Anime sites with clean HTML/API and dub/English separation, and implement dedicated `MainAPI` providers.
2. **Pick favorites directly:** Build for user-specified sites without recon. Rejected because many YarrList sites are Cloudflare-gated or clones.

## Selected Candidates (from Recon)
- **Movies & TV (English-only):**
  - `ww1.goojara.to` (Goojara)
  - `hdtoday24.at` (HDToday) or `soap2dayhd.net` (Soap2DayHD)
- **Anime (English-dub-only):**
  - `www.wcostream.tv` (WCOStream — dedicated dubbed-anime catalog)
  - `123animehub.cc` or `allmanga.to` (filtering strictly for English dubs)

## Architecture
- Root Gradle project configured for CloudStream 3 (`com.lagradost.cloudstream3.gradle`).
- One subproject per provider (`GoojaraProvider`, `HDTodayProvider`, `WCOStreamProvider`, `AnimeDubProvider`).
- Shared filtering helper if needed to enforce English-only / dub-only rules consistently.
- Exact HTML/API selectors and video extractors verified against live responses during implementation.
