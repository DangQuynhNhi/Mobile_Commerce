package com.dangquynhnhi.talent_k24411

import android.graphics.drawable.GradientDrawable
import android.os.Bundle
import android.view.View
import android.view.inputmethod.EditorInfo
import android.view.inputmethod.InputMethodManager
import android.widget.TextView
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.google.android.material.button.MaterialButton
import com.google.android.material.button.MaterialButtonToggleGroup
import com.google.android.material.card.MaterialCardView
import com.google.android.material.textfield.TextInputEditText
import com.google.android.material.textfield.TextInputLayout
import java.util.Locale

class MainActivity : AppCompatActivity() {

    private lateinit var cardMale: MaterialCardView
    private lateinit var cardFemale: MaterialCardView
    private lateinit var tvMaleSymbol: TextView
    private lateinit var tvFemaleSymbol: TextView
    private lateinit var tvMaleLabel: TextView
    private lateinit var tvFemaleLabel: TextView

    private lateinit var toggleUnit: MaterialButtonToggleGroup
    private lateinit var tilHeight: TextInputLayout
    private lateinit var tilWeight: TextInputLayout
    private lateinit var etHeight: TextInputEditText
    private lateinit var etWeight: TextInputEditText
    private lateinit var btnCalculate: MaterialButton
    private lateinit var btnReset: MaterialButton

    private lateinit var cardResult: MaterialCardView
    private lateinit var tvBmiScore: TextView
    private lateinit var tvBmiCategory: TextView
    private lateinit var tvHealthyRange: TextView
    private lateinit var tvHealthTip: TextView

