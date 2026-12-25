package com.xeno.turbonet

import android.app.Activity
import android.content.Intent
import android.graphics.Color
import android.net.VpnService
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.view.Gravity
import android.view.WindowManager
import android.widget.*
import java.util.Locale
import java.util.concurrent.Executors

class MainActivity : Activity() {
    private val worker = Executors.newSingleThreadExecutor()
    private val handler = Handler(Looper.getMainLooper())
    private lateinit var content: LinearLayout
    private lateinit var status: TextView
    private lateinit var speedText: TextView
    private var lastRx = -1L
    private var lastTx = -1L
    private var gameMode = false
    private var activePage = "HOME"
    private val blue = Color.rgb(0, 174, 255)
    private val panel = Color.rgb(9, 24, 43)
    private val bg = Color.rgb(3, 10, 21)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        window.statusBarColor = bg
        window.navigationBarColor = bg
        showPage("HOME")
        handler.post(ticker)
    }

    private val ticker = object : Runnable {
        override fun run() {
            val rx = android.net.TrafficStats.getTotalRxBytes()
            val tx = android.net.TrafficStats.getTotalTxBytes()
            if (lastRx >= 0 && rx >= lastRx && tx >= lastTx) {
                val down = (rx - lastRx) * 1000L / 2000L
                val up = (tx - lastTx) * 1000L / 2000L
                if (::speedText.isInitialized && activePage == "MONITOR") {
                    speedText.text = "↓ " + formatRate(down) + "     ↑ " + formatRate(up)
                }
            }
            lastRx = rx
            lastTx = tx
            handler.postDelayed(this, 2000)
        }
    }

    private fun formatRate(bytes: Long): String {
        val mb = bytes * 8.0 / 1_000_000.0
        return String.format(Locale.US, "%.2f Mbps", mb)
    }

    private fun showPage(page: String) {
        activePage = page
        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(18, 18, 18, 12)
            setBackgroundColor(bg)
        }
        val scroll = ScrollView(this)
        content = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL }
        scroll.addView(content)
        root.addView(scroll, LinearLayout.LayoutParams(-1, 0, 1f))
        val nav = LinearLayout(this).apply {
            gravity = Gravity.CENTER
            setPadding(0, 8, 0, 4)
            setBackgroundColor(panel)
        }
        listOf("HOME", "MONITOR", "GAME", "FIREWALL", "MORE").forEach { item ->
            val b = Button(this).apply {
                text = item
                textSize = 10f
                setTextColor(if (page == item) blue else Color.LTGRAY)
                setBackgroundColor(Color.TRANSPARENT)
                setOnClickListener { showPage(item) }
            }
            nav.addView(b, LinearLayout.LayoutParams(0, -2, 1f))
        }
        root.addView(nav)
        setContentView(root)

        when (page) {
            "HOME" -> home()
            "MONITOR" -> monitor()
            "GAME" -> game()
            "FIREWALL" -> firewall()
            else -> more()
        }
    }

    private fun title(text: String) {
        content.addView(TextView(this).apply {
            this.text = text
            textSize = 24f
            setTextColor(blue)
            setPadding(0, 10, 0, 8)
        })
    }

    private fun card(text: String, size: Float = 15f): TextView {
        val view = TextView(this).apply {
            this.text = text
            textSize = size
            setTextColor(Color.WHITE)
            setPadding(16, 16, 16, 16)
            setBackgroundColor(panel)
        }
        val lp = LinearLayout.LayoutParams(-1, -2)
        lp.setMargins(0, 6, 0, 6)
        content.addView(view, lp)
        return view
    }

    private fun action(text: String, onClick: () -> Unit) {
        val b = Button(this).apply {
            this.text = text
            setTextColor(Color.WHITE)
            setBackgroundColor(Color.rgb(0, 95, 170))
            setOnClickListener { onClick() }
        }
        val lp = LinearLayout.LayoutParams(-1, -2)
        lp.setMargins(0, 5, 0, 5)
        content.addView(b, lp)
    }

    private fun home() {
        title("XENO TURBO NET")
        card("NETWORK ACCELERATION & DIAGNOSTICS", 12f)
        val turbo = card("◉  MASTER TURBO\nMonitoring and safe network checks", 20f)
        action("ACTIVATE / REFRESH TURBO") { runDiagnostics() }
        card("SIX ENGINE MODULES\n01  SPEED CORE — TCP / BBR status\n02  DNS BOOST — hostname lookup test\n03  ROUTE ENGINE — active network route\n04  GAME TURBO — game launch + keep-awake mode\n05  SIGNAL ENGINE — transport diagnostics\n06  PACKET ENGINE — live RX / TX counters")
        status = card("Checking device and network…", 14f)
        action("RUN FULL DIAGNOSTICS") { runDiagnostics() }
        action("CHECK / ENABLE BBR (ROOT)") {
            worker.execute {
                val result = RootShell.enableBbr()
                runOnUiThread { status.text = "BBR: " + result.output }
            }
        }
        runDiagnostics()
    }

    private fun runDiagnostics() {
        if (!::status.isInitialized) return
        status.text = "Running diagnostics…"
        worker.execute {
            val r = EngineController(this).inspect()
            runOnUiThread {
                status.text = "NETWORK: " + r.network +
                    "\nROOT: " + if (r.root) "AVAILABLE" else "NOT AVAILABLE" +
                    "\nTCP CONGESTION: " + r.tcp +
                    "\nDNS LOOKUP: " + r.dns +
                    "\nREACHABILITY: " + r.ping +
                    "\nTOTAL RX: " + r.rx + " bytes" +
                    "\nTOTAL TX: " + r.tx + " bytes"
            }
        }
    }

    private fun monitor() {
        title("NETWORK MONITOR")
        card("LIVE TRAFFIC RATE", 13f)
        speedText = card("↓ Measuring…     ↑ Measuring…", 22f)
        card("Counters are read from Android TrafficStats. Values represent device-wide traffic, not a carrier speed-test result.", 13f)
        action("REFRESH NETWORK DETAILS") {
            worker.execute {
                val r = EngineController(this).inspect()
                runOnUiThread { card("NETWORK: " + r.network + "\nDNS: " + r.dns + "\nProbe: " + r.ping) }
            }
        }
    }

    private fun game() {
        title("GAME TURBO")
        card("GAME SESSION MODE\nKeeps this app screen awake while enabled. Android may apply additional vendor game optimizations separately.")
        action(if (gameMode) "TURN GAME SESSION MODE OFF" else "TURN GAME SESSION MODE ON") {
            gameMode = !gameMode
            if (gameMode) window.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
            else window.clearFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
            showPage("GAME")
        }
        action("LAUNCH FREE FIRE") { launchFirst(listOf("com.dts.freefireth", "com.dts.freefiremax")) }
        action("OPEN ANDROID GAME / BATTERY SETTINGS") {
            try { startActivity(Intent(android.provider.Settings.ACTION_BATTERY_SAVER_SETTINGS)) }
            catch (_: Exception) { Toast.makeText(this, "Settings unavailable", Toast.LENGTH_SHORT).show() }
        }
    }

    private fun launchFirst(packages: List<String>) {
        for (pkg in packages) {
            val launch = packageManager.getLaunchIntentForPackage(pkg)
            if (launch != null) { startActivity(launch); return }
        }
        Toast.makeText(this, "Free Fire is not installed", Toast.LENGTH_LONG).show()
    }

    private fun firewall() {
        title("APP FIREWALL")
        card("Android per-app blocking requires a local VPN firewall service and user approval. This build does not block apps yet; no fake Allowed / Blocked switches are shown.")
        action("CHECK VPN PERMISSION FLOW") {
            val intent = VpnService.prepare(this)
            if (intent != null) startActivityForResult(intent, 701)
            else Toast.makeText(this, "VPN permission already granted to this app", Toast.LENGTH_LONG).show()
        }
    }

    private fun more() {
        title("SYSTEM & SETTINGS")
        card("ROOT ACCESS\n" + if (RootShell.isAvailable()) "KernelSU / su available" else "Root not available")
        action("CHECK ROOT STATUS") {
            worker.execute {
                val yes = RootShell.isAvailable()
                runOnUiThread { card(if (yes) "ROOT AVAILABLE" else "ROOT NOT AVAILABLE") }
            }
        }
        action("CHECK TCP CONGESTION ALGORITHMS") {
            worker.execute {
                val algorithms = RootShell.algorithms()
                val current = RootShell.currentTcp()
                runOnUiThread { card("Available: " + algorithms + "\nCurrent: " + current) }
            }
        }
        card("IMPORTANT\nThe app cannot create extra carrier bandwidth. Results depend on signal, tower congestion, plan, device kernel and remote server.")
    }

    override fun onDestroy() {
        handler.removeCallbacks(ticker)
        worker.shutdown()
        super.onDestroy()
    }
}
