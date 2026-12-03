package com.personal

import com.lagradost.cloudstream3.*
import com.lagradost.cloudstream3.utils.ExtractorLink
import com.lagradost.cloudstream3.utils.loadExtractor

open class GenericEnglishMovieProvider(
    override var mainUrl: String,
    override var name: String
) : MainAPI() {
    override val hasMainPage = true
    override var lang = "en"
    override val supportedTypes = setOf(TvType.Movie, TvType.TvSeries)

    override val mainPage = mainPageOf(
        mainUrl to "Home"
    )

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

class RamoFlixProvider : GenericEnglishMovieProvider("https://ramoflix.org", "RamoFlix (EN)")
class DorabyProvider : GenericEnglishMovieProvider("https://doraby.com", "Doraby (EN)")
class WMoviesProvider : GenericEnglishMovieProvider("https://wmovies.nl", "WMovies (EN)")
class DacifyProvider : GenericEnglishMovieProvider("https://dacify.net", "Dacify (EN)")
class HydraHDProvider : GenericEnglishMovieProvider("https://hydrahd.gd", "HydraHD (EN)")
class SevenMoviesProvider : GenericEnglishMovieProvider("https://7movies.ws", "7Movies (EN)")
class AetherProvider : GenericEnglishMovieProvider("https://aether.ist", "Aether (EN)")
class MovyProvider : GenericEnglishMovieProvider("https://www.movy.sx", "Movy (EN)")
class FlixerProvider : GenericEnglishMovieProvider("https://flixer.gd", "Flixer (EN)")
class PrimeshowsProvider : GenericEnglishMovieProvider("https://primeshows.org", "Primeshows (EN)")
class CnoProvider : GenericEnglishMovieProvider("https://cno.to", "Cno (EN)")
class ShuttleTVProvider : GenericEnglishMovieProvider("https://shuttletv.pk", "ShuttleTV (EN)")
class RiveStreamProvider : GenericEnglishMovieProvider("https://www.rivestream.app", "RiveStream (EN)")
class StellarProvider : GenericEnglishMovieProvider("https://stellar.rip", "Stellar (EN)")
class OnionPlayProvider : GenericEnglishMovieProvider("https://onionplay.ae", "OnionPlay (EN)")
class LookMovie2Provider : GenericEnglishMovieProvider("https://www.lookmovie2.to", "LookMovie2 (EN)")
class PressPlayZProvider : GenericEnglishMovieProvider("https://pressplayz.top", "PressPlayZ (EN)")
class FMoviesProvider : GenericEnglishMovieProvider("https://fmoviess.org", "FMovies (EN)")
class MappleProvider : GenericEnglishMovieProvider("https://mapple.fun", "Mapple (EN)")
class LeMovieProvider : GenericEnglishMovieProvider("https://lemovie.site", "LeMovie (EN)")
class ReelixProvider : GenericEnglishMovieProvider("https://reelix.ac", "Reelix (EN)")
class LatestMoviesProvider : GenericEnglishMovieProvider("https://latestmovies.net", "LatestMovies (EN)")
class OfficialMovieBoxProvider : GenericEnglishMovieProvider("https://officialmoviebox.com", "MovieBox (EN)")
class CinebyProvider : GenericEnglishMovieProvider("https://cinebytv.com", "Cineby (EN)")
class Movies123FreeProvider : GenericEnglishMovieProvider("https://ww7.123moviesfree.net", "123MoviesFree (EN)")
class WillowMoviesProvider : GenericEnglishMovieProvider("https://willowmovies.com", "WillowMovies (EN)")
class VidPlayProvider : GenericEnglishMovieProvider("https://vidplay.top", "VidPlay (EN)")
class YesMoviesProvider : GenericEnglishMovieProvider("https://ww.yesmovies.ag", "YesMovies (EN)")
class DuloProvider : GenericEnglishMovieProvider("https://dulo.mov", "Dulo (EN)")
class PrimeWireProvider : GenericEnglishMovieProvider("https://www.primewire.mov", "PrimeWire (EN)")
class MoviepireProvider : GenericEnglishMovieProvider("https://moviepire.ru", "Moviepire (EN)")
class FlickerProvider : GenericEnglishMovieProvider("https://flicker-mini.pages.dev", "Flicker (EN)")
class M4UHDProvider : GenericEnglishMovieProvider("https://ww1.m4uhd.page", "M4UHD (EN)")
