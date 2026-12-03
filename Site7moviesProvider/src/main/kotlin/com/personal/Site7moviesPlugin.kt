package com.personal

import android.content.Context
import com.lagradost.cloudstream3.plugins.CloudstreamPlugin
import com.lagradost.cloudstream3.plugins.Plugin

@CloudstreamPlugin
class Site7moviesPlugin : Plugin() {
    override fun load(context: Context) {
        registerMainAPI(Site7moviesProvider())
    }
}
