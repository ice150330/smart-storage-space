package com.smartstorage.controller.admin;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.smartstorage.entity.Order;
import com.smartstorage.entity.StorageGrid;
import com.smartstorage.entity.User;
import com.smartstorage.mapper.OrderMapper;
import com.smartstorage.mapper.StorageGridMapper;
import com.smartstorage.mapper.UserMapper;
import com.smartstorage.vo.Result;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/v1/admin")
@PreAuthorize("hasRole('ADMIN')")
public class AdminController {

    @Autowired
    private UserMapper userMapper;

    @Autowired
    private StorageGridMapper storageGridMapper;

    @Autowired
    private OrderMapper orderMapper;

    @GetMapping("/system/stats")
    public Result<Map<String, Object>> getSystemStats() {
        long totalUsers = userMapper.selectCount(null);
        
        LambdaQueryWrapper<User> userWrapper = new LambdaQueryWrapper<>();
        userWrapper.eq(User::getStatus, 1);
        long activeUsers = userMapper.selectCount(userWrapper);
        
        long totalOrders = orderMapper.selectCount(null);
        
        LambdaQueryWrapper<Order> orderWrapper = new LambdaQueryWrapper<>();
        orderWrapper.eq(Order::getPaymentStatus, 1);
        BigDecimal totalRevenue = new BigDecimal("0");
        
        Page<Order> orderPage = new Page<>(1, 10000);
        IPage<Order> orderIPage = orderMapper.selectPage(orderPage, orderWrapper);
        for (Order order : orderIPage.getRecords()) {
            totalRevenue = totalRevenue.add(order.getTotalAmount());
        }
        
        long totalGrids = storageGridMapper.selectCount(null);
        LambdaQueryWrapper<StorageGrid> gridWrapper = new LambdaQueryWrapper<>();
        gridWrapper.eq(StorageGrid::getStatus, 1);
        long occupiedGrids = storageGridMapper.selectCount(gridWrapper);
        double gridUsage = totalGrids > 0 ? (occupiedGrids * 100.0 / totalGrids) : 0;
        
        Map<String, Object> stats = new HashMap<>();
        stats.put("totalUsers", totalUsers);
        stats.put("activeUsers", activeUsers);
        stats.put("totalOrders", totalOrders);
        stats.put("totalRevenue", totalRevenue);
        stats.put("gridUsage", gridUsage);
        
        return Result.success(stats);
    }

    @GetMapping("/system/grids/usage")
    public Result<Map<String, Object>> getGridUsageStats() {
        long total = storageGridMapper.selectCount(null);
        
        LambdaQueryWrapper<StorageGrid> availableWrapper = new LambdaQueryWrapper<>();
        availableWrapper.eq(StorageGrid::getStatus, 0);
        long available = storageGridMapper.selectCount(availableWrapper);
        
        LambdaQueryWrapper<StorageGrid> occupiedWrapper = new LambdaQueryWrapper<>();
        occupiedWrapper.eq(StorageGrid::getStatus, 1);
        long occupied = storageGridMapper.selectCount(occupiedWrapper);
        
        LambdaQueryWrapper<StorageGrid> maintenanceWrapper = new LambdaQueryWrapper<>();
        maintenanceWrapper.eq(StorageGrid::getStatus, 2);
        long maintenance = storageGridMapper.selectCount(maintenanceWrapper);
        
        double usageRate = total > 0 ? (occupied * 100.0 / total) : 0;
        
        Map<String, Object> usage = new HashMap<>();
        usage.put("total", total);
        usage.put("available", available);
        usage.put("occupied", occupied);
        usage.put("maintenance", maintenance);
        usage.put("usageRate", usageRate);
        
        Map<String, Object> result = new HashMap<>();
        result.put("usage", usage);
        return Result.success(result);
    }

    @GetMapping("/system/users/stats")
    public Result<Map<String, Object>> getUserStats(
            @RequestParam(required = false) String startDate,
            @RequestParam(required = false) String endDate) {
        
        long totalUsers = userMapper.selectCount(null);
        
        LambdaQueryWrapper<User> activeWrapper = new LambdaQueryWrapper<>();
        activeWrapper.eq(User::getStatus, 1);
        long activeUsers = userMapper.selectCount(activeWrapper);
        
        LambdaQueryWrapper<User> inactiveWrapper = new LambdaQueryWrapper<>();
        inactiveWrapper.eq(User::getStatus, 0);
        long inactiveUsers = userMapper.selectCount(inactiveWrapper);
        
        Map<String, Object> stats = new HashMap<>();
        stats.put("totalUsers", totalUsers);
        stats.put("activeUsers", activeUsers);
        stats.put("inactiveUsers", inactiveUsers);
        
        Map<String, Object> result = new HashMap<>();
        result.put("stats", stats);
        return Result.success(result);
    }

