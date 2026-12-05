package id.dewiafieanti.multiwindows

import android.app.Activity
import android.os.Bundle
import android.graphics.Color
import android.graphics.Typeface
import android.view.View
import android.view.ViewGroup
import android.view.Gravity
import android.webkit.CookieManager
import android.webkit.WebChromeClient
import android.webkit.WebSettings
import android.webkit.WebView
import android.webkit.WebViewClient
import android.widget.*
import android.graphics.drawable.GradientDrawable
import android.text.InputType
import android.view.inputmethod.InputMethodManager
import android.content.Context
import android.util.TypedValue

class MainActivity : Activity() {
    private val bg = Color.rgb(11, 18, 32)
    private val panel = Color.rgb(21, 31, 49)
    private val line = Color.rgb(43, 58, 82)
    private val accent = Color.rgb(101, 217, 180)
    private val muted = Color.rgb(170, 183, 202)
    private lateinit var root: LinearLayout
    private lateinit var grid: GridLayout
    private lateinit var urlInput: EditText
    private lateinit var columnSpinner: Spinner
    private val panes = mutableListOf<Pane>()
    private var nextId = 1

    data class Pane(val id: Int, val url: String, val web: WebView, val card: LinearLayout)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        window.statusBarColor = bg
        window.navigationBarColor = bg
        CookieManager.getInstance().setAcceptCookie(true)
        CookieManager.getInstance().setAcceptThirdPartyCookies(WebView(this), true)
        buildUi()
    }

    private fun dp(v: Int): Int = (v * resources.displayMetrics.density).toInt()

    private fun rounded(color: Int, stroke: Int = line): GradientDrawable =
        GradientDrawable().apply {
            setColor(color); cornerRadius = dp(14).toFloat()
            setStroke(dp(1), stroke)
        }

    private fun text(value: String, size: Float, color: Int = Color.WHITE, bold: Boolean = false): TextView =
        TextView(this).apply {
            text = value; setTextColor(color)
            setTextSize(TypedValue.COMPLEX_UNIT_SP, size)
            if (bold) setTypeface(typeface, Typeface.BOLD)
        }

    private fun button(label: String, primary: Boolean = false, danger: Boolean = false, action: () -> Unit): Button =
        Button(this).apply {
            text = label
            isAllCaps = false
            textSize = 12f
            setTextColor(if (primary) Color.rgb(5, 37, 29) else Color.WHITE)
            background = rounded(if (primary) accent else if (danger) Color.rgb(116, 61, 74) else Color.rgb(41, 58, 85),
                if (primary) accent else line)
            setPadding(dp(8), 0, dp(8), 0)
            setOnClickListener { action() }
        }

    private fun buildUi() {
        root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setBackgroundColor(bg)
        }
        val header = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(18), dp(18), dp(18), dp(14))
            setBackgroundColor(Color.rgb(16, 26, 42))
        }
        header.addView(text("▦ Multi Windows Browser", 21f, Color.WHITE, true))
        header.addView(text("Banyak panel · browser Android · video bersamaan", 12f, muted))
        root.addView(header)

        val scroll = ScrollView(this)
        val content = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(12), dp(12), dp(12), dp(24))
        }
        val controls = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            background = rounded(panel)
            setPadding(dp(12), dp(12), dp(12), dp(12))
        }
        controls.addView(text("Tambah jendela browser", 16f, Color.WHITE, true))
        urlInput = EditText(this).apply {
            hint = "Masukkan URL, contoh https://youtube.com"
            setHintTextColor(muted)
            setTextColor(Color.WHITE)
            textSize = 14f
            singleLine = true
            inputType = InputType.TYPE_CLASS_TEXT or InputType.TYPE_TEXT_VARIATION_URI
            setPadding(dp(12), dp(10), dp(12), dp(10))
            background = rounded(Color.rgb(12, 21, 36))
        }
        val addRow = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
        }
        addRow.addView(urlInput, LinearLayout.LayoutParams(0, dp(50), 1f))
        addRow.addView(button("＋ Tambah", true) { addPaneFromInput() },
            LinearLayout.LayoutParams(dp(104), dp(50)).apply { leftMargin = dp(8) })
        controls.addView(addRow, LinearLayout.LayoutParams(-1, -2).apply { topMargin = dp(9) })

        val options = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
        }
        columnSpinner = Spinner(this).apply {
            adapter = ArrayAdapter(this@MainActivity, android.R.layout.simple_spinner_dropdown_item,
                listOf("1 kolom", "2 kolom", "3 kolom"))
            setSelection(1)
        }
        options.addView(text("Grid", 13f, muted))
        options.addView(columnSpinner, LinearLayout.LayoutParams(dp(125), dp(48)).apply { leftMargin = dp(8) })
        options.addView(button("▶ Play Semua") { playAll() }, LinearLayout.LayoutParams(-2, dp(46)).apply { leftMargin = dp(6) })
        controls.addView(options, LinearLayout.LayoutParams(-1, -2).apply { topMargin = dp(8) })

        val actions = LinearLayout(this).apply { orientation = LinearLayout.HORIZONTAL }
        actions.addView(button("Ⅱ Pause Semua") { pauseAll() }, LinearLayout.LayoutParams(0, dp(44), 1f))
        actions.addView(button("🔇 Mute Semua") { muteAll(true) }, LinearLayout.LayoutParams(0, dp(44), 1f).apply { leftMargin = dp(6) })
        actions.addView(button("🔊 Suara Semua") { muteAll(false) }, LinearLayout.LayoutParams(0, dp(44), 1f).apply { leftMargin = dp(6) })
        controls.addView(actions, LinearLayout.LayoutParams(-1, -2).apply { topMargin = dp(8) })
        content.addView(controls)

        grid = GridLayout(this).apply { columnCount = 2; useDefaultMargins = false }
        content.addView(grid, LinearLayout.LayoutParams(-1, -2).apply { topMargin = dp(12) })
        content.addView(text("Catatan: beberapa situs melarang tampilan tertanam atau membatasi pemutaran video. Autoplay bersuara dapat tetap memerlukan sentuhan pengguna. Performa tergantung RAM dan kemampuan HP.", 12f, muted),
            LinearLayout.LayoutParams(-1, -2).apply { topMargin = dp(14) })

        scroll.addView(content)
        root.addView(scroll, LinearLayout.LayoutParams(-1, 0, 1f))
        setContentView(root)
        columnSpinner.onItemSelectedListener = object : AdapterView.OnItemSelectedListener {
            override fun onNothingSelected(parent: AdapterView<*>?) {}
            override fun onItemSelected(parent: AdapterView<*>?, view: View?, position: Int, id: Long) { renderGrid() }
        }
        addPane("https://www.google.com")
    }

    private fun normalizeUrl(raw: String): String? {
        var value = raw.trim()
        if (value.isEmpty()) return null
        if (!value.startsWith("http://") && !value.startsWith("https://")) value = "https://$value"
        return try {
            val uri = android.net.Uri.parse(value)
            if (uri.host.isNullOrBlank()) null else value
        } catch (_: Exception) { null }
    }

    private fun addPaneFromInput() {
        val url = normalizeUrl(urlInput.text.toString())
        if (url == null) {
            Toast.makeText(this, "Masukkan URL yang valid", Toast.LENGTH_SHORT).show()
            return
        }
        addPane(url)
        urlInput.setText("")
        (getSystemService(Context.INPUT_METHOD_SERVICE) as InputMethodManager)
            .hideSoftInputFromWindow(urlInput.windowToken, 0)
    }

    private fun addPane(url: String) {
        val web = WebView(this)
        web.setBackgroundColor(Color.BLACK)
        web.settings.apply {
            javaScriptEnabled = true
            domStorageEnabled = true
            databaseEnabled = true
            loadsImagesAutomatically = true
            mediaPlaybackRequiresUserGesture = false
            javaScriptCanOpenWindowsAutomatically = true
            setSupportMultipleWindows(false)
            mixedContentMode = WebSettings.MIXED_CONTENT_COMPATIBILITY_MODE
            userAgentString = WebSettings.getDefaultUserAgent(this@MainActivity)
        }
        web.webChromeClient = WebChromeClient()
        web.webViewClient = WebViewClient()
        val card = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            background = rounded(panel)
            clipToOutline = true
            setPadding(dp(5), dp(5), dp(5), dp(5))
        }
        val titleRow = LinearLayout(this).apply { orientation = LinearLayout.HORIZONTAL; gravity = Gravity.CENTER_VERTICAL }
        val host = android.net.Uri.parse(url).host ?: url
        titleRow.addView(text("Jendela $nextId · $host", 12f, Color.WHITE, true),
            LinearLayout.LayoutParams(0, dp(38), 1f))
        titleRow.addView(button("×") {
            val p = panes.firstOrNull { it.card === card }
            if (p != null) { p.web.stopLoading(); p.web.destroy(); panes.remove(p); renderGrid() }
        }, LinearLayout.LayoutParams(dp(42), dp(38)))
        card.addView(titleRow)
        card.addView(web, LinearLayout.LayoutParams(-1, dp(210)))
        val buttons = LinearLayout(this).apply { orientation = LinearLayout.HORIZONTAL }
        buttons.addView(button("▶") { runVideoCommand(web, "play") }, LinearLayout.LayoutParams(0, dp(40), 1f))
        buttons.addView(button("Ⅱ") { runVideoCommand(web, "pause") }, LinearLayout.LayoutParams(0, dp(40), 1f).apply { leftMargin = dp(3) })
        buttons.addView(button("🔊") { runVideoCommand(web, "unmute") }, LinearLayout.LayoutParams(0, dp(40), 1f).apply { leftMargin = dp(3) })
        buttons.addView(button("🔇") { runVideoCommand(web, "mute") }, LinearLayout.LayoutParams(0, dp(40), 1f).apply { leftMargin = dp(3) })
        card.addView(buttons)
        val p = Pane(nextId++, url, web, card)
        panes.add(p)
        web.loadUrl(url)
        renderGrid()
    }

    private fun renderGrid() {
        if (!::grid.isInitialized) return
        val cols = if (::columnSpinner.isInitialized) columnSpinner.selectedItemPosition + 1 else 2
        grid.removeAllViews()
        grid.columnCount = cols
        val width = resources.displayMetrics.widthPixels - dp(24)
        val cellWidth = width / cols
        panes.forEach { p ->
            val lp = GridLayout.LayoutParams().apply {
                width = if (cols == 1) -1 else cellWidth - dp(5)
                height = -2
                setMargins(dp(2), dp(3), dp(2), dp(7))
                columnSpec = GridLayout.spec(GridLayout.UNDEFINED, 1f)
            }
            grid.addView(p.card, lp)
        }
    }

    private fun runVideoCommand(web: WebView, command: String) {
        val js = when (command) {
            "play" -> "(function(){document.querySelectorAll('video').forEach(v=>{v.muted=false;v.play().catch(()=>{});});document.querySelectorAll('iframe').forEach(f=>{try{f.contentWindow.postMessage(JSON.stringify({event:'command',func:'playVideo',args:[]}), '*');}catch(e){}})})()"
            "pause" -> "(function(){document.querySelectorAll('video').forEach(v=>v.pause());document.querySelectorAll('iframe').forEach(f=>{try{f.contentWindow.postMessage(JSON.stringify({event:'command',func:'pauseVideo',args:[]}), '*');}catch(e){}})})()"
            "mute" -> "(function(){document.querySelectorAll('video,audio').forEach(v=>v.muted=true);document.querySelectorAll('iframe').forEach(f=>{try{f.contentWindow.postMessage(JSON.stringify({event:'command',func:'mute',args:[]}), '*');}catch(e){}})})()"
            else -> "(function(){document.querySelectorAll('video,audio').forEach(v=>v.muted=false);document.querySelectorAll('iframe').forEach(f=>{try{f.contentWindow.postMessage(JSON.stringify({event:'command',func:'unMute',args:[]}), '*');}catch(e){}})})()"
        }
        web.evaluateJavascript(js, null)
    }

    private fun playAll() {
        panes.forEach { runVideoCommand(it.web, "play") }
        Toast.makeText(this, "Perintah Play dikirim ke semua panel", Toast.LENGTH_SHORT).show()
    }
    private fun pauseAll() { panes.forEach { runVideoCommand(it.web, "pause") } }
    private fun muteAll(mute: Boolean) { panes.forEach { runVideoCommand(it.web, if (mute) "mute" else "unmute") } }

    override fun onPause() {
        super.onPause()
        panes.forEach { it.web.onPause() }
    }
    override fun onResume() {
        super.onResume()
        panes.forEach { it.web.onResume() }
    }
    override fun onDestroy() {
        panes.forEach { it.web.destroy() }
        super.onDestroy()
    }
}
