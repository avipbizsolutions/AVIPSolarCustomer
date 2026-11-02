package com.avip.solarcustomer

import android.content.Context

/**
 * The customer's language: Hindi + English mix (default) or English only.
 * Chosen on the login screen and changeable anytime from the top of every
 * main screen. Every text in the app goes through [tr].
 */
object Lang {
    private const val PREFS = "settings"
    private const val KEY = "lang"

    @Volatile
    var english = false
        private set

    fun load(c: Context) {
        english = c.getSharedPreferences(PREFS, Context.MODE_PRIVATE).getString(KEY, "hi") == "en"
    }

    fun set(c: Context, en: Boolean) {
        english = en
        c.getSharedPreferences(PREFS, Context.MODE_PRIVATE).edit().putString(KEY, if (en) "en" else "hi").apply()
    }

    /** Short label for the switch: shows the language you are in. */
    val label: String get() = if (english) "English" else "हिंदी + English"

    /** Messages that come from the office server in Hindi, shown in English when English is chosen. */
    fun server(msg: String): String {
        if (!english || msg.isBlank()) return msg
        SERVER.forEach { (hi, en) -> if (msg.startsWith(hi)) return en + msg.removePrefix(hi) }
        return msg
    }

    private val SERVER = listOf(
        "10 अंकों का mobile number डालें।" to "Enter a 10-digit mobile number.",
        "5 बार गलत PIN। 10 मिनट बाद फिर कोशिश करें।" to "Wrong PIN 5 times. Try again after 10 minutes.",
        "यह number AVIP Solar में registered नहीं है। Office को call करें: " to "This number is not registered with AVIP Solar. Please call the office: ",
        "यह number AVIP Solar में registered नहीं है।" to "This number is not registered with AVIP Solar.",
        "गलत PIN।" to "Wrong PIN.",
        "आपका PIN अभी बना नहीं है। Office से temporary PIN लें।" to "Your PIN is not set yet. Get a temporary PIN from the office.",
        "Demo account का PIN नहीं बदल सकते।" to "The demo account's PIN cannot be changed.",
        "PIN 4 अंकों का होना चाहिए।" to "The PIN must be 4 digits.",
        "यह PIN बहुत आसान है। कोई दूसरा चुनें।" to "This PIN is too easy. Choose another one.",
        "Office वाले PIN से अलग PIN चुनें।" to "Choose a PIN different from the office PIN.",
        "Request पहले ही भेज दी गई है। Office जल्द ही WhatsApp पर नया PIN भेजेगा।" to "The request has already been sent. The office will soon send a new PIN on WhatsApp.",
        "Demo account: PIN Settings tab के review_pin में है।" to "Demo account: the PIN is in review_pin in the Settings tab.",
        "Request भेज दी गई। Office WhatsApp पर नया temporary PIN भेजेगा।" to "Request sent. The office will send a new temporary PIN on WhatsApp.",
        "Demo account delete नहीं होता। असली customer का account तुरंत बंद हो जाता है।" to "The demo account is not deleted. A real customer's account is closed immediately.",
        "आपका account बंद कर दिया गया है। आपकी app details 30 दिन में delete कर दी जाएँगी। सवाल हो तो call करें: " to "Your account has been closed. Your app details will be deleted within 30 days. For questions, call: ",
        "आपका account बंद कर दिया गया है।" to "Your account has been closed.",
        "Document नहीं मिला।" to "Document not found.",
        "File बहुत बड़ी है। Office से WhatsApp पर मँगवाएँ।" to "The file is too large. Ask the office to send it on WhatsApp.",
        "File बहुत बड़ी है।" to "The file is too large.",
        "File खाली है।" to "The file is empty.",
        "दोस्त का नाम डालें।" to "Enter your friend's name.",
        "सही 10 अंकों का mobile number डालें।" to "Enter a valid 10-digit mobile number.",
        "अपना खुद का number refer नहीं कर सकते।" to "You cannot refer your own number.",
        "यह number पहले से AVIP Solar का customer है।" to "This number is already an AVIP Solar customer.",
        "यह number पहले ही refer किया जा चुका है।" to "This number has already been referred.",
        "हमारी Sales team पहले से इस number से बात कर रही है।" to "Our sales team is already in touch with this number.",
        "UPI ID सही नहीं लग रहा (जैसे 9876543210@ybl)।" to "This UPI ID doesn't look right (e.g. 9876543210@ybl).",
        "Ticket नहीं मिला।" to "Ticket not found.",
        "समस्या का प्रकार चुनें।" to "Choose the type of problem.",
        "समस्या थोड़ा detail में लिखें।" to "Describe the problem in a little more detail.",
        "आपके 5 tickets पहले से खुले हैं। Office को call करें।" to "You already have 5 open tickets. Please call the office.",
        "एक ticket में 6 photos तक।" to "Up to 6 photos per ticket.",
        "क्या समस्या बची है, लिखें।" to "Write what problem is still left.",
    )

    /** Ticket problem types: the office keeps the Hinglish name; English mode shows an English one. */
    private val CATEGORIES = mapOf(
        "Generation kam" to "Low generation",
        "Generation कम" to "Low generation",
        "Inverter error" to "Inverter error",
        "Panel / structure" to "Panel / structure",
        "Wiring / earthing" to "Wiring / earthing",
        "Net meter" to "Net meter",
        "Subsidy" to "Subsidy",
        "Billing" to "Billing",
        "Other" to "Other",
    )

    fun category(c: String): String = if (english) CATEGORIES[c] ?: c else c
}

/** Picks the Hindi + English text or the English-only text, by the customer's choice. */
fun tr(hi: String, en: String): String = if (Lang.english) en else hi
