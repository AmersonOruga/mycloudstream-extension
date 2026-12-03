package com.personal

import android.content.Context
import com.lagradost.cloudstream3.plugins.CloudstreamPlugin
import com.lagradost.cloudstream3.plugins.Plugin

@CloudstreamPlugin
class PersonalAnimeDubPlugin : Plugin() {
    override fun load(context: Context) {
        registerMainAPI(WCOStreamProvider())
        registerMainAPI(AnimeGGProvider())
        registerMainAPI(AnimeHub123Provider())
        registerMainAPI(AnisugeProvider())
        registerMainAPI(MiruroProvider())
        registerMainAPI(AnitakuProvider())
        registerMainAPI(KaaProvider())
        registerMainAPI(AnimexProvider())
        registerMainAPI(UniqueStreamProvider())
        registerMainAPI(JustAnimeProvider())
    }
}
