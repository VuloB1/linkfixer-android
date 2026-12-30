package com.freebuff.linkfix

import android.content.Context

data class NetworkStat(val label: String, val count: Int)

/**
 * Counters only: total conversions and how many came from each social network.
 * It never stores links, timestamps, source apps or a history list.
 */
object Stats {
    private const val PREFS = "stats"
    private const val KEY_TOTAL = "total"
    private const val KEY_NET_PREFIX = "net_"

    // Same labels that LinkFixer.fix() returns in FixResult.platform.
    val NETWORKS = listOf(
        "X", "Instagram", "Bluesky", "TikTok", "Facebook", "Reddit"
    )

    private fun prefs(context: Context) =
        context.applicationContext.getSharedPreferences(PREFS, Context.MODE_PRIVATE)

    fun record(context: Context, platform: String?) {
        val key = platform?.takeIf { it.isNotBlank() } ?: return
        val p = prefs(context)
        p.edit()
            .putInt(KEY_TOTAL, p.getInt(KEY_TOTAL, 0) + 1)
            .putInt(KEY_NET_PREFIX + key, p.getInt(KEY_NET_PREFIX + key, 0) + 1)
            .apply()
    }

    fun total(context: Context): Int = prefs(context).getInt(KEY_TOTAL, 0)

    fun byNetwork(context: Context): List<NetworkStat> {
        val p = prefs(context)
        return NETWORKS.map { label ->
            NetworkStat(label, p.getInt(KEY_NET_PREFIX + label, 0))
        }
    }
}
