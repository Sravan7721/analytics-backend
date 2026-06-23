package com.dashboard.analytics.websocket;

import com.dashboard.analytics.service.MetricService;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import org.springframework.stereotype.Component;
import org.springframework.web.reactive.socket.WebSocketHandler;
import org.springframework.web.reactive.socket.WebSocketSession;
import reactor.core.publisher.Mono;

@Component
public class MetricWebSocketHandler implements WebSocketHandler {

    private final MetricService metricService;
    private final ObjectMapper objectMapper;

    public MetricWebSocketHandler(MetricService metricService) {
        this.metricService = metricService;
        this.objectMapper = new ObjectMapper();
        this.objectMapper.registerModule(new JavaTimeModule());
    }

    @Override
    public Mono<Void> handle(WebSocketSession session) {
        return session.send(
                metricService.getLiveMetrics()
                        .map(metric -> {
                            try {
                                return session.textMessage(
                                        objectMapper.writeValueAsString(metric)
                                );
                            } catch (Exception e) {
                                return session.textMessage("error");
                            }
                        })
        );
    }
}