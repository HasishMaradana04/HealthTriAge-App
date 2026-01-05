package com.example.healthtriageapp

import android.graphics.Color
import android.os.Bundle
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity

class ResultActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_result)

        val riskLevelTextView = findViewById<TextView>(R.id.riskLevelTextView)
        val explanationTextView = findViewById<TextView>(R.id.explanationTextView)
        val adviceTextView = findViewById<TextView>(R.id.adviceTextView)

        // Retrieve data with default values to prevent nulls or crashes
        val riskLevel = intent.getStringExtra("RISK_LEVEL") ?: "Not available"
        val explanation = intent.getStringExtra("EXPLANATION") ?: "Explanation not available."
        val advice = intent.getStringExtra("ADVICE") ?: "Advice not available."

        riskLevelTextView.text = riskLevel
        explanationTextView.text = explanation
        adviceTextView.text = advice

        // Set the text color based on the risk level using specific hex colors
        val riskColor = when (riskLevel) {
            "High" -> Color.parseColor("#FF4444") // A strong red
            "Medium" -> Color.parseColor("#FFBB33") // A clear amber/yellow
            "Low" -> Color.parseColor("#00C851") // A vibrant green
            else -> Color.BLACK
        }
        riskLevelTextView.setTextColor(riskColor)
    }
}
