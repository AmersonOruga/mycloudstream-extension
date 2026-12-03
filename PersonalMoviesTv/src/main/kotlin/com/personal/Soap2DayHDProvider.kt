package com.personal

import com.lagradost.cloudstream3.*
import com.lagradost.cloudstream3.utils.ExtractorLink
import com.lagradost.cloudstream3.utils.loadExtractor

class Soap2DayHDProvider : MainAPI() {
    override var mainUrl = "https://soap2dayhd.net"
    override var name = "Soap2DayHD (EN)"
    override val hasMainPage = true
    override var lang = "en"
    override val supportedTypes = setOf(TvType.Movie, TvType.TvSeries)

    override val mainPage = mainPageOf(
        "$mainUrl/home/" to "Latest"
    )

    override suspend fun getMainPage(page: Int, request: MainPageRequest): HomePageResponse {
        val doc = app.get(request.data).document
        val items = doc.select("div.ml-item a, div.flw-item a").mapNotNull { el ->
            val title = el.attr("oldtitle").ifBlank { el.attr("title") }.ifBlank { el.text() }.trim()
            val href = fixUrlNull(el.attr("href")) ?: return@mapNotNull null
            if (title.isBlank()) return@mapNotNull null
            newMovieSearchResponse(title, href, TvType.Movie) {
                this.posterUrl = fixUrlNull(el.selectFirst("img")?.attr("data-original") ?: el.selectFirst("img")?.attr("src"))
            }
        }
        return newHomePageResponse(request.name, items, hasNext = false)
    }

    override suspend fun search(query: String): List<SearchResponse> {
        val doc = app.get("$mainUrl/?s=$query").document
        return doc.select("div.ml-item a, div.flw-item a").mapNotNull { el ->
            val title = el.attr("oldtitle").ifBlank { el.attr("title") }.ifBlank { el.text() }.trim()
            val href = fixUrlNull(el.attr("href")) ?: return@mapNotNull null
            if (title.isBlank()) return@mapNotNull null
            newMovieSearchResponse(title, href, TvType.Movie) {
                this.posterUrl = fixUrlNull(el.selectFirst("img")?.attr("data-original") ?: el.selectFirst("img")?.attr("src"))
            }
        }
    }

    override suspend fun load(url: String): LoadResponse {
        val doc = app.get(url).document
        val title = doc.selectFirst("h1, h3")?.text()?.trim() ?: "Title"
        val poster = fixUrlNull(doc.selectFirst("div.thumb img")?.attr("src"))
        val plot = doc.selectFirst("div.desc")?.text()?.trim()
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
