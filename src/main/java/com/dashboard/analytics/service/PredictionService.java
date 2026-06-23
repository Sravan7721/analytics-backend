package com.dashboard.analytics.service;

import org.springframework.stereotype.Service;
import java.util.List;

@Service
public class PredictionService {

    // Simple linear regression to predict next value
    public double predictNextValue(List<Double> values) {
        if (values.size() < 2) return 0;

        int n = values.size();
        double sumX = 0, sumY = 0, sumXY = 0, sumX2 = 0;

        for (int i = 0; i < n; i++) {
            sumX += i;
            sumY += values.get(i);
            sumXY += i * values.get(i);
            sumX2 += i * i;
        }

        double slope = (n * sumXY - sumX * sumY) / (n * sumX2 - sumX * sumX);
        double intercept = (sumY - slope * sumX) / n;

        return Math.round(slope * n + intercept);
    }

    // Detect if value is anomaly (more than 2 standard deviations from mean)
    public boolean isAnomaly(List<Double> values, double newValue) {
        if (values.size() < 5) return false;

        double mean = values.stream().mapToDouble(Double::doubleValue).average().orElse(0);
        double variance = values.stream()
                .mapToDouble(v -> Math.pow(v - mean, 2))
                .average().orElse(0);
        double stdDev = Math.sqrt(variance);

        return Math.abs(newValue - mean) > 2 * stdDev;
    }

    // Generate alert message
    public String generateAlert(double value, double predicted, boolean isAnomaly) {
        if (isAnomaly && value > 80) {
            return "🚨 CRITICAL: CPU at " + value + "% — anomaly detected!";
        } else if (value > 80) {
            return "⚠️ WARNING: CPU usage is high at " + value + "%";
        } else if (predicted > 85) {
            return "📈 ALERT: CPU predicted to reach " + predicted + "% soon";
        }
        return null;
    }
}