package com.wz.controller;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.wz.common.Result;
import com.wz.entity.Material;
import com.wz.mapper.MaterialMapper;
import com.wz.mapper.SysUserMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/statistics")
@RequiredArgsConstructor
@PreAuthorize("hasAnyRole('admin', 'operator')")
public class StatisticsController {

    private final MaterialMapper materialMapper;
    private final SysUserMapper sysUserMapper;
    private final JdbcTemplate jdbcTemplate;

    @GetMapping("/dashboard")
    public Result<Map<String, Object>> dashboard() {
        Map<String, Object> stats = new LinkedHashMap<>();

        stats.put("totalMaterials", materialMapper.selectCount(null));
        int totalStock = jdbcTemplate.queryForObject(
                "SELECT COALESCE(SUM(stock), 0) FROM material", Integer.class
        );
        stats.put("totalStock", totalStock);
        stats.put("totalUsers", sysUserMapper.selectCount(null));

        // Today's inbound/outbound totals
        Long todayInbound = jdbcTemplate.queryForObject(
                "SELECT COALESCE(SUM(quantity), 0) FROM inbound_record WHERE created_at >= CURDATE()",
                Long.class
        );
        stats.put("todayInbound", todayInbound);

        Long todayOutbound = jdbcTemplate.queryForObject(
                "SELECT COALESCE(SUM(quantity), 0) FROM outbound_record WHERE created_at >= CURDATE()",
                Long.class
        );
        stats.put("todayOutbound", todayOutbound);

        // Low stock materials (stock <= min_stock and min_stock is not null)
        Long lowStockCount = jdbcTemplate.queryForObject(
                "SELECT COUNT(*) FROM material WHERE min_stock IS NOT NULL AND stock <= min_stock",
                Long.class
        );
        stats.put("lowStockCount", lowStockCount);

        // Recent 5 inbound/outbound records
        List<Map<String, Object>> recentInbound = jdbcTemplate.queryForList(
                "SELECT material_code AS materialCode, material_name AS materialName, quantity, supplier, operator, created_at AS createdAt FROM inbound_record ORDER BY created_at DESC LIMIT 5"
        );
        stats.put("recentInbound", recentInbound);

        List<Map<String, Object>> recentOutbound = jdbcTemplate.queryForList(
                "SELECT material_code AS materialCode, material_name AS materialName, quantity, department, recipient, operator, created_at AS createdAt FROM outbound_record ORDER BY created_at DESC LIMIT 5"
        );
        stats.put("recentOutbound", recentOutbound);

        // Low stock material details
        List<Map<String, Object>> lowStockMaterials = jdbcTemplate.queryForList(
                "SELECT id, code, name, specs, stock, min_stock AS minStock, unit, category FROM material WHERE min_stock IS NOT NULL AND stock <= min_stock ORDER BY stock ASC"
        );
        stats.put("lowStockMaterials", lowStockMaterials);

        return Result.success(stats);
    }

    @GetMapping("/category")
    public Result<List<Map<String, Object>>> category() {
        List<Map<String, Object>> data = jdbcTemplate.queryForList(
                "SELECT category, COUNT(*) as count, COALESCE(SUM(stock), 0) as totalStock FROM material GROUP BY category"
        );
        return Result.success(data);
    }

