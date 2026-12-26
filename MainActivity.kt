package com.example.universalgrowwtrader

import android.app.Activity
import android.app.AlertDialog
import android.os.Bundle
import android.graphics.Color
import android.view.Gravity
import android.widget.*
import java.util.Locale

class MainActivity : Activity() {
    private var demoBalance = 200000.0
    private var demoPnl = 0.0
    private var isDemo = true
    private lateinit var balanceView: TextView
    private lateinit var pnlView: TextView
    private lateinit var modeView: TextView
    private lateinit var brokerSpinner: Spinner
    private lateinit var symbolInput: EditText
    private lateinit var quantityInput: EditText
    private lateinit var statusView: TextView

    private fun money(value: Double) = "₹" + String.format(Locale.US, "%,.2f", value)
    private fun dp(v: Int) = (v * resources.displayMetrics.density).toInt()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        buildScreen()
    }

    private fun buildScreen() {
        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(16), dp(18), dp(16), dp(16))
            setBackgroundColor(Color.rgb(247, 249, 252))
        }
        val scroll = ScrollView(this)
        val content = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL }
        scroll.addView(content)

        content.addView(text("UNIVERSAL GROWW TRADER", 22, Color.rgb(20, 90, 65), true))
        content.addView(text("Trading dashboard • Android 10+", 13, Color.DKGRAY, false))
        content.addView(space(14))

        val cards = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL; setPadding(dp(14), dp(14), dp(14), dp(14)); setBackgroundColor(Color.WHITE) }
        modeView = text("MODE: DEMO TRADING", 16, Color.rgb(20, 90, 65), true)
        balanceView = text("Demo balance: ${money(demoBalance)}", 19, Color.BLACK, true)
        pnlView = text("Today's P/L: ${money(demoPnl)}", 16, Color.DKGRAY, true)
        cards.addView(modeView); cards.addView(space(8)); cards.addView(balanceView); cards.addView(space(6)); cards.addView(pnlView)
        content.addView(cards)
        content.addView(space(12))

        content.addView(text("Select broker", 15, Color.BLACK, true))
        brokerSpinner = Spinner(this)
        val brokers = listOf("Groww", "Zerodha", "Upstox", "Angel One", "Other broker")
        brokerSpinner.adapter = ArrayAdapter(this, android.R.layout.simple_spinner_dropdown_item, brokers)
        content.addView(brokerSpinner)
        content.addView(space(10))

        content.addView(text("Trading mode", 15, Color.BLACK, true))
        val modes = LinearLayout(this).apply { orientation = LinearLayout.HORIZONTAL }
        modes.addView(actionButton("Demo mode") { setMode(true) }, LinearLayout.LayoutParams(0, dp(48), 1f))
        modes.addView(actionButton("Live mode") { setMode(false) }, LinearLayout.LayoutParams(0, dp(48), 1f))
        content.addView(modes)
        content.addView(space(14))

        content.addView(text("Place demo order", 17, Color.BLACK, true))
        symbolInput = EditText(this).apply { hint = "Stock symbol e.g. RELIANCE"; setSingleLine(true) }
        quantityInput = EditText(this).apply { hint = "Quantity"; inputType = 2; setSingleLine(true) }
        content.addView(symbolInput); content.addView(quantityInput)
        val orders = LinearLayout(this).apply { orientation = LinearLayout.HORIZONTAL }
        orders.addView(actionButton("BUY (DEMO)") { placeDemoOrder(true) }, LinearLayout.LayoutParams(0, dp(48), 1f))
        orders.addView(actionButton("SELL (DEMO)") { placeDemoOrder(false) }, LinearLayout.LayoutParams(0, dp(48), 1f))
        content.addView(orders)
        content.addView(space(12))

        content.addView(text("Market watchlist", 17, Color.BLACK, true))
        listOf("NIFTY 50     Demo feed: 24,000.00", "BANK NIFTY  Demo feed: 51,000.00", "RELIANCE      Sample: 1,250.00", "TCS                  Sample: 3,800.00", "HDFCBANK   Sample: 1,650.00").forEach {
            val row = TextView(this).apply {
                text = it; textSize = 15f; setTextColor(Color.DKGRAY)
                setPadding(dp(12), dp(12), dp(12), dp(12)); setBackgroundColor(Color.WHITE)
            }
            content.addView(row); content.addView(space(4))
        }
        content.addView(space(10))
        statusView = text("Status: Demo mode ready. Prices shown here are sample values, not live market quotes.", 13, Color.DKGRAY, false)
        content.addView(statusView)
        content.addView(space(12))
        content.addView(text("Important: This starter app does not send orders to any broker. Live API integration requires each broker's official approval, API credentials and secure backend. Never enter API secrets in this app or GitHub.", 12, Color.rgb(150, 65, 25), false))
        root.addView(scroll)
        setContentView(root)
    }

    private fun setMode(demo: Boolean) {
        if (!demo) {
            isDemo = true
            AlertDialog.Builder(this)
                .setTitle("Live trading not connected")
                .setMessage("Live trading is not enabled yet. Connect an approved broker API through a secure backend before placing real orders. The app remains in Demo mode.")
                .setPositiveButton("OK", null).show()
            return
        }
        isDemo = true
        modeView.text = "MODE: DEMO TRADING"
        statusView.text = "Status: Demo mode active. No real money or broker orders are used."
    }

    private fun placeDemoOrder(isBuy: Boolean) {
        if (!isDemo) { setMode(false); return }
        val symbol = symbolInput.text.toString().trim().uppercase(Locale.ROOT)
        val qty = quantityInput.text.toString().toIntOrNull()
        if (symbol.isBlank() || qty == null || qty <= 0) {
            Toast.makeText(this, "Stock symbol aur valid quantity bhariye", Toast.LENGTH_SHORT).show()
            return
        }
        // Illustrative fixed sample price for local paper-trading only.
        val samplePrice = when (symbol) {
            "RELIANCE" -> 1250.0
            "TCS" -> 3800.0
            "HDFCBANK" -> 1650.0
            else -> 100.0
        }
        val value = samplePrice * qty
        if (isBuy) {
            if (value > demoBalance) {
                Toast.makeText(this, "Demo balance kam hai", Toast.LENGTH_SHORT).show()
                return
            }
            demoBalance -= value
            statusView.text = "Demo BUY: $qty $symbol @ ${money(samplePrice)}. Order sirf simulation hai."
        } else {
            demoBalance += value
            demoPnl += value * 0.001
            statusView.text = "Demo SELL: $qty $symbol @ ${money(samplePrice)}. P/L illustrative hai."
        }
        balanceView.text = "Demo balance: ${money(demoBalance)}"
        pnlView.text = "Today's simulated P/L: ${money(demoPnl)}"
    }

    private fun text(value: String, size: Int, color: Int, bold: Boolean): TextView =
        TextView(this).apply {
            text = value; textSize = size.toFloat(); setTextColor(color)
            if (bold) setTypeface(null, android.graphics.Typeface.BOLD)
        }

    private fun space(height: Int) = TextView(this).apply { text = ""; this.height = dp(height) }

    private fun actionButton(label: String, action: () -> Unit): Button =
        Button(this).apply { text = label; textSize = 12f; setOnClickListener { action() } }
}
