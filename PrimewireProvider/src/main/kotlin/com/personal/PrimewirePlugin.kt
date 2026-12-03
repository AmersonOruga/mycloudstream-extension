package com.personal

import android.content.Context
import com.lagradost.cloudstream3.plugins.CloudstreamPlugin
import com.lagradost.cloudstream3.plugins.Plugin

@CloudstreamPlugin
class PrimewirePlugin : Plugin() {
    override fun load(context: Context) {
        registerMainAPI(PrimewireProvider())
    }
}