    @GetMapping("/monthly-trend")
    public Result<Map<String, Object>> monthlyTrend(
            @RequestParam(defaultValue = "12") int months) {
        Map<String, Object> result = new LinkedHashMap<>();

        // Generate month labels and initialize arrays
        List<String> monthLabels = new java.util.ArrayList<>();
        List<Long> inboundData = new java.util.ArrayList<>();
        List<Long> outboundData = new java.util.ArrayList<>();

        java.time.LocalDate now = java.time.LocalDate.now();
        for (int i = months - 1; i >= 0; i--) {
            java.time.LocalDate month = now.minusMonths(i);
            String label = month.format(java.time.format.DateTimeFormatter.ofPattern("yyyy-MM"));
            monthLabels.add(label);
            inboundData.add(0L);
            outboundData.add(0L);
        }

        // Fill inbound data
        List<Map<String, Object>> inboundRaw = jdbcTemplate.queryForList(
                "SELECT DATE_FORMAT(created_at, '%Y-%m') AS month, SUM(quantity) AS total " +
                "FROM inbound_record GROUP BY month ORDER BY month"
        );
        for (Map<String, Object> row : inboundRaw) {
            String month = (String) row.get("month");
            Long total = ((Number) row.get("total")).longValue();
            int idx = monthLabels.indexOf(month);
            if (idx >= 0) inboundData.set(idx, total);
        }

        // Fill outbound data
        List<Map<String, Object>> outboundRaw = jdbcTemplate.queryForList(
                "SELECT DATE_FORMAT(created_at, '%Y-%m') AS month, SUM(quantity) AS total " +
                "FROM outbound_record GROUP BY month ORDER BY month"
        );
        for (Map<String, Object> row : outboundRaw) {
            String month = (String) row.get("month");
            Long total = ((Number) row.get("total")).longValue();
            int idx = monthLabels.indexOf(month);
            if (idx >= 0) outboundData.set(idx, total);
        }

        result.put("months", monthLabels);
        result.put("inbound", inboundData);
        result.put("outbound", outboundData);
        return Result.success(result);
    }

    @GetMapping("/daily-trend")
    public Result<Map<String, Object>> dailyTrend(
            @RequestParam(defaultValue = "7") int days) {
        int range = Math.max(1, Math.min(days, 90));
        Map<String, Object> result = new LinkedHashMap<>();
        List<String> labels = new ArrayList<>();
        List<Long> inboundData = new ArrayList<>();
        List<Long> outboundData = new ArrayList<>();

        LocalDate start = LocalDate.now().minusDays(range - 1L);
        Map<String, Long> inboundMap = new HashMap<>();
        Map<String, Long> outboundMap = new HashMap<>();

        jdbcTemplate.query(
                "SELECT DATE_FORMAT(created_at, '%Y-%m-%d') AS day, SUM(quantity) AS total " +
                        "FROM inbound_record WHERE created_at >= ? GROUP BY day",
                rs -> {
                    inboundMap.put(rs.getString("day"), rs.getLong("total"));
                },
                start.atStartOfDay()
        );
        jdbcTemplate.query(
                "SELECT DATE_FORMAT(created_at, '%Y-%m-%d') AS day, SUM(quantity) AS total " +
                        "FROM outbound_record WHERE created_at >= ? GROUP BY day",
                rs -> {
                    outboundMap.put(rs.getString("day"), rs.getLong("total"));
                },
                start.atStartOfDay()
        );

        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("MM-dd");
        for (int i = range - 1; i >= 0; i--) {
            LocalDate date = LocalDate.now().minusDays(i);
            String key = date.toString();
            labels.add(date.format(formatter));
            inboundData.add(inboundMap.getOrDefault(key, 0L));
            outboundData.add(outboundMap.getOrDefault(key, 0L));
        }

        result.put("days", labels);
        result.put("inbound", inboundData);
        result.put("outbound", outboundData);
        return Result.success(result);
    }

    @GetMapping("/top-flow")
    public Result<List<Map<String, Object>>> topFlow(
            @RequestParam(defaultValue = "10") int limit) {
        // Return inbound and outbound totals separately per material
        List<Map<String, Object>> data = jdbcTemplate.queryForList(
                "SELECT m.code AS materialCode, m.name AS materialName, " +
                "COALESCE(inb.total_in, 0) AS inboundTotal, " +
                "COALESCE(outb.total_out, 0) AS outboundTotal " +
                "FROM material m " +
                "LEFT JOIN (SELECT material_id, SUM(quantity) AS total_in FROM inbound_record GROUP BY material_id) inb ON m.id = inb.material_id " +
                "LEFT JOIN (SELECT material_id, SUM(quantity) AS total_out FROM outbound_record GROUP BY material_id) outb ON m.id = outb.material_id " +
                "HAVING inboundTotal > 0 OR outboundTotal > 0 " +
                "ORDER BY (inboundTotal + outboundTotal) DESC LIMIT ?",
                limit
        );
        return Result.success(data);
    }
}
