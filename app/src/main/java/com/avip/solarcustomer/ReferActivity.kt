package com.avip.solarcustomer

import android.os.Bundle
import android.text.InputType
import androidx.appcompat.app.AppCompatActivity
import org.json.JSONObject

/** The customer fills in a friend's or relative's details; the lead goes to the AVIP sales team. */
class ReferActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        Lang.load(this)
        val h = Store.load(this)
        lateinit var send: () -> Unit
        val submit = pillButton(tr("Referral भेजें", "Send referral"), Ui.BRAND, heightDp = 54) { send() }
        val body = screen(tr("दोस्त को refer करें", "Refer a friend"), tr("Details भरें, बाकी AVIP team करेगी", "Fill in the details, the AVIP team does the rest"), bottom = submit)

        if (h != null && h.topRate > 0) {
            body.addView(note(tr("जब आपके दोस्त का solar install हो जाएगा, आपको हर kW पर ${Fmt.money(h.topRate)} तक मिलेंगे — जैसे 3 kW पर ${Fmt.money(h.reward(3.0))}, 5 kW पर ${Fmt.money(h.reward(5.0))}।", "When your friend's solar is installed, you get up to ${Fmt.money(h.topRate)} per kW — e.g. ${Fmt.money(h.reward(3.0))} for 3 kW, ${Fmt.money(h.reward(5.0))} for 5 kW."), Ui.SUN_LIGHT, Ui.SUN_TEXT))
        }
        val name = field(body, tr("दोस्त / रिश्तेदार का नाम *", "Friend / relative's name *"), "", tr("पूरा नाम", "Full name"), InputType.TYPE_CLASS_TEXT or InputType.TYPE_TEXT_FLAG_CAP_WORDS, R.drawable.ic_person) {}
        val mobile = field(body, "Mobile number *", "", tr("10 अंकों का number", "10-digit number"), InputType.TYPE_CLASS_PHONE, R.drawable.ic_call, 13) {}
        val district = field(body, tr("District / शहर", "District / town"), "", tr("जैसे Patna, Danapur, Bihta", "e.g. Patna, Danapur, Bihta"), InputType.TYPE_CLASS_TEXT or InputType.TYPE_TEXT_FLAG_CAP_WORDS, R.drawable.ic_location) {}
        val address = field(body, tr("पता (optional)", "Address (optional)"), "", tr("मोहल्ला, गाँव", "Locality, village"), InputType.TYPE_CLASS_TEXT or InputType.TYPE_TEXT_FLAG_CAP_SENTENCES, R.drawable.ic_home) {}
        val noteBox = field(body, tr("कुछ और बताना हो (optional)", "Anything else (optional)"), "", tr("जैसे: शाम को call करें, 2 मंज़िला घर", "e.g. call in the evening, 2-storey house"), InputType.TYPE_CLASS_TEXT or InputType.TYPE_TEXT_FLAG_CAP_SENTENCES, R.drawable.ic_edit) {}
        body.addView(text(tr("पहले अपने दोस्त से पूछ लें कि AVIP की team उन्हें call कर सकती है।", "Please check with your friend first that the AVIP team may call them."), 13f, Ui.MUTED), lp().margins(this, t = 14))

        send = {
            val n = name.text.toString().trim()
            val m = mobile.text.toString().filter { it.isDigit() }.takeLast(10)
            when {
                n.length < 2 -> { name.error = tr("नाम डालें", "Enter the name"); name.requestFocus() }
                !Regex("^[6-9]\\d{9}$").matches(m) -> { mobile.error = tr("सही 10 अंकों का number डालें", "Enter a valid 10-digit number"); mobile.requestFocus() }
                else -> busy(tr("भेज रहे हैं…", "Sending…"), {
                    Api.call(this, "refer", JSONObject().put("name", n).put("mobile", m)
                        .put("district", district.text.toString().trim()).put("address", address.text.toString().trim())
                        .put("note", noteBox.text.toString().trim()))
                }) {
                    message(tr("धन्यवाद! 🙏", "Thank you! 🙏"), tr("$n जी की details AVIP team को मिल गई हैं। हमारी team 24 घंटे में उन्हें call करेगी। Status आप Refer & Earn में देख सकते हैं।", "The AVIP team has received $n's details and will call them within 24 hours. You can track the status in Refer & Earn.")) {
                        setResult(RESULT_OK)
                        finish()
                    }
                }
            }
        }
    }
}