    @GetMapping("/system/revenue")
    public Result<Map<String, Object>> getRevenueData(
            @RequestParam(required = false) String startDate,
            @RequestParam(required = false) String endDate) {
        
        LambdaQueryWrapper<Order> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Order::getPaymentStatus, 1);
        wrapper.orderByAsc(Order::getCreateTime);
        
        List<Order> orders = orderMapper.selectList(wrapper);
        
        Map<String, Double> dailyRevenue = new LinkedHashMap<>();
        Map<String, Integer> dailyCount = new LinkedHashMap<>();
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("MM-dd");
        
        for (Order order : orders) {
            if (order.getCreateTime() != null && order.getTotalAmount() != null) {
                String dateKey = order.getCreateTime().format(formatter);
                dailyRevenue.merge(dateKey, order.getTotalAmount().doubleValue(), Double::sum);
                dailyCount.merge(dateKey, 1, Integer::sum);
            }
        }
        
        List<Map<String, Object>> data = new ArrayList<>();
        for (Map.Entry<String, Double> entry : dailyRevenue.entrySet()) {
            Map<String, Object> item = new HashMap<>();
            item.put("date", entry.getKey());
            item.put("amount", entry.getValue());
            item.put("count", dailyCount.get(entry.getKey()));
            data.add(item);
        }
        
