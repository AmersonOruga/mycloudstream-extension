package com.personal

import android.content.Context
import com.lagradost.cloudstream3.plugins.CloudstreamPlugin
import com.lagradost.cloudstream3.plugins.Plugin

@CloudstreamPlugin
class PersonalMoviesTvPlugin : Plugin() {
    override fun load(context: Context) {
        registerMainAPI(GoojaraProvider())
        registerMainAPI(HDTodayProvider())
        registerMainAPI(Soap2DayHDProvider())
        registerMainAPI(RamoFlixProvider())
        registerMainAPI(DorabyProvider())
        registerMainAPI(WMoviesProvider())
        registerMainAPI(DacifyProvider())
        registerMainAPI(HydraHDProvider())
        registerMainAPI(SevenMoviesProvider())
        registerMainAPI(AetherProvider())
        registerMainAPI(MovyProvider())
        registerMainAPI(FlixerProvider())
        registerMainAPI(PrimeshowsProvider())
        registerMainAPI(CnoProvider())
        registerMainAPI(ShuttleTVProvider())
        registerMainAPI(RiveStreamProvider())
        registerMainAPI(StellarProvider())
        registerMainAPI(OnionPlayProvider())
        registerMainAPI(LookMovie2Provider())
        registerMainAPI(PressPlayZProvider())
        registerMainAPI(FMoviesProvider())
        registerMainAPI(MappleProvider())
        registerMainAPI(LeMovieProvider())
        registerMainAPI(ReelixProvider())
        registerMainAPI(LatestMoviesProvider())
        registerMainAPI(OfficialMovieBoxProvider())
        registerMainAPI(CinebyProvider())
        registerMainAPI(Movies123FreeProvider())
        registerMainAPI(WillowMoviesProvider())
        registerMainAPI(VidPlayProvider())
        registerMainAPI(YesMoviesProvider())
        registerMainAPI(DuloProvider())
        registerMainAPI(PrimeWireProvider())
        registerMainAPI(MoviepireProvider())
        registerMainAPI(FlickerProvider())
        registerMainAPI(M4UHDProvider())
    }
}
