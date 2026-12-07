package com.wz.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.wz.entity.InboundRecord;
import com.wz.entity.Material;
import com.wz.entity.OutboundRecord;
import com.wz.mapper.InboundRecordMapper;
import com.wz.mapper.MaterialMapper;
import com.wz.mapper.OutboundRecordMapper;
import com.wz.service.StatisticsService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class StatisticsServiceImpl implements StatisticsService {

    private final MaterialMapper materialMapper;
    private final InboundRecordMapper inboundRecordMapper;
    private final OutboundRecordMapper outboundRecordMapper;

    @Override
    public Map<String, Object> getDashboardStats() {
        Map<String, Object> stats = new LinkedHashMap<>();

        // Total materials count
        Long totalMaterials = materialMapper.selectCount(null);
        stats.put("totalMaterials", totalMaterials);

        // Total stock sum
        QueryWrapper<Material> stockQw = new QueryWrapper<>();
        stockQw.select("COALESCE(SUM(stock), 0) as totalStock");
        List<Map<String, Object>> stockResult = materialMapper.selectMaps(stockQw);
        Long totalStock = stockResult.isEmpty() ? 0L : ((Number) stockResult.get(0).get("totalStock")).longValue();
        stats.put("totalStock", totalStock);

        // Low stock count
        LambdaQueryWrapper<Material> lowStockQw = new LambdaQueryWrapper<>();
        lowStockQw.apply("stock <= min_stock");
        Long lowStockCount = materialMapper.selectCount(lowStockQw);
        stats.put("lowStockCount", lowStockCount);

        // Today inbound sum
        LocalDate today = LocalDate.now();
        QueryWrapper<InboundRecord> inboundQw = new QueryWrapper<>();
        inboundQw.select("COALESCE(SUM(quantity), 0) as total");
        inboundQw.ge("created_at", today.atStartOfDay());
        inboundQw.lt("created_at", today.plusDays(1).atStartOfDay());
        List<Map<String, Object>> inboundTodayResult = inboundRecordMapper.selectMaps(inboundQw);
        Long todayInbound = inboundTodayResult.isEmpty() ? 0L : ((Number) inboundTodayResult.get(0).get("total")).longValue();
        stats.put("todayInbound", todayInbound);

        // Today outbound sum
        QueryWrapper<OutboundRecord> outboundQw = new QueryWrapper<>();
        outboundQw.select("COALESCE(SUM(quantity), 0) as total");
        outboundQw.ge("created_at", today.atStartOfDay());
        outboundQw.lt("created_at", today.plusDays(1).atStartOfDay());
        List<Map<String, Object>> outboundTodayResult = outboundRecordMapper.selectMaps(outboundQw);
        Long todayOutbound = outboundTodayResult.isEmpty() ? 0L : ((Number) outboundTodayResult.get(0).get("total")).longValue();
        stats.put("todayOutbound", todayOutbound);

        // Recent 5 inbound records
        QueryWrapper<InboundRecord> recentInboundQw = new QueryWrapper<>();
        recentInboundQw.orderByDesc("created_at");
        recentInboundQw.last("LIMIT 5");
        List<InboundRecord> recentInbound = inboundRecordMapper.selectList(recentInboundQw);
        stats.put("recentInbound", recentInbound);

        // Recent 5 outbound records
        QueryWrapper<OutboundRecord> recentOutboundQw = new QueryWrapper<>();
        recentOutboundQw.orderByDesc("created_at");
        recentOutboundQw.last("LIMIT 5");
        List<OutboundRecord> recentOutbound = outboundRecordMapper.selectList(recentOutboundQw);
        stats.put("recentOutbound", recentOutbound);

        // Low stock materials list
        LambdaQueryWrapper<Material> lowStockListQw = new LambdaQueryWrapper<>();
        lowStockListQw.apply("stock <= min_stock");
        lowStockListQw.orderByAsc(Material::getCategory);
        List<Material> lowStockMaterials = materialMapper.selectList(lowStockListQw);
        stats.put("lowStockMaterials", lowStockMaterials);

        return stats;
    }

    @Override
    public Map<String, Object> getCategoryDistribution() {
        QueryWrapper<Material> qw = new QueryWrapper<>();
        qw.select("category, COUNT(*) as count, COALESCE(SUM(stock), 0) as stock");
        qw.groupBy("category");
        qw.orderByAsc("category");
        List<Map<String, Object>> distribution = materialMapper.selectMaps(qw);

        Map<String, Object> result = new LinkedHashMap<>();
        result.put("categories", distribution);
        return result;
    }

    @Override
    public Map<String, Object> getMonthlyTrend(int months) {
        // Generate the list of last N months
        List<String> monthLabels = new ArrayList<>();
        LocalDate now = LocalDate.now();
        for (int i = months - 1; i >= 0; i--) {
            LocalDate date = now.minusMonths(i);
            monthLabels.add(date.format(DateTimeFormatter.ofPattern("yyyy-MM")));
        }

        LocalDate startDate = now.minusMonths(months - 1).withDayOfMonth(1);
        LocalDateTime startDateTime = startDate.atStartOfDay();

        // Query inbound totals by month
        QueryWrapper<InboundRecord> inboundQw = new QueryWrapper<>();
        inboundQw.select("DATE_FORMAT(created_at, '%Y-%m') as month, COALESCE(SUM(quantity), 0) as total");
        inboundQw.ge("created_at", startDateTime);
        inboundQw.groupBy("month");
        inboundQw.orderByAsc("month");
        List<Map<String, Object>> inboundByMonth = inboundRecordMapper.selectMaps(inboundQw);

        // Query outbound totals by month
        QueryWrapper<OutboundRecord> outboundQw = new QueryWrapper<>();
        outboundQw.select("DATE_FORMAT(created_at, '%Y-%m') as month, COALESCE(SUM(quantity), 0) as total");
        outboundQw.ge("created_at", startDateTime);
        outboundQw.groupBy("month");
        outboundQw.orderByAsc("month");
        List<Map<String, Object>> outboundByMonth = outboundRecordMapper.selectMaps(outboundQw);

        // Build lookup maps
        Map<String, Long> inboundMap = new HashMap<>();
        for (Map<String, Object> row : inboundByMonth) {
            inboundMap.put((String) row.get("month"), ((Number) row.get("total")).longValue());
        }
        Map<String, Long> outboundMap = new HashMap<>();
        for (Map<String, Object> row : outboundByMonth) {
            outboundMap.put((String) row.get("month"), ((Number) row.get("total")).longValue());
        }

        // Fill arrays for all months
        List<Long> inboundData = new ArrayList<>();
        List<Long> outboundData = new ArrayList<>();
        for (String month : monthLabels) {
            inboundData.add(inboundMap.getOrDefault(month, 0L));
            outboundData.add(outboundMap.getOrDefault(month, 0L));
        }

        Map<String, Object> result = new LinkedHashMap<>();
        result.put("months", monthLabels);
        result.put("inbound", inboundData);
        result.put("outbound", outboundData);
        return result;
    }

    @Override
    public Map<String, Object> getTopFlowMaterials(int limit) {
        // Get inbound totals grouped by material code
        QueryWrapper<InboundRecord> inboundQw = new QueryWrapper<>();
        inboundQw.select("material_code, material_name, COALESCE(SUM(quantity), 0) as total");
        inboundQw.groupBy("material_code, material_name");
        List<Map<String, Object>> inboundTotals = inboundRecordMapper.selectMaps(inboundQw);

        // Get outbound totals grouped by material code
        QueryWrapper<OutboundRecord> outboundQw = new QueryWrapper<>();
        outboundQw.select("material_code, material_name, COALESCE(SUM(quantity), 0) as total");
        outboundQw.groupBy("material_code, material_name");
        List<Map<String, Object>> outboundTotals = outboundRecordMapper.selectMaps(outboundQw);

        // Merge flow totals by material code
        Map<String, FlowData> flowMap = new HashMap<>();

        for (Map<String, Object> row : inboundTotals) {
            String code = (String) row.get("material_code");
            FlowData fd = new FlowData();
            fd.materialCode = code;
            fd.materialName = (String) row.get("material_name");
            fd.totalFlow = ((Number) row.get("total")).longValue();
            flowMap.put(code, fd);
        }

        for (Map<String, Object> row : outboundTotals) {
            String code = (String) row.get("material_code");
            FlowData fd = flowMap.get(code);
            if (fd == null) {
                fd = new FlowData();
                fd.materialCode = code;
                fd.materialName = (String) row.get("material_name");
                fd.totalFlow = 0L;
                flowMap.put(code, fd);
            }
            fd.totalFlow += ((Number) row.get("total")).longValue();
        }

        // Sort descending by totalFlow and limit
        List<Map<String, Object>> topMaterials = flowMap.values().stream()
                .sorted((a, b) -> Long.compare(b.totalFlow, a.totalFlow))
                .limit(limit)
                .map(fd -> {
                    Map<String, Object> m = new LinkedHashMap<>();
                    m.put("materialCode", fd.materialCode);
                    m.put("materialName", fd.materialName);
                    m.put("totalFlow", fd.totalFlow);
                    return m;
                })
                .collect(Collectors.toList());

        Map<String, Object> result = new LinkedHashMap<>();
        result.put("topMaterials", topMaterials);
        return result;
    }

    /**
     * Simple data holder for aggregating material flow totals.
     */
    private static class FlowData {
        String materialCode;
        String materialName;
        Long totalFlow = 0L;
    }
}
