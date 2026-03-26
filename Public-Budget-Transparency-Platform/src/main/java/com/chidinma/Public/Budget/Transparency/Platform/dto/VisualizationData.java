package com.chidinma.Public.Budget.Transparency.Platform.dto;

import lombok.Builder;
import lombok.Data;

import java.util.Map;

@Data
@Builder
public class VisualizationData {
    private List<PieChartData> pieChartData;
    private List<TimeSeriesData> timeSeriesData;
    private List<BarChartData> comparisonData;
    private Map<String, Object> heatmapData;
}
