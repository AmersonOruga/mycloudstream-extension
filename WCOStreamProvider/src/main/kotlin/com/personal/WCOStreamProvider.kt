package com.personal

import com.lagradost.cloudstream3.*
import com.lagradost.cloudstream3.utils.ExtractorLink
import com.lagradost.cloudstream3.utils.loadExtractor
import org.jsoup.nodes.Element

class WCOStreamProvider : MainAPI() {
    override var mainUrl = "https://www.wcostream.tv"
    override var name = "WCOStream (Dub)"
    override val hasMainPage = true
    override var lang = "en"
    override val supportedTypes = setOf(TvType.Anime, TvType.AnimeMovie, TvType.OVA)

    override val mainPage = mainPageOf(
        "$mainUrl/dubbed-anime-list" to "Dubbed Anime"
    )

    override suspend fun getMainPage(page: Int, request: MainPageRequest): HomePageResponse {
        val doc = app.get(request.data).document
        val items = doc.select("a[href^=/anime/]")
            .take(60)
            .mapNotNull { it.toSearchResult() }
        return newHomePageResponse(request.name, items, hasNext = false)
    }

    private fun Element.toSearchResult(): SearchResponse? {
        val title = text().trim()
        val href = fixUrlNull(attr("href")) ?: return null
        if (title.isBlank()) return null
        return newAnimeSearchResponse(title, href, TvType.Anime) {
            addDubStatus(DubStatus.Dubbed)
        }
    }

    override suspend fun search(query: String): List<SearchResponse> {
        val doc = app.post(
            "$mainUrl/search",
            data = mapOf("catara" to query, "konuara" to "series")
        ).document
        return doc.select("div#sidebar_right2 ul li a, div.cerceve a")
            .mapNotNull { el ->
                val title = el.text().trim()
                val href = fixUrlNull(el.attr("href")) ?: return@mapNotNull null
                if (title.isBlank() || title.contains("Sub", ignoreCase = true)) return@mapNotNull null
                newAnimeSearchResponse(title, href, TvType.Anime) {
                    addDubStatus(DubStatus.Dubbed)
                }
            }
    }

    override suspend fun load(url: String): LoadResponse {
        val doc = app.get(url).document
        val title = doc.selectFirst("h1, div.video-title a")?.text()?.trim() ?: "Anime"
        val poster = fixUrlNull(doc.selectFirst("div#sidebar_cat img, img.img5")?.attr("src"))
        val plot = doc.selectFirst("div#sidebar_cat p")?.text()?.trim()
        val episodes = doc.select("div#sidebar_right3 div.cat-eps a, div.cat-eps a")
            .mapNotNull { ep ->
                val epName = ep.text().trim()
                val epUrl = fixUrlNull(ep.attr("href")) ?: return@mapNotNull null
                if (epUrl.contains("english-subbed", ignoreCase = true) ||
                    (epName.contains("Subbed", ignoreCase = true) && !epName.contains("dub", ignoreCase = true))
                ) {
                    return@mapNotNull null
                }
                newEpisode(epUrl) {
                    this.name = epName
                }
            }.distinctBy { it.data }.reversed()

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
