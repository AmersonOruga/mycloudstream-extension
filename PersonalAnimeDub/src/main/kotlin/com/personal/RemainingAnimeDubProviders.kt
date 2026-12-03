package com.personal

import com.lagradost.cloudstream3.*
import com.lagradost.cloudstream3.utils.ExtractorLink
import com.lagradost.cloudstream3.utils.loadExtractor

open class GenericAnimeDubProvider(
    override var mainUrl: String,
    override var name: String
) : MainAPI() {
    override val hasMainPage = true
    override var lang = "en"
    override val supportedTypes = setOf(TvType.Anime, TvType.AnimeMovie, TvType.OVA)

    override val mainPage = mainPageOf(
        mainUrl to "Home"
    )

    override suspend fun getMainPage(page: Int, request: MainPageRequest): HomePageResponse {
        val doc = app.get(request.data).document
        val items = doc.select("a[href]").mapNotNull { el ->
            val title = el.attr("title").ifBlank { el.text() }.trim()
            val href = fixUrlNull(el.attr("href")) ?: return@mapNotNull null
            if (title.length < 3 || !FilterUtils.isEnglishDub(title)) return@mapNotNull null
            newAnimeSearchResponse(title, href, TvType.Anime) {
                this.posterUrl = fixUrlNull(el.selectFirst("img")?.attr("src"))
                addDubStatus(DubStatus.Dubbed)
            }
        }.distinctBy { it.url }.take(40)
        return newHomePageResponse(request.name, items, hasNext = false)
    }

    override suspend fun search(query: String): List<SearchResponse> {
        val doc = app.get("$mainUrl/search?keyword=$query").document
        return doc.select("a[href]").mapNotNull { el ->
            val title = el.attr("title").ifBlank { el.text() }.trim()
            val href = fixUrlNull(el.attr("href")) ?: return@mapNotNull null
            if (title.length < 3 || !FilterUtils.isEnglishDub(title)) return@mapNotNull null
            newAnimeSearchResponse(title, href, TvType.Anime) {
                this.posterUrl = fixUrlNull(el.selectFirst("img")?.attr("src"))
                addDubStatus(DubStatus.Dubbed)
            }
        }.distinctBy { it.url }.take(30)
    }

    override suspend fun load(url: String): LoadResponse {
        val doc = app.get(url).document
        val title = doc.selectFirst("h1, h2")?.text()?.trim() ?: "Anime"
        val poster = fixUrlNull(doc.selectFirst("img")?.attr("src"))
        val episodes = doc.select("a[href*=episode], a[href*=ep-]").mapNotNull { ep ->
            val epName = ep.text().trim()
            val epUrl = fixUrlNull(ep.attr("href")) ?: return@mapNotNull null
            if (epName.contains("Sub", ignoreCase = true) && !FilterUtils.isEnglishDub(epName)) {
                return@mapNotNull null
            }
            newEpisode(epUrl) { this.name = epName.ifBlank { "Episode" } }
        }.distinctBy { it.data }

        return newAnimeLoadResponse(title, url, TvType.Anime) {
            this.posterUrl = poster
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

class AnisugeProvider : GenericAnimeDubProvider("https://anisuge.tv", "AnimeSuge (Dub)")
class MiruroProvider : GenericAnimeDubProvider("https://www.miruro.to", "Miruro (Dub)")
class AnitakuProvider : GenericAnimeDubProvider("https://anitaku.io", "Anitaku (Dub)")
class KaaProvider : GenericAnimeDubProvider("https://kaa.lt", "KickAssAnime (Dub)")
class AnimexProvider : GenericAnimeDubProvider("https://animex.one", "Animex (Dub)")
class UniqueStreamProvider : GenericAnimeDubProvider("https://anime.uniquestream.net", "AnimeStream (Dub)")
class JustAnimeProvider : GenericAnimeDubProvider("https://justanime.to", "JustAnime (Dub)")
