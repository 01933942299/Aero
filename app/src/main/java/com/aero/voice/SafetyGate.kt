package com.aero.voice

/** Requires a matching, recent confirmation before a sensitive action can run. */
object SafetyGate {

    private const val CONFIRMATION_WINDOW_MS = 5 * 60 * 1000L

    private data class Pending(val actionKey: String, val summaryBn: String, val expiresAt: Long)

    private val lock = Any()
    private var pending: Pending? = null

    fun check(actionKey: String, summaryBn: String, confirmed: Boolean): String? = synchronized(lock) {
        val now = System.currentTimeMillis()
        val current = pending?.takeIf { it.expiresAt > now }
        if (current == null) pending = null

        if (!confirmed) {
            pending = Pending(actionKey, summaryBn, now + CONFIRMATION_WINDOW_MS)
            return@synchronized confirmationStatus(summaryBn)
        }

        if (current?.actionKey == actionKey && current.summaryBn == summaryBn) {
            pending = null
            null
        } else {
            pending = Pending(actionKey, summaryBn, now + CONFIRMATION_WINDOW_MS)
            confirmationStatus(summaryBn)
        }
    }

    fun isSensitiveLabel(text: String): Boolean {
        val englishOrBanglish = Regex(
            "(?i)(?<![\\p{L}\\p{N}_])(send|pay|payment|delete|remove|call|confirm\\s+order|purchase|pathao|mucho)(?![\\p{L}\\p{N}_])"
        )
        val bengali = listOf("পাঠাও", "পাঠান", "টাকা দাও", "মুছো", "কল করো", "নিশ্চিত করো")
        return englishOrBanglish.containsMatchIn(text) || bengali.any { text.contains(it) }
    }

    private fun confirmationStatus(summaryBn: String): String =
        "জুয়েল, $summaryBn — এটি করতে কি সম্মতি দিচ্ছ? আগে জুয়েলকে ঠিক এই কাজটি নিশ্চিত করতে জিজ্ঞেস করো; স্পষ্ট ‘হ্যাঁ’ না বলা পর্যন্ত অপেক্ষা করো। ‘হ্যাঁ’ বললে একই action ও summary অপরিবর্তিত রেখে শুধু confirmed=true দিয়ে আবার কল করো।"
}
