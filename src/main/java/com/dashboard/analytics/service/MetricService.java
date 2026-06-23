package com.dashboard.analytics.service;

import com.dashboard.analytics.model.AnalyticsData;
import com.dashboard.analytics.model.Metric;
import com.dashboard.analytics.repository.MetricRepository;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Sinks;
import java.time.Duration;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;

@Service
public class MetricService {

    private final Random random = new Random();
    private final MetricRepository metricRepository;
    private final PredictionService predictionService;
    private final List<Double> recentValues = new ArrayList<>();
    private final Sinks.Many<AnalyticsData> alertSink =
            Sinks.many().multicast().onBackpressureBuffer();

    public MetricService(MetricRepository metricRepository,
                         PredictionService predictionService) {
        this.metricRepository = metricRepository;
        this.predictionService = predictionService;
    }

    public Flux<Metric> getLiveMetrics() {
        return Flux.interval(Duration.ofSeconds(1))
                .map(tick -> {
                    double value = Math.round(random.nextDouble() * 100);

                    Metric metric = Metric.builder()
                            .name("cpu_usage")
                            .value(value)
                            .unit("percent")
                            .timestamp(Instant.now())
                            .build();

                    metricRepository.save(metric);

                    // Keep last 20 values for prediction
                    recentValues.add(value);
                    if (recentValues.size() > 20) {
                        recentValues.remove(0);
                    }

                    // Run predictions and anomaly detection
                    double predicted = predictionService.predictNextValue(recentValues);
                    boolean anomaly = predictionService.isAnomaly(recentValues, value);
                    String alertMsg = predictionService.generateAlert(value, predicted, anomaly);

                    // Emit alert if generated
                    if (alertMsg != null) {
                        AnalyticsData data = AnalyticsData.builder()
                                .currentValue(value)
                                .predictedValue(predicted)
                                .isAnomaly(anomaly)
                                .alert(alertMsg)
                                .recentValues(new ArrayList<>(recentValues))
                                .build();
                        alertSink.tryEmitNext(data);
                    }

                    return metric;
                });
    }

    public Flux<AnalyticsData> getAlerts() {
        return alertSink.asFlux();
    }

    public List<Metric> searchMetrics(String name) {
        return metricRepository.findByName(name);
    }
}