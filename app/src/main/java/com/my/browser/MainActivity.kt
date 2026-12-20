package com.my.browser

import android.animation.Animator
import android.animation.AnimatorListenerAdapter
import android.animation.TimeInterpolator
import android.animation.ValueAnimator
import android.annotation.SuppressLint
import android.app.Activity
import android.app.AlertDialog
import android.app.DownloadManager
import android.content.Intent
import android.content.SharedPreferences
import android.content.res.ColorStateList
import android.graphics.Bitmap
import android.graphics.Color
import android.graphics.ImageDecoder
import android.graphics.Rect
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
import android.os.SystemClock
import android.text.Editable
import android.text.InputType
import android.text.TextUtils
import android.text.TextWatcher
import android.view.Gravity
import android.view.HapticFeedbackConstants
import android.view.View
import android.view.ViewGroup
import android.view.WindowManager
import android.view.animation.AccelerateInterpolator
import android.view.animation.BounceInterpolator
import android.view.animation.DecelerateInterpolator
import android.view.animation.OvershootInterpolator
import android.view.inputmethod.EditorInfo
import android.view.inputmethod.InputMethodManager
import android.webkit.CookieManager
import android.webkit.URLUtil
import android.webkit.ValueCallback
import android.webkit.WebChromeClient
import android.webkit.WebResourceRequest
import android.webkit.WebResourceResponse
import android.webkit.WebSettings
import android.webkit.WebStorage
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
import java.io.ByteArrayInputStream

private const val DESKTOP_UA = "Mozilla/5.0 (X11; Linux x86_64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/124.0.0.0 Safari/537.36"
private val ENG_NAME = arrayOf("Google", "DuckDuckGo", "Яндекс", "Bing", "Brave", "Свой")
private val ENG_URL = arrayOf(
    "https://www.google.com/search?q=", "https://duckduckgo.com/?q=", "https://yandex.ru/search/?text=",
    "https://www.bing.com/search?q=", "https://search.brave.com/search?q="
)
private val THEME_KEYS = listOf("tc", "accent", "g1", "g2", "pcolor", "h_pill", "h_pill_a", "h_cardc", "h_card_a")

private class Preset(val name: String, val sub: String, val v: Map<String, Int>)

