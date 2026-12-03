package com.personal

import android.content.Context
import com.lagradost.cloudstream3.plugins.CloudstreamPlugin
import com.lagradost.cloudstream3.plugins.Plugin

@CloudstreamPlugin
class WmoviesPlugin : Plugin() {
    override fun load(context: Context) {
        registerMainAPI(WmoviesProvider())
    }
}
