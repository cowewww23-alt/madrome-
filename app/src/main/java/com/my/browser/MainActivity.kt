package com.my.browser

import android.animation.TimeInterpolator
import android.annotation.SuppressLint
import android.app.Activity
import android.app.AlertDialog
import android.app.DownloadManager
import android.content.Intent
import android.content.SharedPreferences
import android.graphics.Bitmap
import android.graphics.Color
import android.graphics.ImageDecoder
import android.graphics.RenderEffect
import android.graphics.Shader
import android.graphics.Typeface
import android.graphics.drawable.AnimatedImageDrawable
import android.graphics.drawable.GradientDrawable
import android.graphics.drawable.LayerDrawable
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.os.Environment
import android.os.Message
import android.text.Editable
import android.text.InputType
import android.text.TextWatcher
import android.view.Gravity
import android.view.View
import android.view.ViewGroup
import android.view.animation.AccelerateInterpolator
import android.view.animation.BounceInterpolator
import android.view.animation.DecelerateInterpolator
import android.view.animation.OvershootInterpolator
import android.view.inputmethod.EditorInfo
import android.view.inputmethod.InputMethodManager
import android.webkit.ValueCallback
import android.webkit.URLUtil
import android.webkit.WebChromeClient
import android.webkit.WebResourceRequest
import android.webkit.WebResourceResponse
import android.webkit.WebSettings
import android.webkit.WebView
import android.webkit.WebViewClient
import android.widget.EditText
import android.widget.FrameLayout
import android.widget.HorizontalScrollView
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.SeekBar
import android.widget.Switch
import android.widget.TextView
import android.widget.Toast
import android.widget.VideoView
import org.json.JSONArray
import java.io.ByteArrayInputStream

private const val HOME = "https://home.local/"
private const val DESKTOP_UA = "Mozilla/5.0 (X11; Linux x86_64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/124.0.0.0 Safari/537.36"
private const val DEF_PHRASES = "Привет!\nДобро пожаловать в мой браузер\nИщи что угодно"
private const val DEF_LINKS = "Google|google.com\nYouTube|youtube.com\nWikipedia|wikipedia.org\nGitHub|github.com\nTelegram|web.telegram.org\nКарты|maps.google.com"
private val COLORS = intArrayOf(0xFFFFFF, 0x000000, 0x4FC3F7, 0xBA68C8, 0xFF8A65, 0x81C784, 0xFFD54F, 0xF06292, 0x1B1035, 0x0F3D5E)
private val FONT_FACES = arrayOf("sans-serif", "serif", "monospace", "casual", "sans-serif-condensed")
private val FONT_CSS = arrayOf("system-ui,sans-serif", "Georgia,serif", "monospace", "cursive", "'Roboto Condensed',sans-serif")

private const val HOME_HTML = """<!DOCTYPE html><html><head><meta charset="utf-8">
<meta name="viewport" content="width=device-width,initial-scale=1,user-scalable=no">
<style>
*{box-sizing:border-box;-webkit-tap-highlight-color:transparent}
html,body{margin:0;height:100%;background:transparent;color:%TC%;font-family:%FF%;overflow:hidden}
body{display:flex;flex-direction:column;align-items:center;justify-content:center;padding:70px 20px 90px}
.sh{text-shadow:0 2px 18px rgba(0,0,0,.45)}
#clock{font-size:%CS%px;font-weight:200;line-height:1;display:%CD%}
#type{font-size:%TS%px;min-height:1.5em;margin:12px 0 26px;text-align:center}
#cur{display:inline-block;width:2px;height:1.05em;margin-left:3px;background:%AC%;vertical-align:-.15em;animation:bl 1s steps(1) infinite}
@keyframes bl{50%{opacity:0}}
form{width:100%;max-width:520px;margin-bottom:28px}
input{width:100%;height:52px;border-radius:26px;border:1px solid rgba(255,255,255,.4);background:linear-gradient(180deg,rgba(255,255,255,.3),rgba(255,255,255,.08));color:%TC%;padding:0 22px;font:inherit;font-size:16px;outline:none;box-shadow:0 10px 30px rgba(0,0,0,.25),inset 0 1px 0 rgba(255,255,255,.55)}
input::placeholder{color:%TC%;opacity:.6}
input:focus{border-color:%AC%;box-shadow:0 0 0 3px %AC%55,0 10px 30px rgba(0,0,0,.25)}
#grid{display:flex;flex-wrap:wrap;justify-content:center;gap:18px 16px;max-width:560px}
a.t{display:flex;flex-direction:column;align-items:center;width:78px;color:inherit;text-decoration:none;font-size:12px;text-align:center;opacity:0;transform:translateY(18px) scale(.9);animation:in .5s cubic-bezier(.2,1.4,.4,1) forwards}
a.t i{width:%TL%px;height:%TL%px;border-radius:50%;display:flex;align-items:center;justify-content:center;font-style:normal;font-size:calc(%TL%px*.42);font-weight:600;color:#fff;margin-bottom:7px;border:1px solid rgba(255,255,255,.5);box-shadow:0 8px 20px rgba(0,0,0,.28),inset 0 1px 0 rgba(255,255,255,.6)}
a.t:active i{transform:scale(.88)}
@keyframes in{to{opacity:1;transform:none}}
</style></head><body>
<div id="clock" class="sh"></div>
<div id="type" class="sh"><span id="t"></span><span id="cur"></span></div>
<form id="f"><input id="q" placeholder="Поиск или адрес" autocomplete="off"></form>
<div id="grid" class="sh"></div>
<script>
var P=%PH%,L=%LK%,SP=%SP%,CU=%CU%;
if(!CU)document.getElementById('cur').style.display='none';
var el=document.getElementById('t'),pi=0,pj=0,del=false;
function tick(){
 if(!P.length)return;
 var s=P[pi%P.length];
 if(!del){pj++;el.textContent=s.slice(0,pj);
  if(pj>=s.length){del=true;return setTimeout(tick,1500);}
  return setTimeout(tick,SP*(0.6+Math.random()*0.8));}
 pj--;el.textContent=s.slice(0,pj);
 if(pj<=0){del=false;pi++;}
 setTimeout(tick,SP/2);
}
tick();
function clk(){var d=new Date();document.getElementById('clock').textContent=('0'+d.getHours()).slice(-2)+':'+('0'+d.getMinutes()).slice(-2);}
clk();setInterval(clk,10000);
var g=document.getElementById('grid');
L.forEach(function(l,n){
 var u=l[1];if(!/^[a-z]+:\/\//i.test(u))u='https://'+u;
 var h=0;for(var k=0;k<l[0].length;k++)h=(h*31+l[0].charCodeAt(k))%360;
 var a=document.createElement('a');a.className='t';a.href=u;a.style.animationDelay=(n*70)+'ms';
 var ic=document.createElement('i');ic.textContent=l[0].charAt(0).toUpperCase();
 ic.style.background='linear-gradient(135deg,hsl('+h+',70%,62%),hsl('+((h+40)%360)+',70%,42%))';
 var sp=document.createElement('span');sp.textContent=l[0];
 a.appendChild(ic);a.appendChild(sp);g.appendChild(a);
});
document.getElementById('f').onsubmit=function(e){e.preventDefault();var q=document.getElementById('q').value.trim();if(q){location.href='mybrowser://search?q='+encodeURIComponent(q);}};
</script></body></html>"""

