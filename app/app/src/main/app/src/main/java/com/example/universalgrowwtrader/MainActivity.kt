
package com.example.universalgrowwtrader

import android.app.Activity
import android.os.Bundle
import android.graphics.Color
import android.view.Gravity
import android.widget.*

class MainActivity : Activity() {

    private var balance = 200000.0
    private lateinit var balanceText: TextView
    private lateinit var statusText: TextView
    private lateinit var symbol: EditText
    private lateinit var quantity: EditText

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val layout = LinearLayout(this)
        layout.orientation = LinearLayout.VERTICAL
        layout.setPadding(20, 25, 20, 20)
        layout.setBackgroundColor(Color.rgb(245, 248, 250))

        fun addText(value: String, size: Float) {
            layout.addView(TextView(this).apply {
                text = value
                textSize = size
                setTextColor(Color.BLACK)
                setPadding(5, 12, 5, 12)
            })
        }

        addText("UNIVERSAL GROWW TRADER", 23f)
        addText("Your Trading Dashboard", 15f)

        balanceText = TextView(this).apply {
            textSize = 21f
            setTextColor(Color.rgb(0, 120, 75))
            text = "Demo Balance: ₹200000"
        }
        layout.addView(balanceText)

        addText("Select Broker", 16f)

        val broker = Spinner(this)
        broker.adapter = ArrayAdapter(
            this,
            android.R.layout.simple_spinner_dropdown_item,
            listOf("Groww", "Zerodha", "Upstox", "Angel One")
        )
        layout.addView(broker)

        symbol = EditText(this).apply {
            hint = "Stock Name e.g. RELIANCE"
        }
        layout.addView(symbol)

        quantity = EditText(this).apply {
            hint = "Quantity"
            inputType = 2
        }
        layout.addView(quantity)

        fun trade(isBuy: Boolean) {
            val name = symbol.text.toString().trim()
            val qty = quantity.text.toString().toIntOrNull()

            if (name.isEmpty() || qty == null || qty <= 0) {
                statusText.text = "Enter valid stock and quantity"
                return
            }

            val price = when (name.uppercase()) {
                "RELIANCE" -> 1250.0
                "TCS" -> 3800.0
                "HDFCBANK" -> 1650.0
                else -> 100.0
            }

            val amount = price * qty

            if (isBuy) {
                if (amount > balance) {
                    statusText.text = "Insufficient demo balance"
                    return
                }
                balance -= amount
                statusText.text = "Demo BUY: $qty $name"
            } else {
                balance += amount
                statusText.text = "Demo SELL: $qty $name"
            }

            balanceText.text =
                "Demo Balance: ₹${"%.2f".format(balance)}"
        }

        val buttons = LinearLayout(this)
        buttons.orientation = LinearLayout.HORIZONTAL

        val buy = Button(this).apply {
            text = "BUY"
            setOnClickListener { trade(true) }
        }

        val sell = Button(this).apply {
            text = "SELL"
            setOnClickListener { trade(false) }
        }

        buttons.addView(buy, LinearLayout.LayoutParams(0, -2, 1f))
        buttons.addView(sell, LinearLayout.LayoutParams(0, -2, 1f))
        layout.addView(buttons)

        statusText = TextView(this).apply {
            text = "Demo Trading Ready"
            textSize = 16f
            setTextColor(Color.DKGRAY)
        }
        layout.addView(statusText)

        addText("Live trading is not connected yet.", 14f)
        addText("Sample prices only. No real orders are sent.", 13f)

        val scroll = ScrollView(this)
        scroll.addView(layout)
        setContentView(scroll)
    }
}
