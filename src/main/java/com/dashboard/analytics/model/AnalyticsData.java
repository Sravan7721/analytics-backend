package com.dashboard.analytics.model;

import lombok.Data;
import lombok.Builder;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;
import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AnalyticsData {
    private double currentValue;
    private double predictedValue;
    private boolean isAnomaly;
    private String alert;
    private List<Double> recentValues;
}
