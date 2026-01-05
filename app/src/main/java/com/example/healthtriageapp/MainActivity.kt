package com.example.healthtriageapp

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.Button
import android.widget.CheckBox
import android.widget.EditText
import android.widget.LinearLayout
import android.widget.RadioButton
import android.widget.RadioGroup
import android.widget.SeekBar
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity

class MainActivity : AppCompatActivity() {

    // --- UI Elements ---
    private lateinit var ageInput: EditText
    private lateinit var genderRadioGroup: RadioGroup
    // Symptoms
    private lateinit var chestPainCheckbox: CheckBox
    private lateinit var fatigueCheckbox: CheckBox
    private lateinit var breathlessnessCheckbox: CheckBox
    // Conditional UI
    private lateinit var chestPainSeverityLayout: LinearLayout
    private lateinit var chestPainSeveritySlider: SeekBar
    // Symptom Duration
    private lateinit var symptomDurationRadioGroup: RadioGroup
    // Known Conditions
    private lateinit var diabetesCheckbox: CheckBox
    private lateinit var highBPCheckbox: CheckBox
    private lateinit var heartConditionCheckbox: CheckBox
    private lateinit var noConditionsCheckbox: CheckBox
    // Optional Vitals
    private lateinit var bpInput: EditText
    private lateinit var glucoseInput: EditText
    // Action Button
    private lateinit var checkHealthRiskButton: Button

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)
        initializeViews()
        setupListeners()
    }

    private fun initializeViews() {
        ageInput = findViewById(R.id.ageInput)
        genderRadioGroup = findViewById(R.id.genderRadioGroup)
        chestPainCheckbox = findViewById(R.id.chestPainCheckbox)
        fatigueCheckbox = findViewById(R.id.fatigueCheckbox)
        breathlessnessCheckbox = findViewById(R.id.breathlessnessCheckbox)
        chestPainSeverityLayout = findViewById(R.id.chestPainSeverityLayout)
        chestPainSeveritySlider = findViewById(R.id.chestPainSeveritySlider)
        symptomDurationRadioGroup = findViewById(R.id.symptomDurationRadioGroup)
        diabetesCheckbox = findViewById(R.id.diabetesCheckbox)
        highBPCheckbox = findViewById(R.id.highBPCheckbox)
        heartConditionCheckbox = findViewById(R.id.heartConditionCheckbox)
        noConditionsCheckbox = findViewById(R.id.noConditionsCheckbox)
        bpInput = findViewById(R.id.bpInput)
        glucoseInput = findViewById(R.id.glucoseInput)
        checkHealthRiskButton = findViewById(R.id.checkHealthRiskButton)
    }

    private fun setupListeners() {
        chestPainCheckbox.setOnCheckedChangeListener { _, isChecked ->
            chestPainSeverityLayout.visibility = if (isChecked) View.VISIBLE else View.GONE
        }

        noConditionsCheckbox.setOnCheckedChangeListener { _, isChecked ->
            if (isChecked) {
                diabetesCheckbox.isChecked = false
                highBPCheckbox.isChecked = false
                heartConditionCheckbox.isChecked = false
            }
        }

        val conditionCheckBoxes = listOf(diabetesCheckbox, highBPCheckbox, heartConditionCheckbox)
        conditionCheckBoxes.forEach { checkBox ->
            checkBox.setOnCheckedChangeListener { _, isChecked ->
                if (isChecked) {
                    noConditionsCheckbox.isChecked = false
                }
            }
        }

        checkHealthRiskButton.setOnClickListener {
            processHealthCheck()
        }
    }

    private fun processHealthCheck() {
        if (!areInputsValid()) {
            return
        }

        val age = ageInput.text.toString().toInt()
        val gender = if (genderRadioGroup.checkedRadioButtonId == R.id.maleRadioButton) "Male" else "Female"
        val hasChestPain = chestPainCheckbox.isChecked
        val chestPainSeverity = chestPainSeveritySlider.progress
        val hasFatigue = fatigueCheckbox.isChecked
        val hasBreathlessness = breathlessnessCheckbox.isChecked

        var symptomDuration = ""
        if (hasChestPain || hasFatigue || hasBreathlessness) {
            val selectedDurationId = symptomDurationRadioGroup.checkedRadioButtonId
            symptomDuration = when (selectedDurationId) {
                R.id.durationOption1 -> "Less than 24 hours"
                R.id.durationOption2 -> "1-3 days"
                R.id.durationOption3 -> "More than 3 days"
                else -> "" // Should be caught by validation, but good to have a default
            }
        }

        val hasDiabetes = diabetesCheckbox.isChecked
        val hasHighBP = highBPCheckbox.isChecked
        val hasHeartCondition = heartConditionCheckbox.isChecked

        val systolicBP = bpInput.text.toString().toIntOrNull()
        val glucose = glucoseInput.text.toString().toIntOrNull()

        val result = RiskCalculator().calculateRisk(
            age = age,
            gender = gender,
            hasChestPain = hasChestPain,
            hasFatigue = hasFatigue,
            hasBreathlessness = hasBreathlessness,
            systolicBP = systolicBP,
            glucose = glucose,
            symptomDuration = symptomDuration,
            chestPainSeverity = chestPainSeverity,
            hasDiabetes = hasDiabetes,
            hasHighBP = hasHighBP,
            hasHeartCondition = hasHeartCondition
        )

        launchResultActivity(result)
    }

    private fun areInputsValid(): Boolean {
        ageInput.error = null
        bpInput.error = null
        glucoseInput.error = null

        if (ageInput.text.toString().isEmpty()) {
            ageInput.error = "Age is required"
            return false
        }
        val age = ageInput.text.toString().toIntOrNull()
        if (age == null || age !in 1..120) {
            ageInput.error = "Please enter a valid age (1-120)"
            return false
        }
        if (genderRadioGroup.checkedRadioButtonId == -1) {
            Toast.makeText(this, "Please select a gender", Toast.LENGTH_SHORT).show()
            return false
        }

        val hasAnySymptom = chestPainCheckbox.isChecked || fatigueCheckbox.isChecked || breathlessnessCheckbox.isChecked
        if (hasAnySymptom && symptomDurationRadioGroup.checkedRadioButtonId == -1) {
            Toast.makeText(this, "Please select symptom duration", Toast.LENGTH_SHORT).show()
            return false
        }

        val bpString = bpInput.text.toString()
        if (bpString.isNotEmpty()) {
            val bp = bpString.toIntOrNull()
            if (bp == null || bp !in 70..250) {
                bpInput.error = "Please enter a valid BP (70-250)"
                return false
            }
        }

        val glucoseString = glucoseInput.text.toString()
        if (glucoseString.isNotEmpty()) {
            val glucose = glucoseString.toIntOrNull()
            if (glucose == null || glucose !in 50..500) {
                glucoseInput.error = "Please enter a valid glucose level (50-500)"
                return false
            }
        }

        return true
    }

    private fun launchResultActivity(result: HealthResult) {
        val intent = Intent(this, ResultActivity::class.java).apply {
            putExtra("RISK_LEVEL", result.riskLevel)
            putExtra("EXPLANATION", result.explanation)
            putExtra("ADVICE", result.advice)
        }
        startActivity(intent)
    }
}
