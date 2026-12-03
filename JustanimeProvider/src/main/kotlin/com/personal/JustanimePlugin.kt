package com.personal

import android.content.Context
import com.lagradost.cloudstream3.plugins.CloudstreamPlugin
import com.lagradost.cloudstream3.plugins.Plugin

@CloudstreamPlugin
class JustanimePlugin : Plugin() {
    override fun load(context: Context) {
        registerMainAPI(JustanimeProvider())
    }
}
