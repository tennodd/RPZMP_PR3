package com.example.solarcalculator

import kotlin.math.exp
import kotlin.math.pow
import kotlin.math.sqrt
import kotlin.math.PI

object SolarCalculator {

    data class SolarResult(
        val shareOfEnergy: Double, // delta_W (percentage of "good" energy)
        val profit: Double         // Net profit in thousands (Tys. UAH)
    )

    fun calculate(
        power: Double,      // Pc (average power, MW)
        sigma: Double,      // standard deviation
        price: Double       // B (price, UAH/kWh)
    ): SolarResult {

        // calculating integration limits for a 5% error margin
        val lowerBound = power * 0.95
        val upperBound = power * 1.05
        // using our integral function to get the probability
        val probability = integrate(lowerBound, upperBound) { p ->
            normalDistribution(p, power, sigma)
        }
        // calculating energy here
        val totalEnergy = power * 24 // MWh (daily generation)
        // energy without imbalance
        val goodEnergyMWh = totalEnergy * probability
        // energy with imbalance
        val badEnergyMWh = totalEnergy * (1 - probability)
        // calculate profit/loss
        // profit = (good_energy * Price) - (bad_energy * Price)
        // multiply by 1000 to convert MWh to kWh
        // divide by 1000 to get "Thousands UAH"
        val revenue = goodEnergyMWh * price * 1000
        val penalty = badEnergyMWh * price * 1000

        val netProfit = (revenue - penalty) / 1000.0

        return SolarResult(probability * 100, netProfit)
    }

    // function for our normal distribution
    private fun normalDistribution(x: Double, mean: Double, sigma: Double): Double {
        val factor = 1 / (sigma * sqrt(2 * PI))
        val exponent = -((x - mean).pow(2)) / (2 * sigma.pow(2))
        return factor * exp(exponent)
    }

    // simple numerical integrator function
    private fun integrate(min: Double, max: Double, steps: Int = 1000, f: (Double) -> Double): Double {
        val stepSize = (max - min) / steps
        var sum = 0.0
        for (i in 0 until steps) {
            val x1 = min + i * stepSize
            val x2 = min + (i + 1) * stepSize
            sum += (f(x1) + f(x2)) / 2 * stepSize
        }
        return sum
    }
}