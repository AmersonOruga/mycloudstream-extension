package com.personal

import android.content.Context
import com.lagradost.cloudstream3.plugins.CloudstreamPlugin
import com.lagradost.cloudstream3.plugins.Plugin

@CloudstreamPlugin
class AnimexPlugin : Plugin() {
    override fun load(context: Context) {
        registerMainAPI(AnimexProvider())
    }
}
