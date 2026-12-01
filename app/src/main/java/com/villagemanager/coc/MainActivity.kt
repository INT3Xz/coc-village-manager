
package com.villagemanager.coc

import android.graphics.Color
import android.os.Bundle
import android.view.Gravity
import android.view.View
import android.widget.Button
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity

class MainActivity : AppCompatActivity() {

    private val backgroundColor = Color.rgb(16, 21, 29)
    private val surfaceColor = Color.rgb(27, 36, 48)
    private val raisedSurfaceColor = Color.rgb(39, 51, 66)
    private val goldColor = Color.rgb(230, 184, 92)
    private val primaryTextColor = Color.rgb(243, 245, 247)
    private val mutedTextColor = Color.rgb(170, 181, 194)
    private val greenColor = Color.rgb(105, 201, 149)

    private lateinit var content: LinearLayout
    private lateinit var homeButton: Button
    private lateinit var builderButton: Button

    private enum class Village { HOME, BUILDER }
    private var selectedVillage = Village.HOME

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        window.statusBarColor = backgroundColor
        window.navigationBarColor = backgroundColor
        showDashboard()
    }

    private fun showDashboard() {
        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setBackgroundColor(backgroundColor)
        }

        val scroll = ScrollView(this)
        content = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(20), dp(20), dp(20), dp(20))
        }

        scroll.addView(content)
        root.addView(
            scroll,
            LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                0,
                1f
            )
        )

        val footer = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER
            setPadding(dp(12), dp(12), dp(12), dp(12))
            setBackgroundColor(surfaceColor)
        }

        homeButton = makeNavButton("Home Village") {
            selectVillage(Village.HOME)
        }
        builderButton = makeNavButton("Builder Base") {
            selectVillage(Village.BUILDER)
        }

        footer.addView(homeButton, weightedParams())
        footer.addView(builderButton, weightedParams())
        root.addView(footer)

        setContentView(root)
        renderVillage()
    }

    private fun renderVillage() {
        content.removeAllViews()

        addText("VILLAGE MANAGER", 13f, goldColor, true, top = 10)
        addText("Village Dashboard", 27f, primaryTextColor, true, top = 8)
        addText(
            "أداة لتحليل القرية وتنظيم خطط التطوير",
            14f,
            mutedTextColor,
            false,
            top = 6,
            bottom = 18
        )

        val villageTitle = if (selectedVillage == Village.HOME) {
            "Home Village"
        } else {
            "Builder Base"
        }

        val villageDescription = if (selectedVillage == Village.HOME) {
            "القرية الرئيسية"
        } else {
            "قرية البنّاء الليلية"
        }

        addCard {
            addCardText(villageTitle, 21f, primaryTextColor, true)
            addCardText(villageDescription, 14f, mutedTextColor, false, top = 4)
            addCardText(
                "الحالة: جاهز لإضافة محلل الشاشة",
                13f,
                greenColor,
                true,
                top = 14
            )
        }

        addSectionTitle("Screen Analyzer")
        addCard {
            addCardText("تحليل الشاشة", 17f, primaryTextColor, true)
            addCardText(
                "المرحلة الأولى تعرض هيكل التطبيق فقط. " +
                    "التقاط الشاشة والتعرّف على المباني سيُضافان لاحقًا.",
                14f,
                mutedTextColor,
                false,
                top = 8
            )

            val analyzeButton = makeActionButton("بدء التحليل") {
                Toast.makeText(
                    this@MainActivity,
                    "ميزة تحليل الشاشة ستُضاف لاحقًا.",
                    Toast.LENGTH_LONG
                ).show()
            }

            addView(analyzeButton, matchWrapParams(top = 14))
        }

        addSectionTitle("Village Overview")
        addCard {
            addInfoRow("الموارد", "بانتظار التحليل")
            addDivider()
            addInfoRow("المباني", "لم يتم التعرف عليها بعد")
            addDivider()
            addInfoRow("البنّاؤون", "بانتظار إدخال البيانات")
        }

        addSectionTitle("Upgrade Planner")
        addCard {
            addCardText("اقتراح التطوير التالي", 17f, primaryTextColor, true)
            addCardText(
                "ستظهر توصيات التطوير بعد تحليل بيانات القرية. " +
                    "لن ينفذ التطبيق أي ضغطات أو ترقيات داخل اللعبة.",
                14f,
                mutedTextColor,
                false,
                top = 8
            )
        }

        updateNavigationButtons()
    }

    private fun selectVillage(village: Village) {
        selectedVillage = village
        renderVillage()
    }

    private fun updateNavigationButtons() {
        styleNavButton(homeButton, selectedVillage == Village.HOME)
        styleNavButton(builderButton, selectedVillage == Village.BUILDER)
    }

    private fun addSectionTitle(title: String) {
        addText(title, 18f, goldColor, true, top = 20, bottom = 9)
    }

    private fun addCard(block: LinearLayout.() -> Unit) {
        val card = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(16), dp(16), dp(16), dp(16))
            setBackgroundColor(surfaceColor)
            block()
        }

        val params = LinearLayout.LayoutParams(
            LinearLayout.LayoutParams.MATCH_PARENT,
            LinearLayout.LayoutParams.WRAP_CONTENT
        )

        params.bottomMargin = dp(4)
        content.addView(card, params)
    }

    private fun LinearLayout.addCardText(
        value: String,
        size: Float,
        color: Int,
        bold: Boolean,
        top: Int = 0
    ) {
        val text = TextView(this@MainActivity).apply {
            text = value
            textSize = size
            setTextColor(color)
            if (bold) setTypeface(typeface, android.graphics.Typeface.BOLD)
        }

        addView(text, matchWrapParams(top = top))
    }

    private fun addText(
        value: String,
        size: Float,
        color: Int,
        bold: Boolean,
        top: Int = 0,
        bottom: Int = 0
    ) {
        val text = TextView(this).apply {
            text = value
            textSize = size
            setTextColor(color)
            if (bold) setTypeface(typeface, android.graphics.Typeface.BOLD)
            gravity = Gravity.START
        }

        val params = LinearLayout.LayoutParams(
            LinearLayout.LayoutParams.MATCH_PARENT,
            LinearLayout.LayoutParams.WRAP_CONTENT
        )

        params.topMargin = dp(top)
        params.bottomMargin = dp(bottom)
        content.addView(text, params)
    }

    private fun LinearLayout.addInfoRow(label: String, value: String) {
        val row = LinearLayout(this@MainActivity).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
        }

        val labelView = TextView(this@MainActivity).apply {
            text = label
            textSize = 14f
            setTextColor(primaryTextColor)
        }

        val valueView = TextView(this@MainActivity).apply {
            text = value
            textSize = 13f
            setTextColor(mutedTextColor)
            gravity = Gravity.END
        }

        row.addView(labelView, LinearLayout.LayoutParams(0, -2, 1f))
        row.addView(valueView)
        addView(row, matchWrapParams(vertical = 7))
    }

    private fun LinearLayout.addDivider() {
        val divider = View(this@MainActivity).apply {
            setBackgroundColor(raisedSurfaceColor)
        }

        val params = LinearLayout.LayoutParams(
            LinearLayout.LayoutParams.MATCH_PARENT,
            dp(1)
        )

        params.topMargin = dp(3)
        params.bottomMargin = dp(3)
        addView(divider, params)
    }

    private fun makeNavButton(
        label: String,
        action: () -> Unit
    ): Button {
        return Button(this).apply {
            text = label
            isAllCaps = false
            textSize = 12f
            setOnClickListener { action() }
        }
    }

    private fun styleNavButton(button: Button, selected: Boolean) {
        button.setTextColor(if (selected) goldColor else mutedTextColor)
        button.setBackgroundColor(if (selected) raisedSurfaceColor else surfaceColor)
    }

    private fun makeActionButton(
        label: String,
        action: () -> Unit
    ): Button {
        return Button(this).apply {
            text = label
            isAllCaps = false
            textSize = 14f
            setTextColor(Color.BLACK)
            setBackgroundColor(goldColor)
            setOnClickListener { action() }
        }
    }

    private fun weightedParams(): LinearLayout.LayoutParams {
        return LinearLayout.LayoutParams(0, dp(52), 1f).apply {
            marginStart = dp(4)
            marginEnd = dp(4)
        }
    }

    private fun matchWrapParams(
        top: Int = 0,
        vertical: Int = 0
    ): LinearLayout.LayoutParams {
        return LinearLayout.LayoutParams(
            LinearLayout.LayoutParams.MATCH_PARENT,
            LinearLayout.LayoutParams.WRAP_CONTENT
        ).apply {
            topMargin = dp(top)
            if (vertical > 0) {
                topMargin = dp(vertical)
                bottomMargin = dp(vertical)
            }
        }
    }

    private fun dp(value: Int): Int =
        (value * resources.displayMetrics.density).toInt()
}
