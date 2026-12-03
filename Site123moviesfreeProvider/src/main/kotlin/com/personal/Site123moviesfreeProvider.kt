package com.personal

import com.lagradost.cloudstream3.*
import com.lagradost.cloudstream3.utils.ExtractorLink
import com.lagradost.cloudstream3.utils.loadExtractor

class Site123moviesfreeProvider : MainAPI() {
    override var mainUrl = "https://ww8.123moviesfree.net/home"
    override var name = "123moviesfree.net (EN)"
    override val hasMainPage = true
    override var lang = "en"
    override val supportedTypes = setOf(TvType.Movie, TvType.TvSeries)

    override val mainPage = mainPageOf(mainUrl to "Home")

    override suspend fun getMainPage(page: Int, request: MainPageRequest): HomePageResponse {
        val doc = app.get(request.data).document
        val items = doc.select("a[href]").mapNotNull { el ->
            val title = el.attr("title").ifBlank { el.text() }.trim()
            val href = fixUrlNull(el.attr("href")) ?: return@mapNotNull null
            if (title.length < 3) return@mapNotNull null
            newMovieSearchResponse(title, href, TvType.Movie) {
                this.posterUrl = fixUrlNull(el.selectFirst("img")?.attr("src"))
            }
        }.distinctBy { it.url }.take(40)
        return newHomePageResponse(request.name, items, hasNext = false)
    }

    override suspend fun search(query: String): List<SearchResponse> {
        val doc = app.get("$mainUrl/search?q=$query").document
        return doc.select("a[href]").mapNotNull { el ->
            val title = el.attr("title").ifBlank { el.text() }.trim()
            val href = fixUrlNull(el.attr("href")) ?: return@mapNotNull null
            if (title.length < 3) return@mapNotNull null
            newMovieSearchResponse(title, href, TvType.Movie) {
                this.posterUrl = fixUrlNull(el.selectFirst("img")?.attr("src"))
            }
        }.distinctBy { it.url }.take(30)
    }

    override suspend fun load(url: String): LoadResponse {
        val doc = app.get(url).document
        val title = doc.selectFirst("h1, h2")?.text()?.trim() ?: "Title"
        val poster = fixUrlNull(doc.selectFirst("img")?.attr("src"))
        return newMovieLoadResponse(title, url, TvType.Movie, url) {
            this.posterUrl = poster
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
