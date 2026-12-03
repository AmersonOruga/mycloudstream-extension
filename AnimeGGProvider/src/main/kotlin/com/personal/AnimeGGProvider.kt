package com.personal

import com.lagradost.cloudstream3.*
import com.lagradost.cloudstream3.utils.ExtractorLink
import com.lagradost.cloudstream3.utils.loadExtractor

class AnimeGGProvider : MainAPI() {
    override var mainUrl = "https://www.animegg.org"
    override var name = "AnimeGG (Dub)"
    override val hasMainPage = true
    override var lang = "en"
    override val supportedTypes = setOf(TvType.Anime, TvType.AnimeMovie)

    override val mainPage = mainPageOf(
        "$mainUrl/popular-series" to "Popular Anime"
    )

    override suspend fun getMainPage(page: Int, request: MainPageRequest): HomePageResponse {
        val doc = app.get(request.data).document
        val items = doc.select("div.moose.page a, ul.animes-list li a").mapNotNull { el ->
            val title = el.selectFirst("h2, .title")?.text()?.trim() ?: el.text().trim()
            val href = fixUrlNull(el.attr("href")) ?: return@mapNotNull null
            if (title.isBlank()) return@mapNotNull null
            newAnimeSearchResponse(title, href, TvType.Anime) {
                this.posterUrl = fixUrlNull(el.selectFirst("img")?.attr("src"))
                addDubStatus(DubStatus.Dubbed)
            }
        }
        return newHomePageResponse(request.name, items, hasNext = false)
    }

    override suspend fun search(query: String): List<SearchResponse> {
        val doc = app.get("$mainUrl/search/?q=$query").document
        return doc.select("div.moose.page a, ul.animes-list li a").mapNotNull { el ->
            val title = el.selectFirst("h2, .title")?.text()?.trim() ?: el.text().trim()
            val href = fixUrlNull(el.attr("href")) ?: return@mapNotNull null
            if (title.isBlank()) return@mapNotNull null
            newAnimeSearchResponse(title, href, TvType.Anime) {
                this.posterUrl = fixUrlNull(el.selectFirst("img")?.attr("src"))
                addDubStatus(DubStatus.Dubbed)
            }
        }
    }

    override suspend fun load(url: String): LoadResponse {
        val doc = app.get(url).document
        val title = doc.selectFirst("h1")?.text()?.trim() ?: "Anime"
        val poster = fixUrlNull(doc.selectFirst("img.media-object")?.attr("src"))
        val plot = doc.selectFirst("p.ptext")?.text()?.trim()

        val dubEpisodes = doc.select("ul.newmanga li a").mapNotNull { ep ->
            val text = ep.text().trim()
            val href = fixUrlNull(ep.attr("href")) ?: return@mapNotNull null
            if (!href.contains("#dubbed", ignoreCase = true) && !text.contains("dub", ignoreCase = true)) {
                return@mapNotNull null
            }
            newEpisode(href) { this.name = text }
        }

        return newAnimeLoadResponse(title, url, TvType.Anime) {
            this.posterUrl = poster
            this.plot = plot
            addEpisodes(DubStatus.Dubbed, dubEpisodes)
        }
    }

    override suspend fun loadLinks(
        data: String,
        isCasting: Boolean,
        subtitleCallback: (SubtitleFile) -> Unit,
        callback: (ExtractorLink) -> Unit
    ): Boolean {
        val doc = app.get(data).document
        val dubContainer = doc.selectFirst("#dubbed") ?: return false
        val sourceRegex = Regex("""file\s*:\s*["']([^"']*video\.mp4[^"']*)["'][^}]*label\s*:\s*["']([^"']+)["']""")
        dubContainer.select("iframe").forEach { iframe ->
            val src = fixUrlNull(iframe.attr("src")) ?: return@forEach
            if (src.contains("/embed/")) {
                val embedHtml = app.get(src, referer = data).text
                sourceRegex.findAll(embedHtml).forEach { match ->
                    val fileUrl = fixUrl(match.groupValues[1])
                    val label = match.groupValues[2]
                    callback.invoke(
                        com.lagradost.cloudstream3.utils.newExtractorLink(
                            source = name,
                            name = "$name $label",
                            url = fileUrl
                        ) {
                            this.referer = src
                        }
                    )
                }
            } else {
                loadExtractor(src, data, subtitleCallback, callback)
            }
        }
        return true
    }
}
