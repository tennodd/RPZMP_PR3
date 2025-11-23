package com.example.solarcalculator

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import java.util.Locale

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            MaterialTheme {
                SolarCalculatorScreen()
            }
        }
    }
}

@Composable
fun SolarCalculatorScreen() {
    //default values from the example
    var power by remember { mutableStateOf("5") }    // Pc
    var sigma1 by remember { mutableStateOf("1") }   // Sigma (no system)
    var sigma2 by remember { mutableStateOf("0.25") } // Sigma (with system)
    var price by remember { mutableStateOf("7") }    // B (Price)

    // results state
    var result1 by remember { mutableStateOf<SolarCalculator.SolarResult?>(null) }
    var result2 by remember { mutableStateOf<SolarCalculator.SolarResult?>(null) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
            .verticalScroll(rememberScrollState())
    ) {
        Text(
            "Solar Profit Calculator",
            style = MaterialTheme.typography.headlineMedium,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.padding(bottom = 16.dp)
        )

        // Inputs
        Card(modifier = Modifier.fillMaxWidth().padding(bottom = 16.dp)) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text("Initial Data", fontWeight = FontWeight.Bold, fontSize = 18.sp)
                Spacer(modifier = Modifier.height(8.dp))

                InputRow("Average Power (Pc, MW)", power) { power = it }
                InputRow("Sigma 1 (No Forecast)", sigma1) { sigma1 = it }
                InputRow("Sigma 2 (With Forecast)", sigma2) { sigma2 = it }
                InputRow("Electricity Price (B, UAH/kWh)", price) { price = it }
            }
        }

        Button(
            onClick = {
                val p = power.toDoubleOrNull() ?: 0.0
                val s1 = sigma1.toDoubleOrNull() ?: 0.0
                val s2 = sigma2.toDoubleOrNull() ?: 0.0
                val pr = price.toDoubleOrNull() ?: 0.0

                result1 = SolarCalculator.calculate(p, s1, pr)
                result2 = SolarCalculator.calculate(p, s2, pr)
            },
            modifier = Modifier.fillMaxWidth().height(50.dp)
        ) {
            Text("Calculate Profit")
        }

        Spacer(modifier = Modifier.height(24.dp))

        // results
        if (result1 != null && result2 != null) {
            Text("Results:", style = MaterialTheme.typography.headlineSmall)
            Spacer(modifier = Modifier.height(8.dp))

            // case 1
            ResultCard(
                title = "Case 1: No Forecasting",
                profit = result1!!.profit,
                share = result1!!.shareOfEnergy
            )

            Spacer(modifier = Modifier.height(8.dp))

            // case 2
            ResultCard(
                title = "Case 2: With Forecasting",
                profit = result2!!.profit,
                share = result2!!.shareOfEnergy
            )

            Spacer(modifier = Modifier.height(16.dp))

            // comparison
            val diff = result2!!.profit - result1!!.profit
            Card(
                colors = CardDefaults.cardColors(containerColor = Color(0xFFE0F7FA)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text("Conclusion", fontWeight = FontWeight.Bold)
                    Text("Profit increase: ${"%.2f".format(Locale.US, diff)} thousand UAH")
                }
            }
        }
    }
}

@Composable
fun InputRow(label: String, value: String, onValueChange: (String) -> Unit) {
    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        label = { Text(label) },
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
        modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp)
    )
}

@Composable
fun ResultCard(title: String, profit: Double, share: Double) {
    Card(
        colors = CardDefaults.cardColors(containerColor = if(profit > 0) Color(0xFFE8F5E9) else Color(0xFFFFEBEE)),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(title, fontWeight = FontWeight.Bold, fontSize = 18.sp)
            HorizontalDivider(modifier = Modifier.padding(vertical = 8.dp))
            Text("Profit: ${"%.2f".format(Locale.US, profit)} thousand UAH")
            Text("Share of valid energy: ${"%.2f".format(Locale.US, share)}%")
        }
    }
}