class MainActivity : Activity() {
    private val M = ViewGroup.LayoutParams.MATCH_PARENT
    private val W = ViewGroup.LayoutParams.WRAP_CONTENT
    private lateinit var sp: SharedPreferences
    private lateinit var root: FrameLayout
    private lateinit var bgLayer: FrameLayout
    private lateinit var bgImage: ImageView
    private lateinit var videoView: VideoView
    private lateinit var dim: View
    private lateinit var particles: ParticleView
    private lateinit var holder: FrameLayout
    private lateinit var prog: View
    private lateinit var top: LinearLayout
    private lateinit var bottom: LinearLayout
    private lateinit var url: EditText
    private lateinit var reloadBtn: TextView
    private lateinit var tabBtn: TextView
    private lateinit var panel: ScrollView
    private val btns = mutableListOf<TextView>()
    private val tabs = mutableListOf<WebView>()
    private var cur = 0
    private var barsHidden = false
    private var dirtyHome = false
    private var insT = 0
    private var insB = 0
    private var fileCb: ValueCallback<Array<Uri>>? = null
    private var custom: View? = null
    private var customCb: WebChromeClient.CustomViewCallback? = null

    // ================= стиль =================
    private fun dp(x: Int) = (x * resources.displayMetrics.density).toInt()
    private fun ms() = sp.getInt("anim", 350).toLong()
    private fun accent() = sp.getInt("accent", 0x4FC3F7) or 0xFF000000.toInt()
    private fun css(c: Int) = String.format("#%06X", c and 0xFFFFFF)

    private fun interp(): TimeInterpolator = when (sp.getInt("ease", 0)) {
        0 -> OvershootInterpolator(2.5f)
        1 -> DecelerateInterpolator(2f)
        else -> BounceInterpolator()
    }

    private fun tf(): Typeface = Typeface.create(FONT_FACES[sp.getInt("font", 0).coerceIn(0, 4)], Typeface.NORMAL)

    private fun defs(e: String, f: String): Int = when (f) {
        "color" -> 0xFFFFFF
        "alpha" -> if (e == "btn") 18 else 22
        "radius" -> if (e == "top" || e == "bottom") 28 else 22
        else -> 60
    }

    private fun v(e: String, f: String) = sp.getInt("$e.$f", defs(e, f))

    private fun glass(e: String): LayerDrawable {
        val c = v(e, "color")
        val a = v(e, "alpha") * 255 / 100
        val r = dp(v(e, "radius")).toFloat()
        val s = v(e, "stroke") * 255 / 100
        val fill = GradientDrawable()
        fill.cornerRadius = r
        fill.setColor(Color.argb(a, Color.red(c), Color.green(c), Color.blue(c)))
        val shine = GradientDrawable(
            GradientDrawable.Orientation.TOP_BOTTOM,
            intArrayOf(Color.argb(s / 2, 255, 255, 255), Color.TRANSPARENT, Color.argb(s / 5, 255, 255, 255))
        )
        shine.cornerRadius = r
        val edge = GradientDrawable()
        edge.cornerRadius = r
        edge.setColor(Color.TRANSPARENT)
        edge.setStroke(dp(1), Color.argb(s, 255, 255, 255))
        return LayerDrawable(arrayOf(fill, shine, edge))
    }

    private fun restyle() {
        val tc = sp.getInt("tc", 0xFFFFFF) or 0xFF000000.toInt()
        val bs = dp(sp.getInt("bs", 44))
        val face = tf()
        top.background = glass("top")
        bottom.background = glass("bottom")
        url.background = glass("url")
        url.setTextColor(tc)
        url.setHintTextColor((tc and 0xFFFFFF) or 0x88000000.toInt())
        url.typeface = face
        url.textSize = sp.getInt("ts", 15).toFloat()
        url.layoutParams.height = bs
        for (b in btns) {
            b.background = glass("btn")
            b.setTextColor(tc)
            b.typeface = face
            b.layoutParams?.height = bs
        }
        reloadBtn.layoutParams.width = bs
        prog.setBackgroundColor(accent())
        layoutBars()
    }

