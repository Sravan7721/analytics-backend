package com.dashboard.analytics.model;

import lombok.Data;
import lombok.Builder;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;
import java.time.Instant;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Alert {
    private String message;
    private String level;
    private double currentValue;
    private double predictedValue;
    private Instant timestamp;
}