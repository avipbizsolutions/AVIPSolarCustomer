package com.avip.solarcustomer

import android.content.Intent
import android.graphics.Color
import android.os.Bundle
import android.text.InputType
import android.view.Gravity
import android.widget.EditText
import android.widget.LinearLayout
import android.widget.ScrollView
import androidx.appcompat.app.AppCompatActivity
import org.json.JSONObject

/**
 * Login with mobile number + 4-digit PIN. The first PIN comes from the AVIP
 * office on WhatsApp (temporary); at first login the customer sets their own.
 */
class LoginActivity : AppCompatActivity() {

    private lateinit var form: LinearLayout
    private var typedMobile = ""

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        Lang.load(this)
        edgeToEdge(Ui.BRAND, Ui.BG, lightNavIcons = true)
        if (Session.mustSetPin(this) && Session.token(this).isNotBlank()) showSetPin() else showLogin()
    }

    private fun frame(title: String, subtitle: String): LinearLayout {
        val head = vertical {
            setPadding(dp(28), dp(20), dp(28), dp(30))
            // language first, so the customer chooses before reading anything else
            addView(horizontal {
                gravity = Gravity.END or Gravity.CENTER_VERTICAL
                addView(langSegment { redraw() })
            }, lp().margins(context, b = 18))
            addView(android.widget.FrameLayout(context).apply {
                background = rounded(Color.WHITE, dpf(18f))
                setPadding(dp(14), dp(10), dp(14), dp(10))
                addView(android.widget.ImageView(context).apply {
                    setImageResource(R.drawable.avip_solar_logo_stacked)
                    adjustViewBounds = true
                    contentDescription = "AVIP Solar"
                }, android.widget.FrameLayout.LayoutParams(WRAP, dp(76)))
            }, lp(WRAP, WRAP))
            addView(text(title, 26f, Color.WHITE, bold = true) { setLineSpacing(0f, 1.1f) }, lp().margins(context, t = 22))
            addView(text(subtitle, 15f, 0xFFCFE3D7.toInt()) { setLineSpacing(0f, 1.15f) }, lp().margins(context, t = 6))
        }
        form = vertical(24) {
            background = android.graphics.drawable.GradientDrawable().apply {
                setColor(Ui.BG)
                cornerRadii = floatArrayOf(dpf(28f), dpf(28f), dpf(28f), dpf(28f), 0f, 0f, 0f, 0f)
            }
        }
        val root = vertical {
            setBackgroundColor(Ui.BRAND)
            addView(head)
            addView(form, lp(MATCH, 0, 1f))
        }
        setContentView(ScrollView(this).apply {
            isFillViewport = true
            setBackgroundColor(Ui.BG)
            addView(root)
        })
        return form
    }

    private fun redraw() {
        if (Session.mustSetPin(this) && Session.token(this).isNotBlank()) showSetPin() else showLogin()
    }

    private fun showLogin() {
        val f = frame(tr("नमस्ते!\nअपने solar का हाल देखें", "Welcome!\nTrack your solar system"), tr("Progress, documents, referral और support — सब एक जगह।", "Progress, documents, referrals and support — all in one place."))
        val mobile = field(f, "Mobile number", typedMobile.ifBlank { Session.mobile(this) }, tr("10 अंकों का number", "10-digit number"), InputType.TYPE_CLASS_PHONE, R.drawable.ic_call, 13) {}
        val pin = field(f, tr("4 अंकों का PIN", "4-digit PIN"), "", "••••", InputType.TYPE_CLASS_NUMBER or InputType.TYPE_NUMBER_VARIATION_PASSWORD, R.drawable.ic_lock, 4) {}
        mobile.onChange { typedMobile = it }
        f.addView(text(tr("PIN भूल गए?", "Forgot PIN?"), 14f, Ui.BRAND, bold = true) {
            gravity = Gravity.END
            setPadding(0, dp(10), 0, dp(10))
            setOnClickListener { forgot(mobile) }
        }, lp())
        f.addView(pillButton(tr("Login करें", "Login"), Ui.BRAND, Color.WHITE, heightDp = 56) {
            val m = mobile.text.toString().filter { it.isDigit() }.takeLast(10)
            val p = pin.text.toString().trim()
            if (m.length != 10) { mobile.error = tr("10 अंकों का number डालें", "Enter a 10-digit number"); return@pillButton }
            if (p.length != 4) { pin.error = tr("4 अंकों का PIN", "4-digit PIN"); return@pillButton }
            busy(tr("Login हो रहा है…", "Logging in…"), {
                Api.call(this, "login", JSONObject().put("mobile", m).put("pin", p).put("token", ""))
            }) { o ->
                val must = o.optBoolean("mustSetPin")
                Session.save(this, o.optString("token"), o.optString("name"), m, must)
                if (must) showSetPin() else openHome()
            }
        }, lp().margins(this, t = 8))
        f.addView(note(tr("पहली बार? AVIP office से WhatsApp पर मिला temporary PIN डालें। उसके बाद आप अपना नया PIN बनाएँगे।", "First time? Enter the temporary PIN the AVIP office sent you on WhatsApp. You will then set your own PIN."), Ui.SUN_LIGHT, Ui.SUN_TEXT), lp().margins(this, t = 18))
        f.addView(text(tr("मदद चाहिए? Call करें 92881 76289", "Need help? Call 92881 76289"), 14f, Ui.MUTED) {
            gravity = Gravity.CENTER
            setPadding(0, dp(12), 0, dp(12))
            setOnClickListener { dial("9288176289") }
        }, lp())
        f.addView(text("Privacy Policy", 13f, Ui.MUTED) {
            gravity = Gravity.CENTER
            paintFlags = paintFlags or android.graphics.Paint.UNDERLINE_TEXT_FLAG
            setPadding(0, dp(4), 0, dp(12))
            setOnClickListener { openUrl(AppInfo.PRIVACY_URL) }
        }, lp())
    }

    private fun forgot(mobile: EditText) {
        val m = mobile.text.toString().filter { it.isDigit() }.takeLast(10)
        if (m.length != 10) { mobile.error = tr("पहले अपना 10 अंकों का number डालें", "First enter your 10-digit number"); mobile.requestFocus(); return }
        confirm(tr("PIN भूल गए?", "Forgot PIN?"), tr("AVIP office को नया PIN भेजने की request जाएगी। Office WhatsApp पर $m पर नया temporary PIN भेजेगा।", "A request for a new PIN will go to the AVIP office. The office will send a new temporary PIN on WhatsApp to $m."), tr("Request भेजें", "Send request")) {
            busy(tr("Request भेज रहे हैं…", "Sending request…"), {
                Api.call(this, "forgotPin", JSONObject().put("mobile", m).put("token", ""))
            }) { o -> message(tr("Request भेज दी गई", "Request sent"), o.optString("message")) }
        }
    }

    private fun showSetPin() {
        val f = frame(tr("अपना नया PIN बनाएँ", "Set your new PIN"), tr("नमस्ते ${Session.name(this)} जी — पहली बार login पर office वाला PIN बदलना ज़रूरी है।", "Hello ${Session.name(this)} — on first login you must replace the office PIN with your own."))
        val numPass = InputType.TYPE_CLASS_NUMBER or InputType.TYPE_NUMBER_VARIATION_PASSWORD
        val pin1 = field(f, tr("नया 4 अंकों का PIN", "New 4-digit PIN"), "", "••••", numPass, R.drawable.ic_lock, 4) {}
        val pin2 = field(f, tr("PIN दोबारा डालें", "Enter the PIN again"), "", "••••", numPass, R.drawable.ic_lock, 4) {}
        f.addView(vertical {
            listOf(
                tr("1234, 0000, 1111 जैसा आसान PIN नहीं चलेगा", "Easy PINs like 1234, 0000, 1111 are not allowed"),
                tr("AVIP office भी आपका PIN नहीं देख सकता", "Even the AVIP office cannot see your PIN"),
                tr("भूल गए तो login screen पर “PIN भूल गए?” दबाएँ", "If you forget it, tap “Forgot PIN?” on the login screen"),
            ).forEach { line ->
                addView(horizontal {
                    addView(text("✓", 14f, Ui.GREEN, bold = true), lp(WRAP, WRAP).margins(context, r = 8))
                    addView(text(line, 14f, Ui.TEXT), lp(0, WRAP, 1f))
                }, lp().margins(context, t = 6))
            }
        }, lp().margins(this, t = 16))
        f.addView(pillButton(tr("PIN save करें", "Save PIN"), Ui.BRAND, Color.WHITE, heightDp = 56) {
            val a = pin1.text.toString().trim()
            val b = pin2.text.toString().trim()
            if (a.length != 4) { pin1.error = tr("4 अंक", "4 digits"); return@pillButton }
            if (a != b) { pin2.error = tr("दोनों PIN एक जैसे नहीं हैं", "The two PINs do not match"); return@pillButton }
            busy(tr("PIN save हो रहा है…", "Saving PIN…"), {
                Api.call(this, "setPin", JSONObject().put("newPin", a))
            }) { o ->
                Session.save(this, o.optString("token"), o.optString("name"), Session.mobile(this), false)
                toast(tr("नया PIN save हो गया", "New PIN saved"))
                openHome()
            }
        }, lp().margins(this, t = 22))
        f.addView(text("Logout", 14f, Ui.MUTED, bold = true) {
            gravity = Gravity.CENTER
            setPadding(0, dp(14), 0, dp(14))
            setOnClickListener { Session.clear(this@LoginActivity); showLogin() }
        }, lp())
    }

    private fun openHome() {
        startActivity(Intent(this, MainActivity::class.java))
        finish()
    }
}
