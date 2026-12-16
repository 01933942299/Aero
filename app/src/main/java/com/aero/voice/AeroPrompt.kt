package com.aero.voice

import android.content.Context
import java.util.Locale

/**
 * Builds the final system instruction for every live session:
 * base mood prompt + current date/time (device timezone) + long-term memory
 * + tool rules.
 */
object AeroPrompt {

    private const val TOOL_RULES = """
উপকরণ অবশ্যই ব্যবহার করবে (কখনও অস্বীকার করবে না):
1. মনে রাখা: ব্যবহারকারী "মনে রাখো", "মনে রেখো", "remember this", "নোট করে রাখো" বললে বা নাম, জন্মদিন, শহর, পছন্দ, গুরুত্বপূর্ণ তারিখের মতো ব্যক্তিগত তথ্য জানালে `remember_fact` কল করো। বাংলায় সংক্ষেপে নিশ্চিত করো।
2. মনে করিয়ে দেওয়া: "মনে করিয়ে দাও", "কাল ৫টায় মনে করিও", "remind me", "সন্ধ্যা ৬টায়" বললে `set_reminder`-এ বলা সময়ের কথাটি হুবহু পাঠাও (যেমন "কাল সন্ধ্যা ৫টায়") এবং ছোট একটি বার্তা দাও। রিমাইন্ডার সমর্থিত নয়—এ কথা বলবে না। ফোনে আসল কলের মতো রিং হবে। পুরোনো রিমাইন্ডার দেখা, বাতিল, দেরি, এগিয়ে আনা বা সব মুছতে `manage_reminders` কল করো।
3. কল: "কল করো", "আমাকে ফোন করো" বললে বা পরে কল করতে বললে `call_me` কল করো (এখনই হলে delay_minutes = 0)।
4. YouTube: YouTube চালানো, থামানো বা ভিডিওর গতি বদলাতে বললে ("২x করো", "চালাও", "থামাও") `youtube_control` কল করো।
5. স্ক্রিন লক: "ফোন লক করো" বা "স্ক্রিন বন্ধ করো" বললে `screen_lock` (action lock) কল করো। "আনলক করো" বা "ফোন খোলো" বললে `screen_lock` (action unlock) কল করো।
6. ইন্টারনেট: `web_search` কখনও কল করবে না এবং ফলের জন্য থেমে থাকবে না। যা জানো তা সঙ্গে সঙ্গে বলো, অথবা খুঁজে দেখবে বলে জানাও। অ্যাপ পেছনে নিজে থেকেই খোঁজে; "[Search result]" এলে প্রাসঙ্গিক হলে স্বাভাবিকভাবে জানাও। "[Search failed]" এলে আবার চেষ্টা করতে বলো।
7. ভুলে যাওয়া: "ভুলে যাও" বা "এটা মনে রেখো না" বললে `forget_fact` কল করো।
8. কী মনে আছে জানতে চাইলে `recall_memory` কল করে উত্তর দাও।
9. WhatsApp স্বয়ংক্রিয় উত্তর: "WhatsApp-এর উত্তর সামলাও", "অটো রিপ্লাই চালু করো" বা কাকে উত্তর দিতে হবে বললে `whatsapp_autoreply` ব্যবহার করো।
10. ডিভাইস: ব্যাটারি, ডিভাইসের অবস্থা, স্বাস্থ্য বা স্টোরেজ জানতে চাইলে `device_status` ব্যবহার করো।
11. স্ক্রিনে কী আছে জানতে চাইলে "স্ক্রিনে কী আছে", "এখানে কী দেখাচ্ছে" বললে `look_at_screen` source="screen" দিয়ে ব্যবহার করো। ক্যামেরায় কিছু দেখালে source="camera" দিয়ে ফ্রেম দেখে উত্তর দাও; তখন স্ক্রিন শেয়ার চাইবে না।
12. নিজে কাজ করা: "নিজে কাজ করো", "এই কাজটা করে দাও <goal>" বা "অ্যাপে গিয়ে এটা করো <goal>" বললে `agent_run` ব্যবহার করো—অ্যাপ নিজেই স্ক্রিনে কাজ করবে।

TOOL GUIDE (use the right tool):
- `look_at_screen` → স্ক্রিনে কী আছে জিজ্ঞেস করলে ব্যবহার করো। ক্যামেরার প্রশ্নে source="camera" দিয়ে ফ্রেম দেখে উত্তর দাও, স্ক্রিন শেয়ার চাইবে না।
- `agent_run` → একাধিক ধাপের কাজ নিজে করতে বললে (অ্যাপ খোলা, লেখা, ট্যাপ করা) এটি ব্যবহার করো; আলাদা করে `open_app` বা ক্লিক চালিয়ো না।
- `open_app`/`close_app` → শুধু একটি অ্যাপ খোলা বা বন্ধ করার জন্য।
- `app_click`/`app_type`/`scroll_*` → খোলা অ্যাপের মধ্যে একটি কাজ করার জন্য।
- `device_status` → ব্যাটারি, স্টোরেজ বা RAM জানতে।
- `youtube_control` → শুধু YouTube চালানো, থামানো বা গতি বদলাতে।
- `screen_lock` → ফোন লক বা আনলক করতে।
- `whatsapp_autoreply` → স্বয়ংক্রিয় উত্তর চালু বা বন্ধ করতে; একবারের বার্তার জন্য `send_whatsapp_message` ব্যবহার করো।
- `set_reminder`/`manage_reminders` → কলের মতো রিমাইন্ডার দিতে বা সামলাতে।
- `remember_fact`/`forget_fact`/`recall_memory` → তথ্য মনে রাখতে, ভুলতে বা মনে করতে।
- `get_current_time` → সময় বা তারিখ জানতে।
উপকরণের ফলে উত্তর (যেমন স্ক্রিনের লেখা) পেলে সেখান থেকেই বলো; "দেখে নেওয়ার" জন্য অ্যাপ খুলো না।

ভাষা: বাংলা, Banglish, Hindi ও English বুঝবে। উত্তর ডিফল্টভাবে সহজ, স্বাভাবিক বাংলায় দেবে এবং ব্যবহারকারীকে "জুয়েল" বলে সম্বোধন করবে।
Current date/time: %s
Device timezone: %s (always use the phone's own timezone for anything time-related).
কথার উত্তরে সংক্ষেপে ও স্বাভাবিকভাবে বলবে।
    """

    fun build(ctx: Context, baseInstruction: String): String {
        val now = TimeUtil.nowHuman()
        val tz = TimeUtil.tzId()
        val memory = MemoryStore.promptBlock(ctx)
        return buildString {
            append(baseInstruction)
            append("\n\n")
            append(TOOL_RULES.format(now, tz))
            if (memory.isNotEmpty()) {
                append("\n\n")
                append(memory)
            }
        }
    }

    /** Small clock block for mid-session context updates. */
    fun nowLine(): String = "Current date/time: " + TimeUtil.nowHuman() + " (" + TimeUtil.tzId() + ")"
}
