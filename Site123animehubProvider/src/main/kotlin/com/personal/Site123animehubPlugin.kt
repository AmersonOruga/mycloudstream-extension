package com.personal

import android.content.Context
import com.lagradost.cloudstream3.plugins.CloudstreamPlugin
import com.lagradost.cloudstream3.plugins.Plugin

@CloudstreamPlugin
class Site123animehubPlugin : Plugin() {
    override fun load(context: Context) {
        registerMainAPI(Site123animehubProvider())
    }
}