    private var isMaleSelected = true
    private var isMetric = true

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_main)

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        bindViews()
        setupListeners()
        updateGenderSelection(isMale = true)
    }

    private fun bindViews() {
        cardMale = findViewById(R.id.cardMale)
        cardFemale = findViewById(R.id.cardFemale)
        tvMaleSymbol = findViewById(R.id.tvMaleSymbol)
        tvFemaleSymbol = findViewById(R.id.tvFemaleSymbol)
        tvMaleLabel = findViewById(R.id.tvMaleLabel)
        tvFemaleLabel = findViewById(R.id.tvFemaleLabel)

        toggleUnit = findViewById(R.id.toggleUnit)
        tilHeight = findViewById(R.id.tilHeight)
        tilWeight = findViewById(R.id.tilWeight)
        etHeight = findViewById(R.id.etHeight)
        etWeight = findViewById(R.id.etWeight)
        btnCalculate = findViewById(R.id.btnCalculate)
        btnReset = findViewById(R.id.btnReset)

        cardResult = findViewById(R.id.cardResult)
        tvBmiScore = findViewById(R.id.tvBmiScore)
        tvBmiCategory = findViewById(R.id.tvBmiCategory)
        tvHealthyRange = findViewById(R.id.tvHealthyRange)
        tvHealthTip = findViewById(R.id.tvHealthTip)
    }

    private fun setupListeners() {
        cardMale.setOnClickListener { updateGenderSelection(isMale = true) }
        cardFemale.setOnClickListener { updateGenderSelection(isMale = false) }

        toggleUnit.addOnButtonCheckedListener { _, checkedId, isChecked ->
            if (!isChecked) return@addOnButtonCheckedListener
            val metricSelected = checkedId == R.id.btnMetric
            if (metricSelected != isMetric) {
                isMetric = metricSelected
                updateUnitLabels()
                if (cardResult.visibility == View.VISIBLE) {
                    calculateAndDisplayBmi(hideKeyboard = false)
                }
            }
        }

        btnCalculate.setOnClickListener {
            calculateAndDisplayBmi(hideKeyboard = true)
        }

        btnReset.setOnClickListener {
            resetAll()
        }

        etWeight.setOnEditorActionListener { _, actionId, _ ->
            if (actionId == EditorInfo.IME_ACTION_DONE) {
                calculateAndDisplayBmi(hideKeyboard = true)
                true
            } else {
                false
            }
        }
    }

    private fun updateGenderSelection(isMale: Boolean) {
        isMaleSelected = isMale
        val activeStroke = ContextCompat.getColor(this, R.color.primary_teal)
        val inactiveStroke = ContextCompat.getColor(this, R.color.stroke_subtle)
        val activeText = ContextCompat.getColor(this, R.color.text_primary)
        val inactiveText = ContextCompat.getColor(this, R.color.text_secondary)
        val activeStrokeWidth = (2 * resources.displayMetrics.density).toInt()
        val inactiveStrokeWidth = (1 * resources.displayMetrics.density).toInt()

        cardMale.strokeColor = if (isMale) activeStroke else inactiveStroke
        cardMale.strokeWidth = if (isMale) activeStrokeWidth else inactiveStrokeWidth
        tvMaleSymbol.setTextColor(if (isMale) activeStroke else inactiveText)
        tvMaleLabel.setTextColor(if (isMale) activeText else inactiveText)

        cardFemale.strokeColor = if (!isMale) activeStroke else inactiveStroke
        cardFemale.strokeWidth = if (!isMale) activeStrokeWidth else inactiveStrokeWidth
        tvFemaleSymbol.setTextColor(if (!isMale) activeStroke else inactiveText)
        tvFemaleLabel.setTextColor(if (!isMale) activeText else inactiveText)
    }

    private fun updateUnitLabels() {
        tilHeight.error = null
        tilWeight.error = null

        val currentHeight = etHeight.text?.toString()?.toDoubleOrNull()
        val currentWeight = etWeight.text?.toString()?.toDoubleOrNull()

        if (isMetric) {
            tilHeight.hint = getString(R.string.hint_height_metric)
            tilHeight.suffixText = getString(R.string.suffix_cm)
            tilWeight.hint = getString(R.string.hint_weight_metric)
            tilWeight.suffixText = getString(R.string.suffix_kg)

            if (currentHeight != null && currentHeight > 0) {
                etHeight.setText(String.format(Locale.US, "%.1f", currentHeight * 2.54))
            }
            if (currentWeight != null && currentWeight > 0) {
                etWeight.setText(String.format(Locale.US, "%.1f", currentWeight * 0.45359237))
            }
        } else {
            tilHeight.hint = getString(R.string.hint_height_imperial)
            tilHeight.suffixText = getString(R.string.suffix_in)
            tilWeight.hint = getString(R.string.hint_weight_imperial)
            tilWeight.suffixText = getString(R.string.suffix_lb)

            if (currentHeight != null && currentHeight > 0) {
                etHeight.setText(String.format(Locale.US, "%.1f", currentHeight / 2.54))
            }
            if (currentWeight != null && currentWeight > 0) {
                etWeight.setText(String.format(Locale.US, "%.1f", currentWeight / 0.45359237))
            }
        }
    }

    private fun calculateAndDisplayBmi(hideKeyboard: Boolean) {
        tilHeight.error = null
        tilWeight.error = null

        val height = etHeight.text?.toString()?.trim()?.toDoubleOrNull()
        val weight = etWeight.text?.toString()?.trim()?.toDoubleOrNull()

        var hasError = false
        if (height == null || height <= 0.0) {
            tilHeight.error = getString(R.string.error_invalid_height)
            hasError = true
        }
        if (weight == null || weight <= 0.0) {
            tilWeight.error = getString(R.string.error_invalid_weight)
            hasError = true
        }
        if (hasError || height == null || weight == null) return

        if (hideKeyboard) {
            hideSoftKeyboard()
        }

        val bmi: Double
        val minHealthyWeight: Double
        val maxHealthyWeight: Double
        val unitSuffix: String

        if (isMetric) {
            val heightMeters = height / 100.0
            bmi = weight / (heightMeters * heightMeters)
            minHealthyWeight = 18.5 * heightMeters * heightMeters
            maxHealthyWeight = 24.9 * heightMeters * heightMeters
            unitSuffix = getString(R.string.suffix_kg)
        } else {
            bmi = (weight * 703.0) / (height * height)
            minHealthyWeight = (18.5 * height * height) / 703.0
            maxHealthyWeight = (24.9 * height * height) / 703.0
            unitSuffix = getString(R.string.suffix_lb)
        }

        val (categoryRes, tipRes, fgColorRes, bgColorRes) = when {
            bmi < 18.5 -> BmiStyle(
                R.string.category_underweight,
                R.string.tip_underweight,
                R.color.bmi_underweight,
                R.color.bmi_underweight_bg
            )
            bmi < 25.0 -> BmiStyle(
                R.string.category_normal,
                R.string.tip_normal,
                R.color.bmi_normal,
                R.color.bmi_normal_bg
            )
            bmi < 30.0 -> BmiStyle(
                R.string.category_overweight,
                R.string.tip_overweight,
                R.color.bmi_overweight,
                R.color.bmi_overweight_bg
            )
            else -> BmiStyle(
                R.string.category_obese,
                R.string.tip_obese,
                R.color.bmi_obese,
                R.color.bmi_obese_bg
            )
        }

        val fgColor = ContextCompat.getColor(this, fgColorRes)
        val bgColor = ContextCompat.getColor(this, bgColorRes)

        tvBmiScore.text = String.format(Locale.US, "%.1f", bmi)
        tvBmiScore.setTextColor(fgColor)

        tvBmiCategory.text = getString(categoryRes)
        tvBmiCategory.setTextColor(fgColor)
        tvBmiCategory.background = GradientDrawable().apply {
            cornerRadius = 50f * resources.displayMetrics.density
            setColor(bgColor)
        }

        tvHealthyRange.text = getString(
            R.string.healthy_range_format,
            minHealthyWeight,
            maxHealthyWeight,
            unitSuffix
        )
        tvHealthTip.text = getString(tipRes)

        if (cardResult.visibility != View.VISIBLE) {
            cardResult.alpha = 0f
            cardResult.visibility = View.VISIBLE
            cardResult.animate().alpha(1f).setDuration(250).start()
        }
    }

    private fun resetAll() {
        etHeight.text?.clear()
        etWeight.text?.clear()
        tilHeight.error = null
        tilWeight.error = null
        cardResult.visibility = View.GONE
        etHeight.requestFocus()
    }

    private fun hideSoftKeyboard() {
        currentFocus?.let { view ->
            val imm = getSystemService(INPUT_METHOD_SERVICE) as InputMethodManager
            imm.hideSoftInputFromWindow(view.windowToken, 0)
        }
    }

    private data class BmiStyle(
        val categoryRes: Int,
        val tipRes: Int,
        val fgColorRes: Int,
        val bgColorRes: Int
    )
}
