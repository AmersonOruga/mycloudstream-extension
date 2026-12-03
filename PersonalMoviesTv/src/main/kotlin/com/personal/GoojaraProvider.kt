package com.personal

import com.lagradost.cloudstream3.*
import com.lagradost.cloudstream3.utils.ExtractorLink
import com.lagradost.cloudstream3.utils.loadExtractor

class GoojaraProvider : MainAPI() {
    override var mainUrl = "https://ww1.goojara.to"
    override var name = "Goojara (EN)"
    override val hasMainPage = true
    override var lang = "en"
    override val supportedTypes = setOf(TvType.Movie, TvType.TvSeries)

    override val mainPage = mainPageOf(
        "$mainUrl/watch-movies" to "Movies",
        "$mainUrl/watch-series" to "TV Series"
    )

    override suspend fun getMainPage(page: Int, request: MainPageRequest): HomePageResponse {
        val doc = app.get("${request.data}?p=$page").document
        val items = doc.select("div.dflex a").mapNotNull { el ->
            val title = el.attr("title").ifBlank { el.text() }.trim()
            val href = fixUrlNull(el.attr("href")) ?: return@mapNotNull null
            if (title.isBlank()) return@mapNotNull null
            val type = if (request.data.contains("series")) TvType.TvSeries else TvType.Movie
            newMovieSearchResponse(title, href, type) {
                this.posterUrl = fixUrlNull(el.selectFirst("img")?.attr("src"))
            }
        }
        return newHomePageResponse(request.name, items, hasNext = items.isNotEmpty())
    }

    override suspend fun search(query: String): List<SearchResponse> {
        val doc = app.get("$mainUrl/xhrr.php?q=$query").document
        return doc.select("a").mapNotNull { el ->
            val title = el.text().trim()
            val href = fixUrlNull(el.attr("href")) ?: return@mapNotNull null
            if (title.isBlank()) return@mapNotNull null
            newMovieSearchResponse(title, href, TvType.Movie)
        }
    }

    override suspend fun load(url: String): LoadResponse {
        val doc = app.get(url).document
        val title = doc.selectFirst("h1")?.text()?.trim() ?: "Title"
        val poster = fixUrlNull(doc.selectFirst("div.imgg img")?.attr("src"))
        val plot = doc.selectFirst("div.fset p")?.text()?.trim()
        val episodes = doc.select("div.seho a").mapNotNull { ep ->
            val href = fixUrlNull(ep.attr("href")) ?: return@mapNotNull null
            newEpisode(href) { this.name = ep.text().trim() }
        }
        return if (episodes.isNotEmpty()) {
            newTvSeriesLoadResponse(title, url, TvType.TvSeries, episodes) {
                this.posterUrl = poster
                this.plot = plot
            }
        } else {
            newMovieLoadResponse(title, url, TvType.Movie, url) {
                this.posterUrl = poster
                this.plot = plot
            }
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
