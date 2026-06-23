package com.dashboard.analytics.repository;

import com.dashboard.analytics.model.Metric;
import org.springframework.data.elasticsearch.repository.ElasticsearchRepository;
import java.util.List;

public interface MetricRepository extends ElasticsearchRepository<Metric, String> {
    List<Metric> findByName(String name);
}