    private fun layoutBars() {
        val g = dp(sp.getInt("gap", 10))
        val bs = dp(sp.getInt("bs", 44))
        (top.layoutParams as FrameLayout.LayoutParams).setMargins(g, g + insT, g, 0)
        (bottom.layoutParams as FrameLayout.LayoutParams).setMargins(g, 0, g, g + insB)
        (panel.layoutParams as FrameLayout.LayoutParams).setMargins(dp(10), 0, dp(10), g + bs + dp(24) + insB)
        (prog.layoutParams as FrameLayout.LayoutParams).topMargin = insT
        top.requestLayout(); bottom.requestLayout(); panel.requestLayout(); prog.requestLayout(); url.requestLayout()
    }

    private fun pop(vw: View) {
        vw.animate().cancel()
        vw.scaleX = 0.8f
        vw.scaleY = 0.8f
        vw.animate().scaleX(1f).scaleY(1f).setDuration(ms()).setInterpolator(interp()).start()
    }

    private fun btn(t: String, f: () -> Unit): TextView {
        val tv = TextView(this)
        tv.text = t
        tv.textSize = 18f
        tv.gravity = Gravity.CENTER
        tv.setOnClickListener { pop(tv); f() }
        btns.add(tv)
        return tv
    }

    // ================= настройки: запись =================
    private fun sav(k: String, x: Int) { sp.edit().putInt(k, x).apply(); changed(k) }
    private fun savS(k: String, x: String) { sp.edit().putString(k, x).apply(); changed(k) }
    private fun savB(k: String, x: Boolean) { sp.edit().putBoolean(k, x).apply(); changed(k) }

    private fun changed(k: String) {
        dirtyHome = true
        restyle()
        applyBgFx()
        applyParticles()
        if ((k == "dark" || k == "desk") && tabs.isNotEmpty()) {
            tabs.forEach { applyWebSettings(it) }
            if (tabs[cur].url != HOME) tabs[cur].reload()
        }
    }

    // ================= создание =================
    override fun onCreate(b: Bundle?) {
        super.onCreate(b)
        sp = getSharedPreferences("style", MODE_PRIVATE)
        window.statusBarColor = Color.TRANSPARENT
        window.navigationBarColor = Color.TRANSPARENT

        root = FrameLayout(this)
        root.setBackgroundColor(0xFF101018.toInt())
        root.systemUiVisibility = View.SYSTEM_UI_FLAG_LAYOUT_STABLE or
            View.SYSTEM_UI_FLAG_LAYOUT_FULLSCREEN or View.SYSTEM_UI_FLAG_LAYOUT_HIDE_NAVIGATION

        // фон: градиент / картинка / видео + затемнение
        bgLayer = FrameLayout(this)
        videoView = VideoView(this)
        videoView.visibility = View.GONE
        videoView.setOnPreparedListener { mp ->
            mp.isLooping = true
            mp.setVolume(0f, 0f)
            fitVideo(mp.videoWidth, mp.videoHeight)
        }
        videoView.setOnErrorListener { _, _, _ -> true }
        bgImage = ImageView(this)
        bgImage.scaleType = ImageView.ScaleType.CENTER_CROP
        bgImage.visibility = View.GONE
        dim = View(this)
        bgLayer.addView(videoView, FrameLayout.LayoutParams(M, M, Gravity.CENTER))
        bgLayer.addView(bgImage, FrameLayout.LayoutParams(M, M))
        bgLayer.addView(dim, FrameLayout.LayoutParams(M, M))
        root.addView(bgLayer, FrameLayout.LayoutParams(M, M))

        holder = FrameLayout(this)
        root.addView(holder, FrameLayout.LayoutParams(M, M))
        particles = ParticleView(this)

        prog = View(this)
        prog.pivotX = 0f
        prog.scaleX = 0f
        prog.visibility = View.GONE
        root.addView(prog, FrameLayout.LayoutParams(M, dp(3), Gravity.TOP))

        url = EditText(this)
        url.setSingleLine()
        url.hint = "Поиск или адрес"
        url.setPadding(dp(16), 0, dp(16), 0)
        url.inputType = InputType.TYPE_TEXT_VARIATION_URI
        url.imeOptions = EditorInfo.IME_ACTION_GO
        url.setOnEditorActionListener { _, _, _ -> go(url.text.toString()); true }
        url.setOnFocusChangeListener { _, f -> if (f) url.post { url.selectAll() } }

        top = LinearLayout(this)
        top.gravity = Gravity.CENTER_VERTICAL
        top.setPadding(dp(8), dp(8), dp(8), dp(8))
        top.addView(url, LinearLayout.LayoutParams(0, dp(44), 1f))
        reloadBtn = btn("↻") { tabs[cur].reload() }
        top.addView(reloadBtn, LinearLayout.LayoutParams(dp(44), dp(44)).apply { leftMargin = dp(8) })
        root.addView(top, FrameLayout.LayoutParams(M, W, Gravity.TOP))

        bottom = LinearLayout(this)
        bottom.gravity = Gravity.CENTER
        bottom.setPadding(dp(6), dp(6), dp(6), dp(6))
        tabBtn = btn("1") { showTabs() }
        val items = listOf(
            btn("‹") { if (tabs[cur].canGoBack()) tabs[cur].goBack() },
            btn("›") { if (tabs[cur].canGoForward()) tabs[cur].goForward() },
            btn("⌂") { goHome(tabs[cur]) },
            tabBtn,
            btn("+") { newTab(null) },
            btn("⚙") { togglePanel() }
        )
        for (x in items) {
            bottom.addView(x, LinearLayout.LayoutParams(0, dp(44), 1f).apply { setMargins(dp(4), 0, dp(4), 0) })
        }
        root.addView(bottom, FrameLayout.LayoutParams(M, W, Gravity.BOTTOM))

        buildPanel()
        setContentView(root)

        root.setOnApplyWindowInsetsListener { _, ins ->
            insT = ins.systemWindowInsetTop
            insB = ins.systemWindowInsetBottom
            layoutBars()
            ins
        }

        restyle()
        applyBgFx()
        applyBgFile()
        applyParticles()
        newTab(intent?.data?.toString())

        // эффектное появление панелей
        top.translationY = -dp(160).toFloat(); top.alpha = 0f
        bottom.translationY = dp(160).toFloat(); bottom.alpha = 0f
        barsHidden = true
        root.post { bars(true) }
    }

