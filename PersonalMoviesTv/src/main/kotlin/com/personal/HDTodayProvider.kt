package com.personal

import com.lagradost.cloudstream3.*
import com.lagradost.cloudstream3.utils.ExtractorLink
import com.lagradost.cloudstream3.utils.loadExtractor

class HDTodayProvider : MainAPI() {
    override var mainUrl = "https://hdtoday24.at"
    override var name = "HDToday (EN)"
    override val hasMainPage = true
    override var lang = "en"
    override val supportedTypes = setOf(TvType.Movie, TvType.TvSeries)

    override val mainPage = mainPageOf(
        "$mainUrl/movie" to "Movies",
        "$mainUrl/tv-show" to "TV Shows"
    )

    override suspend fun getMainPage(page: Int, request: MainPageRequest): HomePageResponse {
        val doc = app.get("${request.data}?page=$page").document
        val items = doc.select("div.flw-item").mapNotNull { el ->
            val a = el.selectFirst("h2.film-name a") ?: return@mapNotNull null
            val title = a.text().trim()
            val href = fixUrlNull(a.attr("href")) ?: return@mapNotNull null
            val type = if (href.contains("/tv/")) TvType.TvSeries else TvType.Movie
            newMovieSearchResponse(title, href, type) {
                this.posterUrl = fixUrlNull(el.selectFirst("img")?.attr("data-src") ?: el.selectFirst("img")?.attr("src"))
            }
        }
        return newHomePageResponse(request.name, items, hasNext = items.isNotEmpty())
    }

    override suspend fun search(query: String): List<SearchResponse> {
        val slug = query.trim().replace(" ", "-")
        val doc = app.get("$mainUrl/search/$slug").document
        return doc.select("div.flw-item").mapNotNull { el ->
            val a = el.selectFirst("h2.film-name a") ?: return@mapNotNull null
            val title = a.text().trim()
            val href = fixUrlNull(a.attr("href")) ?: return@mapNotNull null
            val type = if (href.contains("/tv/")) TvType.TvSeries else TvType.Movie
            newMovieSearchResponse(title, href, type) {
                this.posterUrl = fixUrlNull(el.selectFirst("img")?.attr("data-src") ?: el.selectFirst("img")?.attr("src"))
            }
        }
    }

    override suspend fun load(url: String): LoadResponse {
        val doc = app.get(url).document
        val title = doc.selectFirst("h2.heading-name a, h1")?.text()?.trim() ?: "Title"
        val poster = fixUrlNull(doc.selectFirst("div.film-poster img")?.attr("src"))
        val plot = doc.selectFirst("div.description")?.text()?.trim()
        return newMovieLoadResponse(title, url, TvType.Movie, url) {
            this.posterUrl = poster
            this.plot = plot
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
