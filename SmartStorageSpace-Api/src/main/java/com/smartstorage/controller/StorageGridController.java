package com.smartstorage.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.smartstorage.entity.StorageGrid;
import com.smartstorage.security.JwtTokenProvider;
import com.smartstorage.service.StorageGridService;
import com.smartstorage.vo.Result;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/v1/storage-grids")
public class StorageGridController {

    @Autowired
    private StorageGridService storageGridService;

    @Autowired
    private JwtTokenProvider jwtTokenProvider;

    @GetMapping
    public Result<Map<String, Object>> getGridList(
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(defaultValue = "20") Integer pageSize,
            @RequestParam(required = false) String size,
            @RequestParam(required = false) Integer status,
            @RequestParam(required = false) String location) {
        Page<StorageGrid> pageParam = new Page<>(page, pageSize);
        IPage<StorageGrid> gridPage = storageGridService.getGridList(pageParam, size, status, location);
        
        Map<String, Object> result = new HashMap<>();
        result.put("list", gridPage.getRecords());
        result.put("total", gridPage.getTotal());
        return Result.success(result);
    }

    @GetMapping("/{gridId}")
    public Result<StorageGrid> getGridById(@PathVariable Long gridId) {
        StorageGrid grid = storageGridService.getGridById(gridId);
        return Result.success(grid);
    }

    @GetMapping("/prices")
    public Result<Map<String, Object>> getPrices() {
        Map<String, BigDecimal> prices = storageGridService.getPrices();
        
        Map<String, Object> result = new HashMap<>();
        result.put("prices", prices);
        return Result.success(result);
    }

    @GetMapping("/my")
    public Result<StorageGrid> getMyGrid(Authentication authentication) {
        Long userId = jwtTokenProvider.getUserIdFromToken(authentication.getCredentials().toString());
        StorageGrid grid = storageGridService.getMyGrid(userId);
        return Result.success(grid);
    }

    @GetMapping("/{gridId}/status")
    public Result<Map<String, Object>> getGridStatus(@PathVariable Long gridId) {
        StorageGrid grid = storageGridService.getGridById(gridId);
        Map<String, Object> result = new HashMap<>();
        result.put("gridId", gridId);
        result.put("isOpen", false);
        result.put("lastOpenTime", grid.getStartTime());
        result.put("errorCode", null);
        return Result.success(result);
    }

    @GetMapping("/all")
    @PreAuthorize("hasRole('ADMIN')")
    public Result<List<StorageGrid>> getAllGrids() {
        Page<StorageGrid> pageParam = new Page<>(1, 1000);
        IPage<StorageGrid> gridPage = storageGridService.getGridList(pageParam, null, null, null);
        return Result.success(gridPage.getRecords());
    }

    @PostMapping("/{gridId}/release")
    @PreAuthorize("hasRole('ADMIN')")
    public Result<Void> releaseGrid(@PathVariable Long gridId) {
        boolean success = storageGridService.releaseGrid(gridId);
        return success ? Result.success() : Result.error("释放格子失败");
    }

    @PutMapping("/{gridId}/status")
    @PreAuthorize("hasRole('ADMIN')")
    public Result<Void> updateGridStatus(@PathVariable Long gridId, @RequestParam Integer status) {
        boolean success = storageGridService.updateGridStatus(gridId, status);
        return success ? Result.success() : Result.error("更新状态失败");
    }
}