    // ================= фон и частицы =================
    private fun fitVideo(vw: Int, vh: Int) {
        if (vw == 0 || vh == 0 || root.width == 0) return
        val s = maxOf(root.width / vw.toFloat(), root.height / vh.toFloat())
        videoView.layoutParams = FrameLayout.LayoutParams((vw * s).toInt(), (vh * s).toInt(), Gravity.CENTER)
    }

    private fun applyBgFx() {
        val a = 0xFF000000.toInt()
        bgLayer.background = GradientDrawable(
            GradientDrawable.Orientation.TL_BR,
            intArrayOf(sp.getInt("g1", 0x1B1035) or a, sp.getInt("g2", 0x0F3D5E) or a)
        )
        dim.setBackgroundColor(Color.argb(sp.getInt("bg_dim", 25) * 255 / 100, 0, 0, 0))
        if (Build.VERSION.SDK_INT >= 31) {
            val r = sp.getInt("bg_blur", 0).toFloat()
            bgImage.setRenderEffect(if (r > 0f) RenderEffect.createBlurEffect(r, r, Shader.TileMode.CLAMP) else null)
        }
    }

    private fun applyBgFile() {
        videoView.stopPlayback()
        videoView.visibility = View.GONE
        (bgImage.drawable as? AnimatedImageDrawable)?.stop()
        bgImage.setImageDrawable(null)
        bgImage.visibility = View.GONE
        val s = sp.getString("bg_uri", null) ?: return
        try {
            val u = Uri.parse(s)
            if (sp.getString("bg_type", "image") == "video") {
                videoView.visibility = View.VISIBLE
                videoView.setVideoURI(u)
                videoView.start()
            } else {
                val src = ImageDecoder.createSource(contentResolver, u)
                val dr = ImageDecoder.decodeDrawable(src) { dec, info, _ ->
                    val m = maxOf(info.size.width, info.size.height)
                    if (m > 2048) dec.setTargetSampleSize((m + 2047) / 2048)
                }
                bgImage.setImageDrawable(dr)
                bgImage.visibility = View.VISIBLE
                if (dr is AnimatedImageDrawable) {
                    dr.repeatCount = AnimatedImageDrawable.REPEAT_INFINITE
                    dr.start()
                }
            }
        } catch (e: Exception) {
            Toast.makeText(this, "Не удалось открыть фон", Toast.LENGTH_SHORT).show()
        }
    }

    private fun placeParticles() {
        val over = sp.getBoolean("pover", false)
        val ip = root.indexOfChild(particles)
        val ih = root.indexOfChild(holder)
        if (ip == -1) {
            root.addView(particles, if (over) ih + 1 else ih, FrameLayout.LayoutParams(M, M))
        } else if ((ip > ih) != over) {
            root.removeView(particles)
            val h2 = root.indexOfChild(holder)
            root.addView(particles, if (over) h2 + 1 else h2, FrameLayout.LayoutParams(M, M))
        }
    }

    private fun applyParticles() {
        placeParticles()
        particles.configure(
            sp.getInt("pmode", 1), sp.getInt("pcount", 70),
            sp.getInt("pspeed", 100) / 100f, sp.getInt("psize", 100) / 100f,
            sp.getInt("pwind", 0) / 100f, sp.getInt("pcolor", 0xFFFFFF)
        )
    }