private val PRESETS = listOf(
    Preset("Тёмная", "Как в Chrome — спокойная и плоская", emptyMap()),
    Preset(
        "Жидкое стекло", "Полупрозрачные панели на градиенте", mapOf(
            "g1" to 0x1B1035, "g2" to 0x0F3D5E, "accent" to 0x4FC3F7,
            "top.color" to 0xFFFFFF, "top.alpha" to 18, "top.stroke" to 60,
            "bottom.color" to 0xFFFFFF, "bottom.alpha" to 18, "bottom.stroke" to 60,
            "url.color" to 0xFFFFFF, "url.alpha" to 14, "url.stroke" to 40,
            "pn.color" to 0x121224, "pn.alpha" to 90,
            "h_pill" to 0xFFFFFF, "h_pill_a" to 16, "h_cardc" to 0xFFFFFF, "h_card_a" to 10
        )
    ),
    Preset(
        "AMOLED", "Чёрный фон, фиолетовый акцент", mapOf(
            "g1" to 0x000000, "g2" to 0x000000, "accent" to 0xBB86FC,
            "top.color" to 0x111111, "top.alpha" to 92, "top.stroke" to 20,
            "bottom.color" to 0x111111, "bottom.alpha" to 92, "bottom.stroke" to 20,
            "url.color" to 0x1E1E1E, "url.alpha" to 100,
            "pn.color" to 0x0A0A0A, "pn.alpha" to 98,
            "h_pill" to 0x1C1C1E, "h_pill_a" to 100, "h_cardc" to 0x101010, "h_card_a" to 100
        )
    ),
    Preset(
        "Светлая", "Белые панели, тёмный текст", mapOf(
            "g1" to 0xF4F6FB, "g2" to 0xE3E8F4, "tc" to 0x1F2430, "accent" to 0x1A73E8, "pcolor" to 0x7FA6E8,
            "top.color" to 0xFFFFFF, "top.alpha" to 90, "top.stroke" to 30,
            "bottom.color" to 0xFFFFFF, "bottom.alpha" to 90, "bottom.stroke" to 30,
            "url.color" to 0xE9EDF6, "url.alpha" to 100, "url.stroke" to 0,
            "pn.color" to 0xFFFFFF, "pn.alpha" to 97,
            "h_pill" to 0xFFFFFF, "h_pill_a" to 100, "h_cardc" to 0xFFFFFF, "h_card_a" to 80
        )
    ),
    Preset(
        "Неон", "Фиолетовая ночь и розовый акцент", mapOf(
            "g1" to 0x0A0014, "g2" to 0x1D0A3A, "tc" to 0xF5E9FF, "accent" to 0xFF2BD6, "pcolor" to 0xFF2BD6,
            "top.color" to 0x1A0A2E, "top.alpha" to 80, "top.stroke" to 80,
            "bottom.color" to 0x1A0A2E, "bottom.alpha" to 80, "bottom.stroke" to 80,
            "url.color" to 0x2A1450, "url.alpha" to 85,
            "pn.color" to 0x140826, "pn.alpha" to 96,
            "h_pill" to 0x2A1450, "h_pill_a" to 100, "h_cardc" to 0x180A30, "h_card_a" to 100
        )
    ),
    Preset(
        "Океан", "Глубокий синий и бирюзовый", mapOf(
            "g1" to 0x0B3954, "g2" to 0x06202E, "accent" to 0x7DF9FF,
            "top.color" to 0x0B2A3F, "top.alpha" to 75, "top.stroke" to 40,
            "bottom.color" to 0x0B2A3F, "bottom.alpha" to 75, "bottom.stroke" to 40,
            "url.color" to 0x134A66, "url.alpha" to 80,
            "pn.color" to 0x0A2233, "pn.alpha" to 95,
            "h_pill" to 0x134A66, "h_pill_a" to 90, "h_cardc" to 0x0B2A3F, "h_card_a" to 80
        )
    )
)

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
    private lateinit var urlBox: LinearLayout
    private lateinit var urlIcon: IconView
    private lateinit var clearBtn: IconView
    private lateinit var url: EditText
    private lateinit var reloadBtn: IconView
    private lateinit var tabBtn: IconView
    private val btns = mutableListOf<IconView>()
    private val tabs = mutableListOf<WebView>()
    private var cur = 0
    private var dirtyHome = false
    private var insT = 0
    private var insB = 0
    private var kbH = 0
    private var fTop = 0f
    private var fBot = 0f
    private var shown = false
    private var barAnim: ValueAnimator? = null
    private var lastToggle = 0L
    private var loading = false
    private var incognito = false
    private var fileCb: ValueCallback<Array<Uri>>? = null
    private var custom: View? = null
    private var customCb: WebChromeClient.CustomViewCallback? = null

    // окно (настройки / вкладки)
    private lateinit var sheet: LinearLayout
    private lateinit var sheetTitle: TextView
    private lateinit var sheetBack: IconView
    private lateinit var sheetClose: IconView
    private lateinit var sheetScroll: ScrollView
    private lateinit var sheetBody: LinearLayout
    private lateinit var grp: LinearLayout
    private var sheetMode = ""
    private var section: String? = null

    // ================= стиль =================
    private fun dp(x: Int) = (x * resources.displayMetrics.density).toInt()
    private fun ms() = sp.getInt("anim", 350).toLong()
    private fun accent() = sp.getInt("accent", DEF_ACCENT) or 0xFF000000.toInt()
    private fun accentA() = (accent() and 0xFFFFFF) or 0x33000000
    private fun tcol() = sp.getInt("tc", 0xFFFFFF) or 0xFF000000.toInt()

    private fun lum(c: Int) = (0.299 * Color.red(c) + 0.587 * Color.green(c) + 0.114 * Color.blue(c)) / 255.0
    private fun onAcc() = if (lum(accent()) > 0.6) 0xFF111111.toInt() else Color.WHITE
    /** цвет текста в окне — тёмный на светлой панели и светлый на тёмной */
    private fun pt() = if (lum(v("pn", "color")) > 0.62) 0xFF15171E.toInt() else Color.WHITE
    private fun ptA(a: Int): Int = (pt() and 0xFFFFFF) or ((a * 255 / 100) shl 24)

    private fun interp(): TimeInterpolator = when (sp.getInt("ease", 0)) {
        0 -> OvershootInterpolator(2.5f)
        1 -> DecelerateInterpolator(2f)
        else -> BounceInterpolator()
    }

    private fun tf(): Typeface = Typeface.create(FONT_FACES[sp.getInt("font", 0).coerceIn(0, 4)], Typeface.NORMAL)

    private fun defs(e: String, f: String): Int = when (f) {
        "color" -> when (e) {
            "pn" -> 0x161821
            "top", "bottom" -> 0x2A2E3F
            "url" -> 0x3A3F55
            else -> 0xFFFFFF
        }
        "alpha" -> when (e) {
            "pn" -> 96
            "top", "bottom" -> 80
            "url" -> 70
            else -> 0
        }
        "radius" -> if (e == "top" || e == "bottom" || e == "pn") 28 else 22
        else -> if (e == "pn") 25 else 30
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

    private fun rounded(color: Int, r: Int, stroke: Int = 0, sc: Int = 0): GradientDrawable {
        val g = GradientDrawable()
        g.cornerRadius = dp(r).toFloat()
        g.setColor(color)
        if (stroke > 0) g.setStroke(dp(stroke), sc)
        return g
    }

    private fun restyle() {
        val tc = tcol()
        val bs = dp(sp.getInt("bs", 44))
        val face = tf()
        val isz = sp.getInt("isz", 24)
        val icw = sp.getInt("icw", 20) / 10f
        top.background = glass("top")
        bottom.background = glass("bottom")
        urlBox.background = glass("url")
        url.setTextColor(tc)
        url.setHintTextColor((tc and 0xFFFFFF) or 0x88000000.toInt())
        url.typeface = face
        url.textSize = sp.getInt("ts", 15).toFloat()
        urlBox.layoutParams.height = bs
        for (x in listOf(urlIcon, clearBtn)) { x.color = tc; x.weight = icw; x.invalidate() }
        urlIcon.alpha = 0.7f
        for (b in btns) {
            b.background = glass("btn")
            b.color = tc
            b.weight = icw
            b.glyph = isz
            b.layoutParams?.height = bs
            b.invalidate()
        }
        reloadBtn.layoutParams.width = bs
        prog.setBackgroundColor(accent())
        styleSheet()
        layoutBars()
    }

    private fun layoutBars() {
        val g = dp(sp.getInt("gap", 10))
        (top.layoutParams as FrameLayout.LayoutParams).setMargins(g, g + insT, g, 0)
        (bottom.layoutParams as FrameLayout.LayoutParams).setMargins(g, 0, g, g + insB)
        val bh = if (bottom.height > 0) bottom.height else dp(sp.getInt("bs", 44) + 12)
        val sb = if (kbH > 0) kbH + dp(8) else g + bh + dp(10) + insB
        val h = if (root.height > 0) root.height else resources.displayMetrics.heightPixels
        val slp = sheet.layoutParams as FrameLayout.LayoutParams
        slp.height = minOf((h * 0.74f).toInt(), h - insT - dp(24) - sb)
        slp.setMargins(dp(10), 0, dp(10), sb)
        (prog.layoutParams as FrameLayout.LayoutParams).topMargin = insT
        top.requestLayout(); bottom.requestLayout(); sheet.requestLayout(); prog.requestLayout(); urlBox.requestLayout()
    }

    private fun pop(vw: View) {
        vw.animate().cancel()
        vw.scaleX = 0.8f
        vw.scaleY = 0.8f
        vw.animate().scaleX(1f).scaleY(1f).setDuration(ms()).setInterpolator(interp()).start()
    }

    private fun hap(vw: View) {
        if (sp.getBoolean("haptic", true)) vw.performHapticFeedback(HapticFeedbackConstants.KEYBOARD_TAP)
    }

    private fun ibtn(type: Int, f: () -> Unit): IconView {
        val x = IconView(this, type)
        x.setOnClickListener { pop(x); hap(x); f() }
        btns.add(x)
        return x
    }

    // ================= панели: появление, место под страницу =================
    private fun applyFracs() {
        val g = dp(sp.getInt("gap", 10))
        val tf0 = fTop.coerceIn(0f, 1f)
        val bf = fBot.coerceIn(0f, 1f)
        top.alpha = tf0
        bottom.alpha = bf
        top.translationY = -(1f - fTop) * (top.height + g + insT + dp(8))
        bottom.translationY = (1f - fBot) * (bottom.height + g + insB + dp(8))
        val reserve = sp.getBoolean("reserve", true)
        val tm = if (reserve) (tf0 * (insT + g + top.height + dp(4))).toInt() else 0
        val bm = if (kbH > 0) kbH else if (reserve) (bf * (insB + g + bottom.height + dp(4))).toInt() else 0
        val lp = holder.layoutParams as FrameLayout.LayoutParams
        if (lp.topMargin != tm || lp.bottomMargin != bm) {
            lp.topMargin = tm
            lp.bottomMargin = bm
            holder.layoutParams = lp
        }
    }

    private fun updateBars(animate: Boolean = true) {
        val tt = if (shown) 1f else 0f
        val bt = if (shown && kbH == 0) 1f else 0f
        barAnim?.cancel()
        lastToggle = SystemClock.uptimeMillis()
        if (!animate || ms() == 0L) {
            fTop = tt; fBot = bt
            applyFracs()
            return
        }
        val t0 = fTop
        val b0 = fBot
        val a = ValueAnimator.ofFloat(0f, 1f)
        a.duration = ms()
        a.interpolator = interp()
        a.addUpdateListener {
            val x = it.animatedValue as Float
            fTop = t0 + (tt - t0) * x
            fBot = b0 + (bt - b0) * x
            applyFracs()
        }
        a.addListener(object : AnimatorListenerAdapter() {
            private var cancelled = false
            override fun onAnimationCancel(an: Animator) { cancelled = true }
            override fun onAnimationEnd(an: Animator) {
                if (!cancelled) { fTop = tt; fBot = bt; applyFracs() }
            }
        })
        barAnim = a
        a.start()
    }

    private fun bars(show: Boolean) {
        if (!show && !sp.getBoolean("hide", true)) return
        if (show == shown) return
        shown = show
        updateBars()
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
        applyFracs()
        if (k == "keepOn") {
            if (sp.getBoolean("keepOn", false)) window.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
            else window.clearFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
        }
        if (k == "dark" || k == "desk" || k == "zoom" || k == "tpc") {
            tabs.forEach { applyWebSettings(it) }
            if ((k == "dark" || k == "desk") && tabs.isNotEmpty() && tabs[cur].url != HOME) tabs[cur].reload()
        }
    }

    // ================= создание =================
    @Suppress("DEPRECATION")
    override fun onCreate(b: Bundle?) {
        super.onCreate(b)
        sp = getSharedPreferences("style", MODE_PRIVATE)
        window.statusBarColor = Color.TRANSPARENT
        window.navigationBarColor = Color.TRANSPARENT
        if (sp.getBoolean("keepOn", false)) window.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)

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

        // --- верхняя панель: [ значок | адрес | × ] [ обновить ]
        url = EditText(this)
        url.setSingleLine()
        url.hint = "Поиск или адрес"
        url.background = null
        url.setPadding(dp(10), 0, dp(4), 0)
        url.inputType = InputType.TYPE_TEXT_VARIATION_URI
        url.imeOptions = EditorInfo.IME_ACTION_GO
        url.setOnEditorActionListener { _, _, _ -> go(url.text.toString()); true }
        url.setOnFocusChangeListener { _, f ->
            if (f) url.post { url.selectAll() }
            clearBtn.visibility = if (f && url.text.isNotEmpty()) View.VISIBLE else View.GONE
        }
        url.addTextChangedListener(object : TextWatcher {
            override fun afterTextChanged(s: Editable?) {
                clearBtn.visibility = if (url.hasFocus() && !s.isNullOrEmpty()) View.VISIBLE else View.GONE
            }
            override fun beforeTextChanged(s: CharSequence?, a: Int, b2: Int, c: Int) {}
            override fun onTextChanged(s: CharSequence?, a: Int, b2: Int, c: Int) {}
        })
        urlIcon = IconView(this, Ic.SEARCH).also { it.glyph = 18 }
        clearBtn = IconView(this, Ic.CLOSE).also { it.glyph = 18; it.visibility = View.GONE }
        clearBtn.setOnClickListener { url.setText("") }
        urlBox = LinearLayout(this)
        urlBox.gravity = Gravity.CENTER_VERTICAL
        urlBox.setPadding(dp(8), 0, dp(2), 0)
        urlBox.addView(urlIcon, LinearLayout.LayoutParams(dp(28), M))
        urlBox.addView(url, LinearLayout.LayoutParams(0, M, 1f))
        urlBox.addView(clearBtn, LinearLayout.LayoutParams(dp(34), M))

        top = LinearLayout(this)
        top.gravity = Gravity.CENTER_VERTICAL
        top.setPadding(dp(6), dp(6), dp(6), dp(6))
        top.addView(urlBox, LinearLayout.LayoutParams(0, dp(44), 1f))
        reloadBtn = ibtn(Ic.RELOAD) {
            if (loading) { tabs[cur].stopLoading(); showProgress(100) } else tabs[cur].reload()
        }
        top.addView(reloadBtn, LinearLayout.LayoutParams(dp(44), dp(44)).apply { leftMargin = dp(4) })
        root.addView(top, FrameLayout.LayoutParams(M, W, Gravity.TOP))

        // --- нижняя панель
        bottom = LinearLayout(this)
        bottom.gravity = Gravity.CENTER
        bottom.setPadding(dp(6), dp(6), dp(6), dp(6))
        tabBtn = ibtn(Ic.TABS) { openSheet("tabs") }
        val items = listOf(
            ibtn(Ic.BACK) { if (tabs[cur].canGoBack()) tabs[cur].goBack() },
            ibtn(Ic.FWD) { if (tabs[cur].canGoForward()) tabs[cur].goForward() },
            ibtn(Ic.HOME) { goHome(tabs[cur]) },
            ibtn(Ic.PLUS) { newTab(null) },
            tabBtn,
            ibtn(Ic.SLIDERS) { openSheet("settings") }
        )
        for (x in items) {
            bottom.addView(x, LinearLayout.LayoutParams(0, dp(44), 1f).apply { setMargins(dp(2), 0, dp(2), 0) })
        }
        root.addView(bottom, FrameLayout.LayoutParams(M, W, Gravity.BOTTOM))

        buildSheet()
        setContentView(root)

        root.setOnApplyWindowInsetsListener { _, ins ->
            insT = ins.stableInsetTop
            insB = ins.stableInsetBottom
            layoutBars()
            applyFracs()
            ins
        }
        // клавиатура: прячем нижнюю панель и поднимаем страницу, чтобы ничего не накладывалось
        root.viewTreeObserver.addOnGlobalLayoutListener {
            val r = Rect()
            root.getWindowVisibleDisplayFrame(r)
            val kb = root.rootView.height - r.bottom
            val nk = if (kb > dp(120)) kb else 0
            if (nk != kbH) {
                kbH = nk
                layoutBars()
                updateBars()
            }
        }
        val ll = View.OnLayoutChangeListener { _, _, t, _, bt, _, ot, _, ob ->
            if (bt - t != ob - ot) root.post { applyFracs(); layoutBars() }
        }
        top.addOnLayoutChangeListener(ll)
        bottom.addOnLayoutChangeListener(ll)

        restyle()
        applyBgFx()
        applyBgFile()
        applyParticles()
        applyFracs()
        newTab(intent?.data?.toString())

        // эффектное появление панелей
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
        val ori = when (sp.getInt("gdir", 0)) {
            0 -> GradientDrawable.Orientation.TL_BR
            1 -> GradientDrawable.Orientation.TOP_BOTTOM
            2 -> GradientDrawable.Orientation.LEFT_RIGHT
            else -> GradientDrawable.Orientation.TR_BL
        }
        bgLayer.background = GradientDrawable(ori, intArrayOf(sp.getInt("g1", 0x13151B) or a, sp.getInt("g2", 0x0E0F13) or a))
        bgImage.scaleType = if (sp.getInt("bgfit", 0) == 1) ImageView.ScaleType.FIT_CENTER else ImageView.ScaleType.CENTER_CROP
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

    // ================= поиск, ярлыки, инкогнито =================
    private fun engIdx() = sp.getInt("eng", 0).coerceIn(0, 5)

    private fun engineUrl(): String =
        if (engIdx() == 5) (sp.getString("search", ENG_URL[0]) ?: ENG_URL[0]) else ENG_URL[engIdx()]

    private fun validLinks(): List<String> =
        (sp.getString("h_links", DEF_LINKS) ?: "").split("\n").filter {
            val p = it.split("|")
            p.size >= 2 && p[1].isNotBlank()
        }

    private fun homeHtml(): String {
        val place = if (engIdx() == 5) "Поиск или адрес" else "Запрос в ${ENG_NAME[engIdx()]} или URL"
        return buildHome(sp, incognito, place, engIdx() == 0, validLinks())
    }

    private fun reloadHomes() { tabs.forEach { if (it.url == HOME) it.reload() } }

    private fun fix(t0: String): String {
        val t = t0.trim()
        return when {
            t.contains("://") -> t
            t.contains(".") && !t.contains(" ") -> "https://$t"
            else -> engineUrl() + Uri.encode(t)
        }
    }

    private fun openAi(q: String) {
        tabs[cur].loadUrl("https://www.google.com/search?udm=50" + if (q.isNotBlank()) "&q=" + Uri.encode(q) else "")
    }

    private fun wipeData() {
        CookieManager.getInstance().removeAllCookies(null)
        CookieManager.getInstance().flush()
        WebStorage.getInstance().deleteAllData()
        tabs.forEach { it.clearCache(true); it.clearHistory(); it.clearFormData() }
    }

    private fun toggleIncognito() {
        if (!incognito) {
            incognito = true
            url.hint = "Инкогнито · поиск или адрес"
            tabs.forEach { applyWebSettings(it) }
            Toast.makeText(this, "Инкогнито включён", Toast.LENGTH_SHORT).show()
            reloadHomes()
        } else {
            AlertDialog.Builder(this, android.R.style.Theme_DeviceDefault_Dialog_Alert)
                .setTitle("Выйти из инкогнито?")
                .setMessage("Cookie, кэш и данные сайтов будут удалены.")
                .setPositiveButton("Выйти") { _, _ ->
                    incognito = false
                    wipeData()
                    url.hint = "Поиск или адрес"
                    tabs.forEach { applyWebSettings(it) }
                    reloadHomes()
                }
                .setNegativeButton("Остаться", null)
                .show()
        }
    }

    private fun addLinkDialog() {
        val l = LinearLayout(this)
        l.orientation = LinearLayout.VERTICAL
        l.setPadding(dp(20), dp(8), dp(20), 0)
        val n = EditText(this)
        n.hint = "Название"
        n.setSingleLine()
        val u = EditText(this)
        u.hint = "Адрес, например example.com"
        u.setSingleLine()
        u.inputType = InputType.TYPE_TEXT_VARIATION_URI
        l.addView(n)
        l.addView(u)
        AlertDialog.Builder(this, android.R.style.Theme_DeviceDefault_Dialog_Alert)
            .setTitle("Новый ярлык")
            .setView(l)
            .setPositiveButton("Добавить") { _, _ ->
                val nn = n.text.toString().trim().replace("|", " ")
                val uu = u.text.toString().trim().replace("\n", "")
                if (uu.isNotEmpty()) {
                    val name = if (nn.isEmpty()) uu.removePrefix("https://").removePrefix("http://").removePrefix("www.").substringBefore("/") else nn
                    val all = validLinks() + "$name|$uu"
                    sp.edit().putString("h_links", all.joinToString("\n")).apply()
                    reloadHomes()
                }
            }
            .setNegativeButton("Отмена", null)
            .show()
    }

    private fun delLinkDialog(i: Int) {
        val all = validLinks()
        if (i !in all.indices) return
        val name = all[i].split("|")[0]
        AlertDialog.Builder(this, android.R.style.Theme_DeviceDefault_Dialog_Alert)
            .setTitle("Удалить ярлык «$name»?")
            .setPositiveButton("Удалить") { _, _ ->
                sp.edit().putString("h_links", all.filterIndexed { k, _ -> k != i }.joinToString("\n")).apply()
                reloadHomes()
            }
            .setNegativeButton("Отмена", null)
            .show()
    }

    // ================= вкладки =================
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
        w.settings.textZoom = sp.getInt("zoom", 100)
        w.settings.cacheMode = if (incognito) WebSettings.LOAD_NO_CACHE else WebSettings.LOAD_DEFAULT
        w.settings.saveFormData = !incognito
        CookieManager.getInstance().setAcceptThirdPartyCookies(w, sp.getBoolean("tpc", true))
    }

    private fun showProgress(p: Int) {
        loading = p < 100
        reloadBtn.type = if (loading) Ic.CLOSE else Ic.RELOAD
        reloadBtn.invalidate()
        if (p >= 100) {
            prog.animate().alpha(0f).setDuration(300).withEndAction { prog.visibility = View.GONE }.start()
        } else {
            prog.animate().cancel()
            prog.alpha = 1f
            prog.visibility = View.VISIBLE
            prog.animate().scaleX(p / 100f).setDuration(150).start()
        }
    }

    private fun updateUrlIcon(u: String?) {
        urlIcon.type = if (u != null && u.startsWith("https://") && u != HOME) Ic.LOCK else Ic.SEARCH
        urlIcon.invalidate()
    }

    private fun updateTabCount() {
        tabBtn.label = tabs.size.toString()
        tabBtn.invalidate()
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
                    updateUrlIcon(u2)
                    if (!url.hasFocus()) url.setText(if (isHome) "" else (u2 ?: ""))
                }
            }

            override fun shouldOverrideUrlLoading(view: WebView?, r: WebResourceRequest?): Boolean {
                val uri = r?.url ?: return false
                return when (uri.scheme) {
                    "http", "https", "about", "data", "javascript", "blob", "file" -> false
                    "mybrowser" -> {
                        when (uri.host) {
                            "search" -> go(uri.getQueryParameter("q") ?: "")
                            "ai" -> openAi(uri.getQueryParameter("q") ?: "")
                            "incognito" -> toggleIncognito()
                            "add" -> addLinkDialog()
                            "del" -> delLinkDialog(uri.getQueryParameter("i")?.toIntOrNull() ?: -1)
                        }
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
                if (!gesture && sp.getBoolean("nopop", true)) return false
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
            // во время анимации панелей окно страницы меняет размер — такие «прокрутки» игнорируем
            if (SystemClock.uptimeMillis() - lastToggle < ms() + 250) return@setOnScrollChangeListener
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

    @Suppress("DEPRECATION")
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
        (w.parent as? ViewGroup)?.removeView(w)
        holder.addView(w, FrameLayout.LayoutParams(M, M))
        w.alpha = 0f
        w.animate().alpha(1f).setDuration(ms()).start()
        val cu = w.url
        url.setText(if (cu == null || cu == HOME) "" else cu)
        updateUrlIcon(cu)
        updateTabCount()
        showProgress(100)
    }

    private fun closeTabAt(i: Int) {
        val w = tabs.removeAt(i)
        val wasCur = i == cur
        if (wasCur) holder.removeAllViews() else if (i < cur) cur--
        w.destroy()
        if (tabs.isEmpty()) { newTab(null); return }
        if (wasCur) select(minOf(i, tabs.size - 1)) else updateTabCount()
    }

    private fun go(s: String) {
        if (s.isBlank()) return
        tabs[cur].loadUrl(fix(s))
        url.clearFocus()
        hideKeyboard()
    }

    private fun hideKeyboard() {
        val v0 = currentFocus ?: url
        (getSystemService(INPUT_METHOD_SERVICE) as InputMethodManager).hideSoftInputFromWindow(v0.windowToken, 0)
    }

    // ================= окно: настройки и вкладки =================
    private fun buildSheet() {
        sheet = LinearLayout(this)
        sheet.orientation = LinearLayout.VERTICAL
        sheet.visibility = View.GONE
        val head = LinearLayout(this)
        head.gravity = Gravity.CENTER_VERTICAL
        head.setPadding(dp(8), dp(8), dp(8), dp(4))
        sheetBack = IconView(this, Ic.BACK)
        sheetBack.setOnClickListener { section = null; buildSettings() }
        sheetTitle = TextView(this)
        sheetTitle.textSize = 19f
        sheetTitle.setPadding(dp(6), 0, 0, 0)
        sheetClose = IconView(this, Ic.CLOSE)
        sheetClose.setOnClickListener { closeSheet() }
        head.addView(sheetBack, LinearLayout.LayoutParams(dp(44), dp(44)))
        head.addView(sheetTitle, LinearLayout.LayoutParams(0, W, 1f))
        head.addView(sheetClose, LinearLayout.LayoutParams(dp(44), dp(44)))
        sheetScroll = ScrollView(this)
        sheetScroll.isVerticalScrollBarEnabled = false
        sheetBody = LinearLayout(this)
        sheetBody.orientation = LinearLayout.VERTICAL
        sheetBody.setPadding(dp(14), dp(4), dp(14), dp(18))
        sheetScroll.addView(sheetBody)
        sheet.addView(head, LinearLayout.LayoutParams(M, W))
        sheet.addView(sheetScroll, LinearLayout.LayoutParams(M, 0, 1f))
        grp = sheetBody
        root.addView(sheet, FrameLayout.LayoutParams(M, dp(480), Gravity.BOTTOM))
    }

    private fun styleSheet() {
        if (!::sheet.isInitialized) return
        sheet.background = glass("pn")
        sheetTitle.setTextColor(pt())
        sheetTitle.typeface = Typeface.create(tf(), Typeface.BOLD)
        for (x in listOf(sheetBack, sheetClose)) { x.color = pt(); x.weight = 2f; x.invalidate() }
    }

    private fun openSheet(mode: String) {
        if (sheet.visibility == View.VISIBLE && sheetMode == mode) { closeSheet(); return }
        sheetMode = mode
        if (mode == "tabs") buildTabs() else { section = null; buildSettings() }
        if (sheet.visibility != View.VISIBLE) {
            shown = true
            updateBars()
            layoutBars()
            sheet.animate().cancel()
            sheet.visibility = View.VISIBLE
            sheet.translationY = dp(600).toFloat()
            sheet.alpha = 0f
            sheet.animate().translationY(0f).alpha(1f).setDuration(ms()).setInterpolator(interp()).start()
        }
    }

    private fun closeSheet() {
        if (sheet.visibility != View.VISIBLE) return
        sheetMode = ""
        hideKeyboard()
        sheet.animate().cancel()
        sheet.animate().translationY(dp(600).toFloat()).alpha(0f).setDuration(ms())
            .setInterpolator(AccelerateInterpolator())
            .withEndAction { if (sheetMode == "") sheet.visibility = View.GONE }.start()
        if (dirtyHome) {
            dirtyHome = false
            reloadHomes()
        }
    }

    // ---- элементы окна ----
    private fun lp(w: Int, h: Int) = LinearLayout.LayoutParams(w, h)

    private fun text(t: String, size: Float, color: Int): TextView {
        val x = TextView(this)
        x.text = t
        x.textSize = size
        x.setTextColor(color)
        return x
    }

    private fun lbl(t: String): TextView = text(t, 14f, pt()).also { it.setPadding(0, dp(12), 0, dp(4)) }

    private fun group(title: String? = null) {
        if (title != null) {
            val t = text(title.uppercase(), 12f, ptA(55))
            t.letterSpacing = 0.08f
            t.setPadding(dp(6), dp(18), 0, dp(6))
            sheetBody.addView(t)
        }
        val c = LinearLayout(this)
        c.orientation = LinearLayout.VERTICAL
        c.setPadding(dp(14), dp(4), dp(14), dp(12))
        c.background = rounded(ptA(8), 18)
        sheetBody.addView(c, lp(M, W).apply { if (title == null) topMargin = dp(8) })
        grp = c
    }

    private fun add(x: View) = grp.addView(x)

    private fun seek(title: String, key: String, mn: Int, mx: Int, def: Int, unit: String = ""): View {
        val l = LinearLayout(this)
        l.orientation = LinearLayout.VERTICAL
        l.setPadding(0, dp(10), 0, 0)
        val head = LinearLayout(this)
        val t = text(title, 14f, pt())
        val vt = text("${sp.getInt(key, def)}$unit", 14f, accent())
        head.addView(t, lp(0, W, 1f))
        head.addView(vt)
        val s = SeekBar(this)
        s.max = mx - mn
        s.progress = sp.getInt(key, def) - mn
        s.progressTintList = ColorStateList.valueOf(accent())
        s.thumbTintList = ColorStateList.valueOf(accent())
        s.progressBackgroundTintList = ColorStateList.valueOf(ptA(25))
        s.setOnSeekBarChangeListener(object : SeekBar.OnSeekBarChangeListener {
            override fun onProgressChanged(sb: SeekBar?, p: Int, fromUser: Boolean) {
                if (!fromUser) return
                vt.text = "${p + mn}$unit"
                sav(key, p + mn)
            }
            override fun onStartTrackingTouch(sb: SeekBar?) {}
            override fun onStopTrackingTouch(sb: SeekBar?) {}
        })
        l.addView(head)
        l.addView(s)
        return l
    }

    /** Цвет: кружок-превью, по нажатию раскрывается цветовой круг + яркость + HEX */
    private fun colorRow(title: String, key: String, def: Int): View {
        val box = LinearLayout(this)
        box.orientation = LinearLayout.VERTICAL
        val head = LinearLayout(this)
        head.gravity = Gravity.CENTER_VERTICAL
        head.setPadding(0, dp(10), 0, dp(10))
        val dot = View(this)
        fun paintDot(c: Int) {
            val g = GradientDrawable()
            g.shape = GradientDrawable.OVAL
            g.setColor(c or 0xFF000000.toInt())
            g.setStroke(dp(2), ptA(45))
            dot.background = g
        }
        paintDot(sp.getInt(key, def))
        head.addView(text(title, 14f, pt()), lp(0, W, 1f))
        head.addView(dot, lp(dp(32), dp(32)))
        val pick = LinearLayout(this)
        pick.orientation = LinearLayout.VERTICAL
        pick.gravity = Gravity.CENTER_HORIZONTAL
        pick.visibility = View.GONE
        var busy = false
        lateinit var hex: EditText
        lateinit var bright: SeekBar
        val wheel = ColorWheelView(this, sp.getInt(key, def)) { c ->
            if (!busy) {
                busy = true
                sav(key, c)
                paintDot(c)
                hex.setText(String.format("%06X", c))
                busy = false
            }
        }
        bright = SeekBar(this)
        bright.max = 100
        bright.progress = (wheel.value * 100).toInt()
        bright.progressTintList = ColorStateList.valueOf(accent())
        bright.thumbTintList = ColorStateList.valueOf(accent())
        bright.setOnSeekBarChangeListener(object : SeekBar.OnSeekBarChangeListener {
            override fun onProgressChanged(sb: SeekBar?, p: Int, fromUser: Boolean) { if (fromUser) wheel.setValue(p / 100f) }
            override fun onStartTrackingTouch(sb: SeekBar?) {}
            override fun onStopTrackingTouch(sb: SeekBar?) {}
        })
        hex = EditText(this)
        hex.setText(String.format("%06X", sp.getInt(key, def) and 0xFFFFFF))
        hex.setTextColor(pt())
        hex.setSingleLine()
        hex.textSize = 14f
        hex.gravity = Gravity.CENTER
        hex.background = rounded(ptA(10), 12)
        hex.setPadding(dp(10), dp(8), dp(10), dp(8))
        hex.addTextChangedListener(object : TextWatcher {
            override fun afterTextChanged(s: Editable?) {
                if (busy) return
                val t = s.toString().trim().removePrefix("#")
                if (t.length == 6) t.toIntOrNull(16)?.let {
                    busy = true
                    sav(key, it)
                    paintDot(it)
                    wheel.setColor(it)
                    bright.progress = (wheel.value * 100).toInt()
                    busy = false
                }
            }
            override fun beforeTextChanged(s: CharSequence?, a: Int, b: Int, c: Int) {}
            override fun onTextChanged(s: CharSequence?, a: Int, b: Int, c: Int) {}
        })
        pick.addView(wheel, lp(dp(240), dp(240)))
        pick.addView(text("Яркость", 12f, ptA(60)))
        pick.addView(bright, lp(M, W))
        pick.addView(hex, lp(dp(120), W).apply { topMargin = dp(6); bottomMargin = dp(6) })
        head.setOnClickListener { pick.visibility = if (pick.visibility == View.GONE) View.VISIBLE else View.GONE }
        box.addView(head)
        box.addView(pick)
        return box
    }

    private fun chips(title: String, key: String, opts: List<String>, def: Int): View {
        val l = LinearLayout(this)
        l.orientation = LinearLayout.VERTICAL
        l.addView(lbl(title))
        val sv = HorizontalScrollView(this)
        sv.isHorizontalScrollBarEnabled = false
        val row = LinearLayout(this)
        sv.addView(row)
        val cs = mutableListOf<TextView>()
        fun paint() {
            val sel = sp.getInt(key, def)
            cs.forEachIndexed { i, c ->
                c.background = rounded(if (i == sel) accent() else ptA(12), 16)
                c.setTextColor(if (i == sel) onAcc() else pt())
            }
        }
        opts.forEachIndexed { i, o ->
            val c = TextView(this)
            c.text = o
            c.setPadding(dp(14), dp(7), dp(14), dp(7))
            c.setOnClickListener { pop(c); hap(c); sav(key, i); paint() }
            cs.add(c)
            row.addView(c, lp(W, W).apply { rightMargin = dp(8); topMargin = dp(2); bottomMargin = dp(4) })
        }
        paint()
        l.addView(sv)
        return l
    }

    private fun toggle(title: String, key: String, def: Boolean): View {
        val s = Switch(this)
        s.text = title
        s.setTextColor(pt())
        s.setPadding(0, dp(10), 0, dp(10))
        s.isChecked = sp.getBoolean(key, def)
        val st = arrayOf(intArrayOf(android.R.attr.state_checked), intArrayOf())
        s.thumbTintList = ColorStateList(st, intArrayOf(accent(), 0xFFB0B4BE.toInt()))
        s.trackTintList = ColorStateList(st, intArrayOf(accentA(), ptA(20)))
        s.setOnCheckedChangeListener { _, c -> savB(key, c) }
        return s
    }

    private fun field(title: String, key: String, def: String, multi: Boolean): View {
        val l = LinearLayout(this)
        l.orientation = LinearLayout.VERTICAL
        l.addView(lbl(title))
        val e = EditText(this)
        e.setText(sp.getString(key, def))
        e.setTextColor(pt())
        e.background = rounded(ptA(10), 12)
        e.setPadding(dp(12), dp(10), dp(12), dp(10))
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

    private fun action(t: String, danger: Boolean = false, f: () -> Unit): View {
        val tv = text(t, 15f, if (danger) 0xFFFF6B6B.toInt() else accent())
        tv.gravity = Gravity.CENTER
        tv.background = rounded(if (danger) 0x22FF6B6B else accentA(), 16)
        tv.setPadding(dp(12), dp(13), dp(12), dp(13))
        tv.layoutParams = lp(M, W).apply { topMargin = dp(10) }
        tv.setOnClickListener { pop(tv); hap(tv); f() }
        return tv
    }

    private fun menuRow(ic: Int, title: String, sub: String, f: () -> Unit) {
        val r = LinearLayout(this)
        r.gravity = Gravity.CENTER_VERTICAL
        r.setPadding(dp(12), dp(12), dp(10), dp(12))
        r.background = rounded(ptA(8), 18)
        val icon = IconView(this, ic)
        icon.color = accent()
        icon.glyph = 22
        icon.background = rounded(accentA(), 14)
        val col = LinearLayout(this)
        col.orientation = LinearLayout.VERTICAL
        col.addView(text(title, 16f, pt()))
        col.addView(text(sub, 12f, ptA(60)))
        val chev = IconView(this, Ic.FWD)
        chev.color = ptA(50)
        chev.glyph = 18
        r.addView(icon, lp(dp(44), dp(44)))
        r.addView(col, lp(0, W, 1f).apply { leftMargin = dp(14) })
        r.addView(chev, lp(dp(28), dp(28)))
        r.setOnClickListener { pop(r); hap(r); f() }
        sheetBody.addView(r, lp(M, W).apply { bottomMargin = dp(8) })
    }

    // ---- настройки ----
    private fun openSection(s: String) { section = s; buildSettings() }

    private fun buildSettings() {
        sheetBody.removeAllViews()
        grp = sheetBody
        styleSheet()
        sheetBack.visibility = if (section == null) View.GONE else View.VISIBLE
        sheetTitle.text = when (section) {
            "themes" -> "Темы"
            "bars" -> "Панели"
            "ui" -> "Интерфейс"
            "bg" -> "Фон"
            "fx" -> "Частицы"
            "home" -> "Стартовая страница"
            "web" -> "Поиск и сайты"
            else -> "Настройки"
        }
        when (section) {
            "themes" -> secThemes()
            "bars" -> secBars()
            "ui" -> secUi()
            "bg" -> secBg()
            "fx" -> secFx()
            "home" -> secHome()
            "web" -> secWeb()
            else -> secMenu()
        }
        sheetScroll.scrollTo(0, 0)
    }

    private fun secMenu() {
        menuRow(Ic.DROP, "Темы", "Готовые стили в одно касание") { openSection("themes") }
        menuRow(Ic.PANEL, "Панели", "Цвет, прозрачность, скругление, блик") { openSection("bars") }
        menuRow(Ic.SLIDERS, "Интерфейс", "Шрифт, размеры, анимации, поведение") { openSection("ui") }
        menuRow(Ic.IMAGE, "Фон", "Фото, GIF, видео, градиент") { openSection("bg") }
        menuRow(Ic.SPARK, "Частицы", "Снег, дождь, звёзды и другое") { openSection("fx") }
        menuRow(Ic.HOME, "Стартовая страница", "Логотип, поиск, ярлыки, часы") { openSection("home") }
        menuRow(Ic.GLOBE, "Поиск и сайты", "Поисковик, режимы страниц, данные") { openSection("web") }
        group()
        add(action("Сбросить все настройки", true) {
            sp.edit().clear().apply()
            recreate()
        })
    }

    private fun applyPreset(p: Preset) {
        val e = sp.edit()
        for (k in sp.all.keys) {
            if (k.startsWith("top.") || k.startsWith("bottom.") || k.startsWith("url.") ||
                k.startsWith("btn.") || k.startsWith("pn.") || k in THEME_KEYS
            ) e.remove(k)
        }
        for ((k, x) in p.v) e.putInt(k, x)
        e.apply()
        dirtyHome = true
        restyle()
        applyBgFx()
        applyParticles()
        buildSettings()
        Toast.makeText(this, "Тема «${p.name}» применена", Toast.LENGTH_SHORT).show()
    }

    private fun secThemes() {
        for (p in PRESETS) menuRow(Ic.DROP, p.name, p.sub) { applyPreset(p) }
    }

    private fun secBars() {
        val els = listOf("top" to "Верхняя панель", "bottom" to "Нижняя панель", "url" to "Поле адреса", "btn" to "Подложка кнопок", "pn" to "Окно настроек")
        for ((e, n) in els) {
            group(n)
            add(colorRow("Цвет", "$e.color", defs(e, "color")))
            add(seek("Непрозрачность", "$e.alpha", 0, 100, defs(e, "alpha"), "%"))
            add(seek("Скругление", "$e.radius", 0, 40, defs(e, "radius"), "dp"))
            add(seek("Блик и обводка", "$e.stroke", 0, 100, defs(e, "stroke"), "%"))
        }
    }

    private fun secUi() {
        group("Внешний вид")
        add(chips("Шрифт", "font", listOf("Обычный", "Serif", "Моно", "Рукопись", "Узкий"), 0))
        add(colorRow("Цвет текста и значков", "tc", 0xFFFFFF))
        add(colorRow("Акцентный цвет", "accent", DEF_ACCENT))
        group("Размеры")
        add(seek("Высота панелей и кнопок", "bs", 36, 64, 44, "dp"))
        add(seek("Размер значков", "isz", 18, 32, 24, "dp"))
        add(seek("Толщина линий значков", "icw", 10, 40, 20))
        add(seek("Отступ панелей от краёв", "gap", 0, 24, 10, "dp"))
        add(seek("Размер текста адреса", "ts", 12, 22, 15))
        group("Анимации")
        add(chips("Тип анимации", "ease", listOf("Пружина", "Плавно", "Отскок"), 0))
        add(seek("Длительность", "anim", 0, 1000, 350, "мс"))
        group("Поведение")
        add(toggle("Прятать панели при прокрутке", "hide", true))
        add(toggle("Не накладывать панели на страницу", "reserve", true))
        add(toggle("Вибрация при нажатии", "haptic", true))
        add(toggle("Не выключать экран", "keepOn", false))
    }

    private fun secBg() {
        group("Изображение")
        add(action("Выбрать фото / GIF / видео") { pickBg() })
        add(action("Убрать свой фон") {
            sp.edit().remove("bg_uri").apply()
            applyBgFile()
        })
        add(chips("Масштаб картинки", "bgfit", listOf("Заполнить", "Вписать"), 0))
        add(seek("Затемнение", "bg_dim", 0, 90, 25, "%"))
        add(seek("Размытие картинки (Android 12+)", "bg_blur", 0, 25, 0))
        group("Градиент")
        add(colorRow("Цвет 1", "g1", 0x13151B))
        add(colorRow("Цвет 2", "g2", 0x0E0F13))
        add(chips("Направление", "gdir", listOf("По диагонали", "Вниз", "Вправо", "Обратная диагональ"), 0))
    }

    private fun secFx() {
        group("Эффект")
        add(chips("Тип", "pmode", listOf("Нет", "Снег", "Дождь", "Сакура", "Пузыри", "Звёзды", "Искры"), 1))
        add(colorRow("Цвет частиц", "pcolor", 0xFFFFFF))
        add(toggle("Частицы поверх сайтов", "pover", false))
        group("Параметры")
        add(seek("Количество", "pcount", 0, 300, 70))
        add(seek("Скорость", "pspeed", 10, 300, 100, "%"))
        add(seek("Размер", "psize", 40, 300, 100, "%"))
        add(seek("Ветер", "pwind", -100, 100, 0))
    }

    private fun secHome() {
        group("Логотип")
        add(chips("Что показывать", "h_logo", listOf("Google", "Свой текст", "Ничего"), 0))
        add(toggle("Цветной логотип Google", "h_lcol", false))
        add(field("Свой текст логотипа", "h_logotext", "Мой браузер", false))
        add(seek("Размер логотипа", "h_ls", 28, 110, 64))
        add(seek("Отступ сверху", "h_top", 0, 200, 36, "px"))
        group("Строка поиска")
        add(colorRow("Цвет", "h_pill", 0x2E3447))
        add(seek("Непрозрачность", "h_pill_a", 0, 100, 100, "%"))
        add(seek("Высота", "h_ph", 40, 80, 56, "px"))
        add(seek("Скругление", "h_pr", 0, 40, 28, "px"))
        add(toggle("Кнопки «Режим ИИ» и «Инкогнито»", "h_btns", true))
        group("Ярлыки")
        add(toggle("Показывать блок ярлыков", "h_card", true))
        add(colorRow("Цвет блока", "h_cardc", 0x1E2029))
        add(seek("Непрозрачность блока", "h_card_a", 0, 100, 100, "%"))
        add(seek("Скругление блока", "h_cr", 0, 40, 28, "px"))
        add(seek("Ярлыков в ряд", "h_cols", 3, 6, 4))
        add(seek("Размер ярлыков", "h_tile", 40, 84, 56, "px"))
        add(toggle("Кнопка «Добавить»", "h_plus", true))
        add(field("Список (Название|адрес, по строке). Долгое нажатие на ярлык — удалить", "h_links", DEF_LINKS, true))
        group("Часы и приветствие")
        add(toggle("Показывать часы", "h_clock", false))
        add(seek("Размер часов", "h_clocksize", 30, 120, 64))
        add(toggle("Печатающийся текст", "h_type", false))
        add(field("Фразы (каждая с новой строки)", "h_phr", DEF_PHRASES, true))
        add(seek("Скорость печати (меньше = быстрее)", "h_speed", 10, 200, 70, "мс"))
        add(seek("Размер текста", "h_size", 14, 40, 22))
        add(toggle("Мигающий курсор", "h_cursor", true))
    }

    private fun secWeb() {
        group("Поиск")
        add(chips("Поисковая система", "eng", ENG_NAME.toList(), 0))
        add(field("Свой поисковик (адрес с ?q=), если выбрано «Свой»", "search", ENG_URL[0], false))
        add(field("Своя домашняя страница (пусто = стартовая)", "home", "", false))
        group("Страницы")
        add(toggle("Тёмные страницы сайтов", "dark", false))
        add(toggle("Версия для ПК", "desk", false))
        add(seek("Масштаб текста на сайтах", "zoom", 50, 200, 100, "%"))
        add(toggle("Блокировать всплывающие окна", "nopop", true))
        add(toggle("Сторонние cookie", "tpc", true))
        group("Данные")
        add(action("Очистить cookie, кэш и историю") {
            wipeData()
            Toast.makeText(this, "Данные сайтов удалены", Toast.LENGTH_SHORT).show()
        })
    }

    // ---- вкладки ----
    private fun buildTabs() {
        sheetBody.removeAllViews()
        grp = sheetBody
        styleSheet()
        sheetBack.visibility = View.GONE
        sheetTitle.text = if (incognito) "Вкладки · инкогнито" else "Вкладки"
        tabs.forEachIndexed { i, w ->
            val t = w.title
            val u = w.url
            val name = if (u == HOME || u == null) "Стартовая страница" else if (t.isNullOrEmpty()) u else t
            val sub = if (u == HOME || u == null) "Новая вкладка" else u
            val row = LinearLayout(this)
            row.gravity = Gravity.CENTER_VERTICAL
            row.setPadding(dp(12), dp(10), dp(6), dp(10))
            row.background = if (i == cur) rounded(accentA(), 18, 2, accent()) else rounded(ptA(8), 18)
            val av = text(name.trim().take(1).uppercase(), 16f, onAcc())
            av.gravity = Gravity.CENTER
            av.background = rounded(accent(), 20)
            val col = LinearLayout(this)
            col.orientation = LinearLayout.VERTICAL
            val tt = text(name, 15f, pt())
            tt.setSingleLine()
            tt.ellipsize = TextUtils.TruncateAt.END
            val ss = text(sub, 12f, ptA(55))
            ss.setSingleLine()
            ss.ellipsize = TextUtils.TruncateAt.END
            col.addView(tt)
            col.addView(ss)
            val x = IconView(this, Ic.CLOSE)
            x.color = pt()
            x.glyph = 20
            x.setOnClickListener { closeTabAt(i); buildTabs() }
            row.addView(av, lp(dp(40), dp(40)))
            row.addView(col, lp(0, W, 1f).apply { leftMargin = dp(12); rightMargin = dp(6) })
            row.addView(x, lp(dp(40), dp(40)))
            row.setOnClickListener { select(i); closeSheet() }
            sheetBody.addView(row, lp(M, W).apply { bottomMargin = dp(8) })
        }
        group()
        add(action("Новая вкладка") { newTab(null); closeSheet() })
        add(action("Закрыть все вкладки", true) {
            while (tabs.size > 1) closeTabAt(tabs.size - 1)
            closeTabAt(0)
            closeSheet()
        })
    }

    // ================= жизненный цикл =================
    @Suppress("DEPRECATION")
    override fun onBackPressed() {
        when {
            custom != null -> hideCustom()
            sheet.visibility == View.VISIBLE -> {
                if (sheetMode == "settings" && section != null) { section = null; buildSettings() } else closeSheet()
            }
            url.hasFocus() -> { url.clearFocus(); hideKeyboard() }
            tabs[cur].canGoBack() -> tabs[cur].goBack()
            tabs.size > 1 -> closeTabAt(cur)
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
        if (incognito) wipeData()
        tabs.forEach { it.destroy() }
        super.onDestroy()
    }
}
