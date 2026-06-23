package com.dashboard.analytics.controller;

import com.dashboard.analytics.model.AnalyticsData;
import com.dashboard.analytics.model.Metric;
import com.dashboard.analytics.service.MetricService;
import org.springframework.web.bind.annotation.*;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import java.time.Duration;
import java.util.List;

@RestController
@RequestMapping("/api/metrics")
public class MetricController {

    private final MetricService metricService;

    public MetricController(MetricService metricService) {
        this.metricService = metricService;
    }

    @GetMapping("/hello")
    public Mono<String> hello() {
        return Mono.just("Hello from WebFlux!");
    }

    @GetMapping(value = "/stream", produces = "text/event-stream")
    public Flux<Metric> streamMetrics() {
        return metricService.getLiveMetrics();
    }

    @GetMapping(value = "/alerts", produces = "text/event-stream")
    public Flux<AnalyticsData> streamAlerts() {
        return metricService.getAlerts();
    }

    @GetMapping("/predict")
    public Mono<AnalyticsData> getPrediction() {
        return metricService.getAlerts().next()
                .timeout(Duration.ofSeconds(10))
                .onErrorReturn(AnalyticsData.builder()
                        .alert("No alerts currently")
                        .build());
    }

    @GetMapping("/search")
    public Mono<List<Metric>> search(@RequestParam String name) {
        return Mono.fromCallable(() -> metricService.searchMetrics(name));
    }
}