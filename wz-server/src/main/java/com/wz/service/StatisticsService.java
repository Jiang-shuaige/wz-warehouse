package com.wz.service;

import java.util.Map;

public interface StatisticsService {

    Map<String, Object> getDashboardStats();

    Map<String, Object> getCategoryDistribution();

    Map<String, Object> getMonthlyTrend(int months);

    Map<String, Object> getTopFlowMaterials(int limit);
}
