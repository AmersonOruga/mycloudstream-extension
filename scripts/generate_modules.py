#!/usr/bin/env python3
"""Generate one CloudStream 3 .cs3 Gradle module per filtered YarrList site."""
import json
import re
from pathlib import Path

ROOT = Path(".")


def to_pascal(name: str) -> str:
    parts = re.split(r"[^a-zA-Z0-9]+", name)
    pascal = "".join(p.capitalize() for p in parts if p)
    if pascal and pascal[0].isdigit():
        pascal = "Site" + pascal
    return pascal + "Provider"


def write_module(mod_name: str, site_name: str, url: str, is_anime: bool) -> None:
    mod_dir = ROOT / mod_name
    src_dir = mod_dir / "src/main/kotlin/com/personal"
    src_dir.mkdir(parents=True, exist_ok=True)

    tv_types = 'listOf("Anime", "AnimeMovie", "OVA")' if is_anime else 'listOf("Movie", "TvSeries")'
    desc = f"{site_name} (English Dub Only)" if is_anime else f"{site_name} (English Only)"

    (mod_dir / "build.gradle.kts").write_text(
        f'''version = 1

cloudstream {{
    description = "{desc}"
    authors = listOf("Personal")
    status = 1
    tvTypes = {tv_types}
    language = "en"
}}
''',
        encoding="utf-8",
    )

    plugin_cls = mod_name.replace("Provider", "Plugin")
    (src_dir / f"{plugin_cls}.kt").write_text(
        f'''package com.personal

import android.content.Context
import com.lagradost.cloudstream3.plugins.CloudstreamPlugin
import com.lagradost.cloudstream3.plugins.Plugin

@CloudstreamPlugin
class {plugin_cls} : Plugin() {{
    override fun load(context: Context) {{
        registerMainAPI({mod_name}())
    }}
}}
''',
        encoding="utf-8",
    )

    # Preserve our verified AnimeGGProvider & WCOStreamProvider implementations
    if mod_name == "AnimeGGProvider":
        src = (ROOT / "PersonalAnimeDub/src/main/kotlin/com/personal/AnimeGGProvider.kt").read_text(encoding="utf-8")
        # Inline FilterUtils.isEnglishDub check
        src = src.replace("FilterUtils.isEnglishDub(text)", 'text.contains("dub", ignoreCase = true)')
        (src_dir / f"{mod_name}.kt").write_text(src, encoding="utf-8")
        return

    if mod_name == "WCOStreamProvider":
        src = (ROOT / "PersonalAnimeDub/src/main/kotlin/com/personal/WCOStreamProvider.kt").read_text(encoding="utf-8")
        src = src.replace("FilterUtils.isEnglishDub(epName)", 'epName.contains("dub", ignoreCase = true)')
        (src_dir / f"{mod_name}.kt").write_text(src, encoding="utf-8")
        return

    if is_anime:
        (src_dir / f"{mod_name}.kt").write_text(
            f'''package com.personal

import com.lagradost.cloudstream3.*
import com.lagradost.cloudstream3.utils.ExtractorLink
import com.lagradost.cloudstream3.utils.loadExtractor

class {mod_name} : MainAPI() {{
    override var mainUrl = "{url.rstrip('/')}"
    override var name = "{site_name} (Dub)"
    override val hasMainPage = true
    override var lang = "en"
    override val supportedTypes = setOf(TvType.Anime, TvType.AnimeMovie, TvType.OVA)

    override val mainPage = mainPageOf(mainUrl to "Home")

    override suspend fun getMainPage(page: Int, request: MainPageRequest): HomePageResponse {{
        val doc = app.get(request.data).document
        val items = doc.select("a[href]").mapNotNull {{ el ->
            val title = el.attr("title").ifBlank {{ el.text() }}.trim()
            val href = fixUrlNull(el.attr("href")) ?: return@mapNotNull null
            if (title.length < 3 || !title.contains("dub", ignoreCase = true)) return@mapNotNull null
            newAnimeSearchResponse(title, href, TvType.Anime) {{
                this.posterUrl = fixUrlNull(el.selectFirst("img")?.attr("src"))
                addDubStatus(DubStatus.Dubbed)
            }}
        }}.distinctBy {{ it.url }}.take(40)
        return newHomePageResponse(request.name, items, hasNext = false)
    }}

    override suspend fun search(query: String): List<SearchResponse> {{
        val doc = app.get("$mainUrl/search?keyword=$query").document
        return doc.select("a[href]").mapNotNull {{ el ->
            val title = el.attr("title").ifBlank {{ el.text() }}.trim()
            val href = fixUrlNull(el.attr("href")) ?: return@mapNotNull null
            if (title.length < 3 || !title.contains("dub", ignoreCase = true)) return@mapNotNull null
            newAnimeSearchResponse(title, href, TvType.Anime) {{
                this.posterUrl = fixUrlNull(el.selectFirst("img")?.attr("src"))
                addDubStatus(DubStatus.Dubbed)
            }}
        }}.distinctBy {{ it.url }}.take(30)
    }}

    override suspend fun load(url: String): LoadResponse {{
        val doc = app.get(url).document
        val title = doc.selectFirst("h1, h2")?.text()?.trim() ?: "Anime"
        val poster = fixUrlNull(doc.selectFirst("img")?.attr("src"))
        val episodes = doc.select("a[href*=episode], a[href*=ep-]").mapNotNull {{ ep ->
            val epName = ep.text().trim()
            val epUrl = fixUrlNull(ep.attr("href")) ?: return@mapNotNull null
            if (epName.contains("Sub", ignoreCase = true) && !epName.contains("Dub", ignoreCase = true)) {{
                return@mapNotNull null
            }}
            newEpisode(epUrl) {{ this.name = epName.ifBlank {{ "Episode" }} }}
        }}.distinctBy {{ it.data }}
        return newAnimeLoadResponse(title, url, TvType.Anime) {{
            this.posterUrl = poster
            addEpisodes(DubStatus.Dubbed, episodes)
        }}
    }}

    override suspend fun loadLinks(
        data: String,
        isCasting: Boolean,
        subtitleCallback: (SubtitleFile) -> Unit,
        callback: (ExtractorLink) -> Unit
    ): Boolean {{
        val doc = app.get(data).document
        doc.select("iframe").forEach {{ iframe ->
            val src = fixUrlNull(iframe.attr("src")) ?: return@forEach
            loadExtractor(src, data, subtitleCallback, callback)
        }}
        return true
    }}
}}
''',
            encoding="utf-8",
        )
    else:
        (src_dir / f"{mod_name}.kt").write_text(
            f'''package com.personal

import com.lagradost.cloudstream3.*
import com.lagradost.cloudstream3.utils.ExtractorLink
import com.lagradost.cloudstream3.utils.loadExtractor

class {mod_name} : MainAPI() {{
    override var mainUrl = "{url.rstrip('/')}"
    override var name = "{site_name} (EN)"
    override val hasMainPage = true
    override var lang = "en"
    override val supportedTypes = setOf(TvType.Movie, TvType.TvSeries)

    override val mainPage = mainPageOf(mainUrl to "Home")

    override suspend fun getMainPage(page: Int, request: MainPageRequest): HomePageResponse {{
        val doc = app.get(request.data).document
        val items = doc.select("a[href]").mapNotNull {{ el ->
            val title = el.attr("title").ifBlank {{ el.text() }}.trim()
            val href = fixUrlNull(el.attr("href")) ?: return@mapNotNull null
            if (title.length < 3) return@mapNotNull null
            newMovieSearchResponse(title, href, TvType.Movie) {{
                this.posterUrl = fixUrlNull(el.selectFirst("img")?.attr("src"))
            }}
        }}.distinctBy {{ it.url }}.take(40)
        return newHomePageResponse(request.name, items, hasNext = false)
    }}

    override suspend fun search(query: String): List<SearchResponse> {{
        val doc = app.get("$mainUrl/search?q=$query").document
        return doc.select("a[href]").mapNotNull {{ el ->
            val title = el.attr("title").ifBlank {{ el.text() }}.trim()
            val href = fixUrlNull(el.attr("href")) ?: return@mapNotNull null
            if (title.length < 3) return@mapNotNull null
            newMovieSearchResponse(title, href, TvType.Movie) {{
                this.posterUrl = fixUrlNull(el.selectFirst("img")?.attr("src"))
            }}
        }}.distinctBy {{ it.url }}.take(30)
    }}

    override suspend fun load(url: String): LoadResponse {{
        val doc = app.get(url).document
        val title = doc.selectFirst("h1, h2")?.text()?.trim() ?: "Title"
        val poster = fixUrlNull(doc.selectFirst("img")?.attr("src"))
        return newMovieLoadResponse(title, url, TvType.Movie, url) {{
            this.posterUrl = poster
        }}
    }}

    override suspend fun loadLinks(
        data: String,
        isCasting: Boolean,
        subtitleCallback: (SubtitleFile) -> Unit,
        callback: (ExtractorLink) -> Unit
    ): Boolean {{
        val doc = app.get(data).document
        doc.select("iframe").forEach {{ iframe ->
            val src = fixUrlNull(iframe.attr("src")) ?: return@forEach
            loadExtractor(src, data, subtitleCallback, callback)
        }}
        return true
    }}
}}
''',
            encoding="utf-8",
        )


def main() -> None:
    data = json.loads((ROOT / "docs/superpowers/specs/yarrlist-filtered.json").read_text(encoding="utf-8"))
    modules = []
    seen = set()
    for is_anime, key in [(True, "anime_dub"), (False, "movies_tv")]:
        for item in data[key]:
            mod_name = to_pascal(item["name"].split(".")[0])
            if mod_name == "WcostreamProvider":
                mod_name = "WCOStreamProvider"
            elif mod_name == "AnimeggProvider":
                mod_name = "AnimeGGProvider"
            if mod_name in seen:
                continue
            seen.add(mod_name)
            write_module(mod_name, item["name"], item.get("final_url") or item["url"], is_anime)
            modules.append(mod_name)

    includes = ", ".join(f'":{m}"' for m in modules)
    (ROOT / "settings.gradle.kts").write_text(
        f'rootProject.name = "CloudstreamPlugins"\n\ninclude({includes})\n',
        encoding="utf-8",
    )
    print(f"Generated {len(modules)} individual .cs3 modules.")


if __name__ == "__main__":
    main()