        Map<String, Object> result = new HashMap<>();
        result.put("data", data);
        return Result.success(result);
    }

    @GetMapping("/system/revenue/analysis")
    public Result<Map<String, Object>> getRevenueAnalysis(
            @RequestParam(defaultValue = "date") String groupBy,
            @RequestParam(defaultValue = "day") String interval,
            @RequestParam(required = false) String startDate,
            @RequestParam(required = false) String endDate) {
        
        LambdaQueryWrapper<Order> paidWrapper = new LambdaQueryWrapper<>();
        paidWrapper.eq(Order::getPaymentStatus, 1);
        paidWrapper.orderByAsc(Order::getCreateTime);
        List<Order> paidOrders = orderMapper.selectList(paidWrapper);
        
        LambdaQueryWrapper<Order> refundWrapper = new LambdaQueryWrapper<>();
        refundWrapper.eq(Order::getOrderStatus, "已退订");
        refundWrapper.orderByAsc(Order::getRefundTime);
        List<Order> refundOrders = orderMapper.selectList(refundWrapper);
        
        Map<String, Map<String, Object>> groupedData = new LinkedHashMap<>();
        DateTimeFormatter fullFormatter = DateTimeFormatter.ofPattern("yyyy-MM-dd");
        
        for (Order order : paidOrders) {
            if (order.getCreateTime() == null || order.getTotalAmount() == null) continue;
            
            String key = getGroupKey(order, groupBy, interval, fullFormatter);
            
            if (!groupedData.containsKey(key)) {
                Map<String, Object> item = new HashMap<>();
                item.put("label", getGroupLabel(order, groupBy, interval));
                item.put("amount", 0.0);
                item.put("count", 0);
                item.put("refundAmount", 0.0);
                item.put("refundCount", 0);
                groupedData.put(key, item);
            }
            
            Map<String, Object> item = groupedData.get(key);
            item.put("amount", ((Double) item.get("amount")) + order.getTotalAmount().doubleValue());
            item.put("count", ((Integer) item.get("count")) + 1);
        }
        
        for (Order order : refundOrders) {
            if (order.getRefundTime() == null || order.getTotalAmount() == null) continue;
            
            String key = getRefundGroupKey(order, groupBy, interval, fullFormatter);
            
            if (!groupedData.containsKey(key)) {
                Map<String, Object> item = new HashMap<>();
                item.put("label", getRefundGroupLabel(order, groupBy, interval));
                item.put("amount", 0.0);
                item.put("count", 0);
                item.put("refundAmount", 0.0);
                item.put("refundCount", 0);
                groupedData.put(key, item);
            }
            
            Map<String, Object> item = groupedData.get(key);
            item.put("refundAmount", ((Double) item.get("refundAmount")) + order.getTotalAmount().doubleValue());
            item.put("refundCount", ((Integer) item.get("refundCount")) + 1);
        }
        
        List<Map<String, Object>> data = new ArrayList<>();
        for (Map.Entry<String, Map<String, Object>> entry : groupedData.entrySet()) {
            Map<String, Object> item = new HashMap<>(entry.getValue());
            item.put("key", entry.getKey());
            data.add(item);
        }
        
        double totalAmount = data.stream()
                .mapToDouble(d -> (Double) d.get("amount"))
                .sum();
        
        double totalRefundAmount = data.stream()
                .mapToDouble(d -> (Double) d.get("refundAmount"))
                .sum();
        
        Map<String, Object> result = new HashMap<>();
        result.put("data", data);
        result.put("totalAmount", totalAmount);
        result.put("totalRefundAmount", totalRefundAmount);
        result.put("totalCount", data.stream().mapToInt(d -> (Integer) d.get("count")).sum());
        result.put("totalRefundCount", data.stream().mapToInt(d -> (Integer) d.get("refundCount")).sum());
        result.put("groupBy", groupBy);
        result.put("interval", interval);
        
        return Result.success(result);
    }
    
    private String getGroupKey(Order order, String groupBy, String interval, DateTimeFormatter formatter) {
        switch (groupBy) {
            case "size":
                return order.getSize() != null ? order.getSize() : "未知";
            case "duration":
                return order.getDuration() != null ? order.getDuration() + "个月" : "未知";
            case "paymentStatus":
                return order.getPaymentStatus() != null ? 
                      (order.getPaymentStatus() == 1 ? "已支付" : "未支付") : "未知";
            case "date":
            default:
                return formatDateByInterval(order.getCreateTime(), interval);
        }
    }
    
    private String getGroupLabel(Order order, String groupBy, String interval) {
        switch (groupBy) {
            case "size":
                return order.getSize() != null ? order.getSize() : "未知";
            case "duration":
                return order.getDuration() != null ? order.getDuration() + "个月" : "未知";
            case "paymentStatus":
                return order.getPaymentStatus() != null ? 
                      (order.getPaymentStatus() == 1 ? "已支付" : "未支付") : "未知";
            case "date":
            default:
                return formatDateByInterval(order.getCreateTime(), interval);
        }
    }
    
    private String getRefundGroupKey(Order order, String groupBy, String interval, DateTimeFormatter formatter) {
        switch (groupBy) {
            case "size":
                return order.getSize() != null ? order.getSize() : "未知";
            case "duration":
                return order.getDuration() != null ? order.getDuration() + "个月" : "未知";
            case "paymentStatus":
                return "已退订";
            case "date":
            default:
                return formatDateByInterval(order.getRefundTime(), interval);
        }
    }
    
    private String getRefundGroupLabel(Order order, String groupBy, String interval) {
        switch (groupBy) {
            case "size":
                return order.getSize() != null ? order.getSize() : "未知";
            case "duration":
                return order.getDuration() != null ? order.getDuration() + "个月" : "未知";
            case "paymentStatus":
                return "已退订";
            case "date":
            default:
                return formatDateByInterval(order.getRefundTime(), interval);
        }
    }
    
    private String formatDateByInterval(java.time.LocalDateTime dateTime, String interval) {
        java.time.LocalDate date = dateTime.toLocalDate();
        switch (interval) {
            case "day":
                return date.format(DateTimeFormatter.ofPattern("MM-dd"));
            case "week":
                java.time.temporal.WeekFields weekFields = java.time.temporal.WeekFields.of(java.util.Locale.getDefault());
                int week = date.get(weekFields.weekOfWeekBasedYear());
                return date.getYear() + "年第" + week + "周";
            case "month":
                return date.format(DateTimeFormatter.ofPattern("yyyy-MM"));
            case "year":
                return date.format(DateTimeFormatter.ofPattern("yyyy"));
            default:
                return date.format(DateTimeFormatter.ofPattern("MM-dd"));
        }
    }

    @PostMapping("/storage-grids")
    public Result<StorageGrid> createGrid(@RequestBody StorageGrid grid) {
        storageGridMapper.insert(grid);
        return Result.success(grid);
    }

    @PutMapping("/storage-grids/{gridId}")
    public Result<StorageGrid> updateGrid(@PathVariable Long gridId, @RequestBody StorageGrid grid) {
        grid.setId(gridId);
        storageGridMapper.updateById(grid);
        StorageGrid updatedGrid = storageGridMapper.selectById(gridId);
        return Result.success(updatedGrid);
    }

    @DeleteMapping("/storage-grids/{gridId}")
    public Result<Void> deleteGrid(@PathVariable Long gridId) {
        storageGridMapper.deleteById(gridId);
        return Result.success();
    }

    @PostMapping("/users")
    public Result<User> createUser(@RequestBody User user) {
        userMapper.insert(user);
        return Result.success(user);
    }
}
