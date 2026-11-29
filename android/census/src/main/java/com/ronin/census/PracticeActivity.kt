package com.ronin.census

import android.app.Activity
import android.graphics.Color
import android.os.Bundle
import android.view.ViewGroup
import android.widget.ArrayAdapter
import android.widget.Button
import android.widget.EditText
import android.widget.LinearLayout
import android.widget.ListPopupWindow
import android.widget.ScrollView
import android.widget.TextView

/**
 * अभ्यास form (owner, 29 Nov: "किसी और app पर जाँचें"): screens shaped like the Census app's, with made-up data only.
 * Nothing here is saved or sent anywhere. Labels sit ABOVE the boxes and dropdowns open a list in their own window,
 * as in the real app, so the helper is tried on the same shapes.
 */
class PracticeActivity : Activity() {
    companion object { @Volatile var shown = false }
    private var page = 0
    private val answers = LinkedHashMap<String, String>()

    override fun onCreate(s: Bundle?) { super.onCreate(s); show() }
    override fun onResume() { super.onResume(); shown = true }
    override fun onPause() { shown = false; super.onPause() }

    private fun show() {
        val l = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL; setPadding(32, 48, 32, 48) }
        fun title(t: String) = l.addView(TextView(this).apply { text = t; textSize = 20f; setTextColor(Color.rgb(11, 95, 102)); setPadding(0, 0, 0, 24) })
        fun label(t: String) = l.addView(TextView(this).apply { text = t; textSize = 15f; setTextColor(Color.DKGRAY) })
        fun box(name: String, number: Boolean = false) {
            label(name)
            l.addView(EditText(this).apply {
                if (number) inputType = android.text.InputType.TYPE_CLASS_NUMBER
                setText(answers[name].orEmpty())
                addTextChangedListener(object : android.text.TextWatcher {
                    override fun afterTextChanged(e: android.text.Editable?) { answers[name] = e.toString() }
                    override fun beforeTextChanged(c: CharSequence?, a: Int, b: Int, d: Int) {}
                    override fun onTextChanged(c: CharSequence?, a: Int, b: Int, d: Int) {}
                })
            })
        }
        fun drop(name: String, hint: String, items: List<String>) {
            label(name)
            val v = TextView(this).apply {
                text = answers[name] ?: hint; textSize = 18f; isClickable = true; isFocusable = true
                setPadding(16, 24, 16, 24); setBackgroundColor(Color.rgb(235, 238, 240))
            }
            v.setOnClickListener {
                val pop = ListPopupWindow(this)
                pop.setAdapter(ArrayAdapter(this, android.R.layout.simple_list_item_1, items))
                pop.anchorView = v; pop.isModal = true
                pop.setOnItemClickListener { _, _, i, _ -> answers[name] = items[i]; v.text = items[i]; pop.dismiss() }
                pop.show()
            }
            l.addView(v, LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT).apply { bottomMargin = 16 })
        }
        fun next(t: String, f: () -> Unit) = l.addView(Button(this).apply { text = t; textSize = 18f; isAllCaps = false; setOnClickListener { f() } })
        when (page) {
            0 -> {
                title("अभ्यास: मकान की गणना (नकली data)")
                drop("भवन संख्या", "भवन चुनें", listOf("0001", "0002", "0003", "0004"))
                drop("मकान का वर्तमान उपयोग", "उपयोग चुनें", listOf("निवास", "संस्थागत", "गैर-आवासीय", "खाली", "बंद"))
                box("वर्तमान परिवार का आकार", number = true)
                box("मकान नंबर")
                box("मुहल्ला/बस्ती")
                next("आगे बढ़ें") { page = 1; show() }
            }
            1 -> {
                title("अभ्यास: सदस्य का विवरण (नकली data)")
                box("व्यक्ति का नाम")
                drop("मुखिया से संबंध", "संबंध चुनें", listOf("मुखिया", "पति/पत्नी", "पुत्र", "पुत्री", "माता", "पिता"))
                drop("लिंग", "लिंग चुनें", listOf("पुरुष", "स्त्री", "ट्रान्सजेंडर व्यक्ति"))
                box("आयु (पूर्ण वर्षों में)", number = true)
                drop("वर्तमान वैवाहिक स्थिति", "स्थिति चुनें", listOf("अविवाहित", "विवाहित", "विधवा/विधुर", "तलाकशुदा"))
                next("पिछला") { page = 0; show() }
                next("आगे बढ़ें") { page = 2; show() }
            }
            else -> {
                title("अभ्यास: जो भरा गया")
                for ((k, v) in answers) l.addView(TextView(this).apply { text = "$k: $v"; textSize = 17f; setPadding(0, 8, 0, 8) })
                if (answers.isEmpty()) l.addView(TextView(this).apply { text = "कुछ नहीं भरा" })
                next("फिर से शुरू") { answers.clear(); page = 0; show() }
            }
        }
        setContentView(ScrollView(this).apply { addView(l) }.also { root ->
            // Android 15+ draws under the status bar: keep everything below it (owner, 29 Nov: the first button was hidden)
            root.setOnApplyWindowInsetsListener { v, i ->
                if (android.os.Build.VERSION.SDK_INT >= 30) { val b = i.getInsets(android.view.WindowInsets.Type.systemBars() or android.view.WindowInsets.Type.ime()); v.setPadding(b.left, b.top, b.right, b.bottom) }
                else @Suppress("DEPRECATION") v.setPadding(i.systemWindowInsetLeft, i.systemWindowInsetTop, i.systemWindowInsetRight, i.systemWindowInsetBottom)
                i }
        })
    }
}
