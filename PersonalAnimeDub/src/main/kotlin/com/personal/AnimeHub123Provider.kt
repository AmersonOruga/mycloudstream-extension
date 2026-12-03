package com.personal

import com.lagradost.cloudstream3.*
import com.lagradost.cloudstream3.utils.ExtractorLink
import com.lagradost.cloudstream3.utils.loadExtractor

class AnimeHub123Provider : MainAPI() {
    override var mainUrl = "https://123animehub.cc"
    override var name = "123AnimeHub (Dub)"
    override val hasMainPage = true
    override var lang = "en"
    override val supportedTypes = setOf(TvType.Anime, TvType.AnimeMovie)

    override val mainPage = mainPageOf(
        "$mainUrl/dubbed" to "Dubbed Anime"
    )

    override suspend fun getMainPage(page: Int, request: MainPageRequest): HomePageResponse {
        val doc = app.get("${request.data}?page=$page").document
        val items = doc.select("div.film-list div.item, ul.items li").mapNotNull { el ->
            val a = el.selectFirst("a.name, a") ?: return@mapNotNull null
            val title = a.text().trim()
            val href = fixUrlNull(a.attr("href")) ?: return@mapNotNull null
            if (title.isBlank()) return@mapNotNull null
            newAnimeSearchResponse(title, href, TvType.Anime) {
                this.posterUrl = fixUrlNull(el.selectFirst("img")?.attr("src"))
                addDubStatus(DubStatus.Dubbed)
            }
        }
        return newHomePageResponse(request.name, items, hasNext = items.isNotEmpty())
    }

    override suspend fun search(query: String): List<SearchResponse> {
        val doc = app.get("$mainUrl/search?keyword=$query").document
        return doc.select("div.film-list div.item, ul.items li").mapNotNull { el ->
            val a = el.selectFirst("a.name, a") ?: return@mapNotNull null
            val title = a.text().trim()
            val href = fixUrlNull(a.attr("href")) ?: return@mapNotNull null
            if (!FilterUtils.isEnglishDub(title)) return@mapNotNull null
            newAnimeSearchResponse(title, href, TvType.Anime) {
                this.posterUrl = fixUrlNull(el.selectFirst("img")?.attr("src"))
                addDubStatus(DubStatus.Dubbed)
            }
        }
    }

    override suspend fun load(url: String): LoadResponse {
        val doc = app.get(url).document
        val title = doc.selectFirst("h1, h2.title")?.text()?.trim() ?: "Anime"
        val poster = fixUrlNull(doc.selectFirst("div.thumb img")?.attr("src"))
        val plot = doc.selectFirst("div.desc")?.text()?.trim()
        val episodes = doc.select("ul.episodes li a, div.episodes a").mapNotNull { ep ->
            val href = fixUrlNull(ep.attr("href")) ?: return@mapNotNull null
            newEpisode(href) { this.name = ep.text().trim() }
        }
        return newAnimeLoadResponse(title, url, TvType.Anime) {
            this.posterUrl = poster
            this.plot = plot
            addEpisodes(DubStatus.Dubbed, episodes)
        }
    }

    override suspend fun loadLinks(
        data: String,
        isCasting: Boolean,
        subtitleCallback: (SubtitleFile) -> Unit,
        callback: (ExtractorLink) -> Unit
    ): Boolean {
        val doc = app.get(data).document
        doc.select("iframe").forEach { iframe ->
            val src = fixUrlNull(iframe.attr("src")) ?: return@forEach
            loadExtractor(src, data, subtitleCallback, callback)
        }
        return true
    }
}