    private fun pickBg() {
        val i = Intent(Intent.ACTION_OPEN_DOCUMENT)
        i.addCategory(Intent.CATEGORY_OPENABLE)
        i.type = "*/*"
        i.putExtra(Intent.EXTRA_MIME_TYPES, arrayOf("image/*", "video/*"))
        i.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION or Intent.FLAG_GRANT_PERSISTABLE_URI_PERMISSION)
        startActivityForResult(i, 1)
    }

    @Suppress("DEPRECATION")
    override fun onActivityResult(rc: Int, res: Int, d: Intent?) {
        super.onActivityResult(rc, res, d)
        if (rc == 1 && res == RESULT_OK && d?.data != null) {
            val u = d.data!!
            try { contentResolver.takePersistableUriPermission(u, Intent.FLAG_GRANT_READ_URI_PERMISSION) } catch (e: Exception) { }
            val mt = contentResolver.getType(u) ?: ""
            sp.edit().putString("bg_uri", u.toString()).putString("bg_type", if (mt.startsWith("video")) "video" else "image").apply()
            applyBgFile()
        }
        if (rc == 2) {
            fileCb?.onReceiveValue(WebChromeClient.FileChooserParams.parseResult(res, d))
            fileCb = null
        }
    }

    // ================= вкладки =================
    private fun homeHtml(): String {
        val ph = JSONArray(sp.getString("h_phr", DEF_PHRASES)!!.split("\n").map { it.trim() }.filter { it.isNotEmpty() })
        val lk = JSONArray()
        for (ln in sp.getString("h_links", DEF_LINKS)!!.split("\n")) {
            val p = ln.split("|")
            if (p.size >= 2 && p[1].isNotBlank()) lk.put(JSONArray(listOf(p[0].trim(), p[1].trim())))
        }
        return HOME_HTML
            .replace("%TC%", css(sp.getInt("tc", 0xFFFFFF)))
            .replace("%AC%", css(sp.getInt("accent", 0x4FC3F7)))
            .replace("%FF%", FONT_CSS[sp.getInt("font", 0).coerceIn(0, 4)])
            .replace("%CS%", sp.getInt("h_clocksize", 64).toString())
            .replace("%CD%", if (sp.getBoolean("h_clock", true)) "block" else "none")
            .replace("%TS%", sp.getInt("h_size", 22).toString())
            .replace("%TL%", sp.getInt("h_tile", 60).toString())
            .replace("%CU%", sp.getBoolean("h_cursor", true).toString())
            .replace("%SP%", sp.getInt("h_speed", 70).toString())
            .replace("%PH%", ph.toString())
            .replace("%LK%", lk.toString())
    }

    private fun fix(t0: String): String {
        val t = t0.trim()
        return when {
            t.contains("://") -> t
            t.contains(".") && !t.contains(" ") -> "https://$t"
            else -> (sp.getString("search", "https://duckduckgo.com/?q=") ?: "https://duckduckgo.com/?q=") + Uri.encode(t)
        }
    }

    private fun goHome(w: WebView) {
        val h = (sp.getString("home", "") ?: "").trim()
        w.loadUrl(if (h.isEmpty()) HOME else fix(h))
    }

    @Suppress("DEPRECATION")
    private fun applyWebSettings(w: WebView) {
        val dark = sp.getBoolean("dark", false) && w.url != HOME
        if (Build.VERSION.SDK_INT >= 33) {
            w.settings.isAlgorithmicDarkeningAllowed = dark
        } else {
            w.settings.forceDark = if (dark) WebSettings.FORCE_DARK_ON else WebSettings.FORCE_DARK_OFF
        }
        val desk = sp.getBoolean("desk", false)
        w.settings.userAgentString = if (desk) DESKTOP_UA else null
        w.settings.useWideViewPort = desk
        w.settings.loadWithOverviewMode = desk
    }

    private fun showProgress(p: Int) {
        if (p >= 100) {
            prog.animate().alpha(0f).setDuration(300).withEndAction { prog.visibility = View.GONE }.start()
        } else {
            prog.animate().cancel()
            prog.alpha = 1f
            prog.visibility = View.VISIBLE
            prog.animate().scaleX(p / 100f).setDuration(150).start()
        }
    }

    @SuppressLint("SetJavaScriptEnabled")
    private fun newTab(u: String?, load: Boolean = true): WebView {
        val w = WebView(this)
        w.setBackgroundColor(Color.TRANSPARENT)
        w.settings.javaScriptEnabled = true
        w.settings.domStorageEnabled = true
        w.settings.builtInZoomControls = true
        w.settings.displayZoomControls = false
        w.settings.mediaPlaybackRequiresUserGesture = false
        w.settings.setSupportMultipleWindows(true)
        applyWebSettings(w)

        w.webViewClient = object : WebViewClient() {
            override fun onPageStarted(view: WebView?, u2: String?, f: Bitmap?) {
                if (view == null) return
                val isHome = u2 == HOME
                view.setBackgroundColor(if (isHome) Color.TRANSPARENT else Color.WHITE)
                applyWebSettings(view)
                if (tabs.getOrNull(cur) === view) {
                    bars(true)
                    if (!url.hasFocus()) url.setText(if (isHome) "" else (u2 ?: ""))
                }
            }

            override fun shouldOverrideUrlLoading(view: WebView?, r: WebResourceRequest?): Boolean {
                val uri = r?.url ?: return false
                return when (uri.scheme) {
                    "http", "https", "about", "data", "javascript", "blob", "file" -> false
                    "mybrowser" -> {
                        go(uri.getQueryParameter("q") ?: "")
                        true
                    }
                    else -> {
                        try {
                            startActivity(Intent(Intent.ACTION_VIEW, uri))
                        } catch (e: Exception) {
                        }
                        true
                    }
                }
            }

            override fun shouldInterceptRequest(view: WebView?, r: WebResourceRequest?): WebResourceResponse? {
                val uri = r?.url ?: return null
                if (uri.host != "home.local") return null
                val p = uri.path
                if (p.isNullOrEmpty() || p == "/") {
                    return WebResourceResponse("text/html", "utf-8", ByteArrayInputStream(homeHtml().toByteArray()))
                }
                return WebResourceResponse("text/plain", "utf-8", 404, "Not Found", emptyMap(), ByteArrayInputStream(ByteArray(0)))
            }
        }

        w.webChromeClient = object : WebChromeClient() {
            override fun onProgressChanged(view: WebView?, p: Int) {
                if (tabs.getOrNull(cur) === view) showProgress(p)
            }

            override fun onCreateWindow(v2: WebView?, dialog: Boolean, gesture: Boolean, msg: Message?): Boolean {
                val m = msg ?: return false
                val t = m.obj as? WebView.WebViewTransport ?: return false
                t.webView = newTab(null, false)
                m.sendToTarget()
                return true
            }

            override fun onShowFileChooser(wv: WebView?, cb: ValueCallback<Array<Uri>>?, params: WebChromeClient.FileChooserParams?): Boolean {
                fileCb?.onReceiveValue(null)
                fileCb = cb
                return try {
                    startActivityForResult(params!!.createIntent(), 2)
                    true
                } catch (e: Exception) {
                    fileCb = null
                    false
                }
            }

            override fun onShowCustomView(view: View?, cb: WebChromeClient.CustomViewCallback?) {
                if (view == null) return
                custom = view
                customCb = cb
                view.setBackgroundColor(Color.BLACK)
                root.addView(view, FrameLayout.LayoutParams(M, M))
                window.decorView.systemUiVisibility = View.SYSTEM_UI_FLAG_FULLSCREEN or
                    View.SYSTEM_UI_FLAG_HIDE_NAVIGATION or View.SYSTEM_UI_FLAG_IMMERSIVE_STICKY
            }

            override fun onHideCustomView() { hideCustom() }
        }

        w.setOnScrollChangeListener { _, _, y, _, oy ->
            if (y > oy + 8) bars(false) else if (y < oy - 8) bars(true)
        }

        w.setDownloadListener { d, _, cd, mime, _ ->
            try {
                val r = DownloadManager.Request(Uri.parse(d))
                r.setMimeType(mime)
                r.setNotificationVisibility(DownloadManager.Request.VISIBILITY_VISIBLE_NOTIFY_COMPLETED)
                r.setDestinationInExternalPublicDir(Environment.DIRECTORY_DOWNLOADS, URLUtil.guessFileName(d, cd, mime))
                (getSystemService(DOWNLOAD_SERVICE) as DownloadManager).enqueue(r)
                Toast.makeText(this, "Загрузка…", Toast.LENGTH_SHORT).show()
            } catch (e: Exception) {
                Toast.makeText(this, "Не удалось скачать", Toast.LENGTH_SHORT).show()
            }
        }

        tabs.add(w)
        select(tabs.size - 1)
        if (load) {
            if (u == null) goHome(w) else w.loadUrl(u)
        }
        return w
    }

    private fun hideCustom() {
        val vw = custom ?: return
        root.removeView(vw)
        custom = null
        customCb?.onCustomViewHidden()
        customCb = null
        window.decorView.systemUiVisibility = 0
    }

    private fun select(i: Int) {
        cur = i
        holder.removeAllViews()
        val w = tabs[i]
        holder.addView(w, FrameLayout.LayoutParams(M, M))
        w.alpha = 0f
        w.animate().alpha(1f).setDuration(ms()).start()
        val cu = w.url
        url.setText(if (cu == null || cu == HOME) "" else cu)
        tabBtn.text = tabs.size.toString()
        showProgress(100)
    }

    private fun closeTab() {
        val w = tabs.removeAt(cur)
        holder.removeAllViews()
        w.destroy()
        if (tabs.isEmpty()) newTab(null) else select(minOf(cur, tabs.size - 1))
    }

    private fun showTabs() {
        val names = tabs.mapIndexed<WebView, CharSequence> { i, w ->
            val t = w.title
            val n = if (t.isNullOrEmpty()) (if (w.url == HOME) "Стартовая страница" else w.url ?: "") else t
            "${i + 1}. $n"
        }.toTypedArray()
        AlertDialog.Builder(this)
            .setItems(names) { _, i -> select(i) }
            .setNeutralButton("Закрыть эту") { _, _ -> closeTab() }
            .setPositiveButton("Новая") { _, _ -> newTab(null) }
            .show()
    }

    private fun go(s: String) {
        if (s.isBlank()) return
        tabs[cur].loadUrl(fix(s))
        url.clearFocus()
        (getSystemService(INPUT_METHOD_SERVICE) as InputMethodManager).hideSoftInputFromWindow(url.windowToken, 0)
    }

    // ================= панели =================
    private fun bars(show: Boolean) {
        if (!show && !sp.getBoolean("hide", true)) return
        if (show != barsHidden) return
        barsHidden = !show
        val ip = interp()
        top.animate().translationY(if (show) 0f else -(top.height + dp(140)).toFloat())
            .alpha(if (show) 1f else 0f).setDuration(ms()).setInterpolator(ip).start()
        bottom.animate().translationY(if (show) 0f else (bottom.height + dp(140)).toFloat())
            .alpha(if (show) 1f else 0f).setDuration(ms()).setInterpolator(ip).start()
    }

    private fun togglePanel() {
        if (panel.visibility == View.VISIBLE) {
            panel.animate().translationY(dp(600).toFloat()).alpha(0f).setDuration(ms())
                .setInterpolator(AccelerateInterpolator())
                .withEndAction { panel.visibility = View.GONE }.start()
            if (dirtyHome) {
                dirtyHome = false
                tabs.forEach { if (it.url == HOME) it.reload() }
            }
        } else {
            bars(true)
            panel.visibility = View.VISIBLE
            panel.translationY = dp(600).toFloat()
            panel.alpha = 0f
            panel.animate().translationY(0f).alpha(1f).setDuration(ms()).setInterpolator(interp()).start()
        }
    }

    // ---- элементы панели настроек ----
    private fun lbl(t: String): TextView {
        val x = TextView(this)
        x.text = t
        x.setTextColor(Color.WHITE)
        x.alpha = 0.9f
        x.setPadding(0, dp(10), 0, dp(2))
        return x
    }

    private fun head(t: String): TextView {
        val x = TextView(this)
        x.text = t
        x.textSize = 18f
        x.setTypeface(x.typeface, Typeface.BOLD)
        x.setTextColor(accent())
        x.setPadding(0, dp(24), 0, dp(4))
        return x
    }

    private fun seek(title: String, key: String, mn: Int, mx: Int, def: Int, unit: String = ""): View {
        val l = LinearLayout(this)
        l.orientation = LinearLayout.VERTICAL
        val t = lbl("$title: ${sp.getInt(key, def)}$unit")
        val s = SeekBar(this)
        s.max = mx - mn
        s.progress = sp.getInt(key, def) - mn
        s.setOnSeekBarChangeListener(object : SeekBar.OnSeekBarChangeListener {
            override fun onProgressChanged(sb: SeekBar?, p: Int, fromUser: Boolean) {
                if (!fromUser) return
                t.text = "$title: ${p + mn}$unit"
                sav(key, p + mn)
            }
            override fun onStartTrackingTouch(sb: SeekBar?) {}
            override fun onStopTrackingTouch(sb: SeekBar?) {}
        })
        l.addView(t)
        l.addView(s)
        return l
    }

    private fun swatches(title: String, key: String): View {
        val l = LinearLayout(this)
        l.orientation = LinearLayout.VERTICAL
        l.addView(lbl(title))
        val sv = HorizontalScrollView(this)
        val row = LinearLayout(this)
        row.gravity = Gravity.CENTER_VERTICAL
        sv.addView(row)
        for (c in COLORS) {
            val sw = View(this)
            val bg = GradientDrawable()
            bg.shape = GradientDrawable.OVAL
            bg.setColor(c or 0xFF000000.toInt())
            bg.setStroke(dp(1), Color.WHITE)
            sw.background = bg
            sw.setOnClickListener { pop(sw); sav(key, c) }
            row.addView(sw, LinearLayout.LayoutParams(dp(34), dp(34)).apply { rightMargin = dp(10); topMargin = dp(4); bottomMargin = dp(4) })
        }
        val hex = EditText(this)
        hex.hint = "#HEX"
        hex.setTextColor(Color.WHITE)
        hex.setHintTextColor(0x88FFFFFF.toInt())
        hex.setSingleLine()
        hex.textSize = 13f
        hex.addTextChangedListener(object : TextWatcher {
            override fun afterTextChanged(s: Editable?) {
                val t = s.toString().trim().removePrefix("#")
                if (t.length == 6) t.toIntOrNull(16)?.let { sav(key, it) }
            }
            override fun beforeTextChanged(s: CharSequence?, a: Int, b: Int, c: Int) {}
            override fun onTextChanged(s: CharSequence?, a: Int, b: Int, c: Int) {}
        })
        row.addView(hex, LinearLayout.LayoutParams(dp(90), W))
        l.addView(sv)
        return l
    }

    private fun chips(title: String, key: String, opts: List<String>, def: Int): View {
        val l = LinearLayout(this)
        l.orientation = LinearLayout.VERTICAL
        l.addView(lbl(title))
        val sv = HorizontalScrollView(this)
        val row = LinearLayout(this)
        sv.addView(row)
        val cs = mutableListOf<TextView>()
        fun paint() {
            val sel = sp.getInt(key, def)
            cs.forEachIndexed { i, c ->
                val g = GradientDrawable()
                g.cornerRadius = dp(16).toFloat()
                g.setColor(if (i == sel) 0xFF4FC3F7.toInt() else 0x22FFFFFF)
                c.background = g
                c.setTextColor(if (i == sel) Color.BLACK else Color.WHITE)
            }
        }
        opts.forEachIndexed { i, o ->
            val c = TextView(this)
            c.text = o
            c.setPadding(dp(14), dp(7), dp(14), dp(7))
            c.setOnClickListener { pop(c); sav(key, i); paint() }
            cs.add(c)
            row.addView(c, LinearLayout.LayoutParams(W, W).apply { rightMargin = dp(8); topMargin = dp(4); bottomMargin = dp(4) })
        }
        paint()
        l.addView(sv)
        return l
    }

    private fun toggle(title: String, key: String, def: Boolean): View {
        val s = Switch(this)
        s.text = title
        s.setTextColor(Color.WHITE)
        s.setPadding(0, dp(10), 0, dp(10))
        s.isChecked = sp.getBoolean(key, def)
        s.setOnCheckedChangeListener { _, c -> savB(key, c) }
        return s
    }

    private fun field(title: String, key: String, def: String, multi: Boolean): View {
        val l = LinearLayout(this)
        l.orientation = LinearLayout.VERTICAL
        l.addView(lbl(title))
        val e = EditText(this)
        e.setText(sp.getString(key, def))
        e.setTextColor(Color.WHITE)
        e.setBackgroundColor(0x22FFFFFF)
        e.setPadding(dp(10), dp(8), dp(10), dp(8))
        e.textSize = 14f
        if (multi) {
            e.inputType = InputType.TYPE_CLASS_TEXT or InputType.TYPE_TEXT_FLAG_MULTI_LINE
            e.minLines = 3
            e.gravity = Gravity.TOP or Gravity.START
        } else {
            e.setSingleLine()
        }
        e.addTextChangedListener(object : TextWatcher {
            override fun afterTextChanged(s: Editable?) { savS(key, s.toString()) }
            override fun beforeTextChanged(s: CharSequence?, a: Int, b: Int, c: Int) {}
            override fun onTextChanged(s: CharSequence?, a: Int, b: Int, c: Int) {}
        })
        l.addView(e)
        return l
    }

    private fun buildPanel() {
        val col = LinearLayout(this)
        col.orientation = LinearLayout.VERTICAL
        col.setPadding(dp(18), dp(8), dp(18), dp(18))
        fun add(x: View) = col.addView(x)

        add(head("Панели (жидкое стекло)"))
        val els = listOf("top" to "Верхняя панель", "bottom" to "Нижняя панель", "url" to "Поле адреса", "btn" to "Кнопки")
        for ((e, n) in els) {
            add(lbl("— $n —").apply { setTypeface(typeface, Typeface.BOLD) })
            add(swatches("Цвет", "$e.color"))
            add(seek("Прозрачность", "$e.alpha", 0, 100, defs(e, "alpha"), "%"))
            add(seek("Скругление", "$e.radius", 0, 40, defs(e, "radius"), "dp"))
            add(seek("Блик и обводка", "$e.stroke", 0, 100, defs(e, "stroke"), "%"))
        }

        add(head("Интерфейс"))
        add(chips("Шрифт", "font", listOf("Обычный", "Serif", "Моно", "Рукопись", "Узкий"), 0))
        add(chips("Тип анимации", "ease", listOf("Пружина", "Плавно", "Отскок"), 0))
        add(swatches("Цвет текста и значков", "tc"))
        add(swatches("Акцентный цвет", "accent"))
        add(seek("Размер кнопок", "bs", 36, 64, 44, "dp"))
        add(seek("Отступ панелей", "gap", 0, 24, 10, "dp"))
        add(seek("Размер текста адреса", "ts", 12, 22, 15))
        add(seek("Длительность анимаций", "anim", 0, 1000, 350, "мс"))
        add(toggle("Прятать панели при прокрутке", "hide", true))
        add(toggle("Тёмные страницы сайтов", "dark", false))
        add(toggle("Версия для ПК", "desk", false))

        add(head("Фон"))
        add(btn("Выбрать фото / GIF / видео") { pickBg() }.also {
            it.setPadding(dp(12), dp(12), dp(12), dp(12))
        })
        add(btn("Убрать свой фон") {
            sp.edit().remove("bg_uri").apply()
            applyBgFile()
        }.also { it.setPadding(dp(12), dp(12), dp(12), dp(12)) })
        add(swatches("Градиент: цвет 1", "g1"))
        add(swatches("Градиент: цвет 2", "g2"))
        add(seek("Затемнение", "bg_dim", 0, 90, 25, "%"))
        add(seek("Размытие картинки (Android 12+)", "bg_blur", 0, 25, 0))

        add(head("Частицы"))
        add(chips("Эффект", "pmode", listOf("Нет", "Снег", "Дождь", "Сакура", "Пузыри", "Звёзды", "Искры"), 1))
        add(seek("Количество", "pcount", 0, 300, 70))
        add(seek("Скорость", "pspeed", 10, 300, 100, "%"))
        add(seek("Размер", "psize", 40, 300, 100, "%"))
        add(seek("Ветер", "pwind", -100, 100, 0))
        add(swatches("Цвет частиц", "pcolor"))
        add(toggle("Частицы поверх сайтов", "pover", false))

        add(head("Стартовая страница"))
        add(field("Фразы для печати (каждая с новой строки)", "h_phr", DEF_PHRASES, true))
        add(field("Ярлыки (Название|адрес, по строке)", "h_links", DEF_LINKS, true))
        add(seek("Скорость печати (меньше = быстрее)", "h_speed", 10, 200, 70, "мс"))
        add(seek("Размер текста", "h_size", 14, 40, 22))
        add(seek("Размер ярлыков", "h_tile", 44, 84, 60))
        add(toggle("Показывать часы", "h_clock", true))
        add(seek("Размер часов", "h_clocksize", 30, 120, 64))
        add(toggle("Мигающий курсор", "h_cursor", true))

        add(head("Поиск"))
        add(field("Поисковик (адрес с ?q=)", "search", "https://duckduckgo.com/?q=", false))
        add(field("Своя домашняя страница (пусто = стартовая)", "home", "", false))

        val reset = btn("Сбросить все настройки") {
            sp.edit().clear().apply()
            recreate()
        }
        add(reset)
        val ok = btn("Готово") { togglePanel() }
        add(ok)
        for (x in listOf(reset, ok)) {
            x.layoutParams = LinearLayout.LayoutParams(M, dp(44)).apply { topMargin = dp(14) }
        }

        panel = ScrollView(this)
        val bg = GradientDrawable()
        bg.cornerRadius = dp(28).toFloat()
        bg.setColor(Color.argb(228, 18, 18, 28))
        bg.setStroke(dp(1), 0x55FFFFFF)
        panel.background = bg
        panel.visibility = View.GONE
        panel.addView(col)
        root.addView(panel, FrameLayout.LayoutParams(M, dp(520), Gravity.BOTTOM))
    }

    // ================= жизненный цикл =================
    @Suppress("DEPRECATION")
    override fun onBackPressed() {
        when {
            custom != null -> hideCustom()
            panel.visibility == View.VISIBLE -> togglePanel()
            tabs[cur].canGoBack() -> tabs[cur].goBack()
            tabs.size > 1 -> closeTab()
            else -> super.onBackPressed()
        }
    }

    override fun onPause() {
        super.onPause()
        tabs.forEach { it.onPause() }
        if (videoView.visibility == View.VISIBLE) videoView.pause()
    }

    override fun onResume() {
        super.onResume()
        tabs.forEach { it.onResume() }
        if (videoView.visibility == View.VISIBLE) videoView.start()
    }

    override fun onDestroy() {
        tabs.forEach { it.destroy() }
        super.onDestroy()
    }
}
