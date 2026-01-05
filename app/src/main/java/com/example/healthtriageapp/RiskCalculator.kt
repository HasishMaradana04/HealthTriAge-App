package com.example.healthtriageapp

data class HealthResult(
    val riskLevel: String,
    val explanation: String,
    val advice: String
)

class RiskCalculator {

    fun calculateRisk(
        // Original inputs
        age: Int,
        gender: String,
        hasChestPain: Boolean,
        hasFatigue: Boolean,
        hasBreathlessness: Boolean,
        systolicBP: Int?,
        glucose: Int?,
        // New inputs
        symptomDuration: String,
        chestPainSeverity: Int, // 0: Mild, 1: Moderate, 2: Severe
        hasDiabetes: Boolean,
        hasHighBP: Boolean,
        hasHeartCondition: Boolean
    ): HealthResult {

        val highBP = systolicBP != null && systolicBP > 140
        val highGlucose = glucose != null && glucose > 125

        // --- High-Risk Rules ---

        // Severe chest pain is always high risk.
        if (hasChestPain && chestPainSeverity == 2) {
            return HealthResult(
                riskLevel = "High",
                explanation = "Severe chest discomfort is a critical warning sign that requires immediate evaluation to rule out a cardiac event.",
                advice = "Please seek immediate medical attention. Call your local emergency number without delay."
            )
        }

        // Chest pain of any severity with a known heart condition is high risk.
        if (hasChestPain && hasHeartCondition) {
            return HealthResult(
                riskLevel = "High",
                explanation = "Chest pain in someone with a known heart condition is a significant concern and requires urgent medical review.",
                advice = "Please seek immediate medical attention. Contact your cardiologist or go to the nearest emergency room."
            )
        }

        // Original rule: Chest pain and high blood pressure.
        if (hasChestPain && highBP) {
            return HealthResult(
                riskLevel = "High",
                explanation = "Chest pain combined with high blood pressure is a strong indicator of a potential cardiac event.",
                advice = "Please seek immediate medical attention. Call your local emergency number."
            )
        }

        // Original rule: Age and breathlessness.
        if (age > 60 && hasBreathlessness) {
            return HealthResult(
                riskLevel = "High",
                explanation = "For individuals over 60, breathlessness can be a sign of a serious respiratory or cardiac condition, especially if it persists.",
                advice = "It is highly recommended to consult a doctor today."
            )
        }

        // --- Medium-Risk Rules ---

        // Long-lasting symptoms with known conditions elevate risk.
        if ((hasFatigue || hasBreathlessness) && (symptomDuration == "More than 3 days") && (hasDiabetes || hasHighBP)) {
            return HealthResult(
                riskLevel = "Medium",
                explanation = "Persistent symptoms like fatigue or breathlessness, combined with known conditions like diabetes or high blood pressure, require medical evaluation.",
                advice = "Please schedule an appointment with your doctor to discuss your ongoing symptoms."
            )
        }

        // Original rule: Fatigue and high glucose.
        if (hasFatigue && highGlucose) {
            return HealthResult(
                riskLevel = "Medium",
                explanation = "Fatigue and high glucose can be signs of uncontrolled diabetes, which requires medical management.",
                advice = "Schedule an appointment with your doctor to discuss your symptoms and glucose levels."
            )
        }

        // Original rule: Any breathlessness or chest pain warrants attention.
        if (hasBreathlessness || hasChestPain) {
            return HealthResult(
                riskLevel = "Medium",
                explanation = "Symptoms like breathlessness or chest pain warrant medical attention, even without other factors.",
                advice = "Please consult a doctor to rule out any serious conditions. Do not ignore these symptoms."
            )
        }

        // --- Low-Risk Rules ---

        // Default for no major symptoms.
        if (!hasChestPain && !hasFatigue && !hasBreathlessness) {
            return HealthResult(
                riskLevel = "Low",
                explanation = "You have not reported any major symptoms. Pre-existing conditions should still be managed with your doctor.",
                advice = "Maintain a healthy lifestyle and continue to monitor your known conditions. Regular check-ups are always a good practice."
            )
        }

        // Default catch-all for low-risk scenarios.
        return HealthResult(
            riskLevel = "Low",
            explanation = "Your reported symptoms and conditions do not indicate a high-risk situation at this time.",
            advice = "Monitor your health and consult a doctor if new or worsening symptoms appear. Maintain a healthy lifestyle."
        )
    }
}
