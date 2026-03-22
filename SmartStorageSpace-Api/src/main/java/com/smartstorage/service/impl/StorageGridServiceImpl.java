package com.smartstorage.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.smartstorage.entity.StorageGrid;
import com.smartstorage.mapper.StorageGridMapper;
import com.smartstorage.service.StorageGridService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
public class StorageGridServiceImpl implements StorageGridService {

    @Autowired
    private StorageGridMapper storageGridMapper;

    @Override
    public IPage<StorageGrid> getGridList(Page<StorageGrid> page, String size, Integer status, String location) {
        LambdaQueryWrapper<StorageGrid> wrapper = new LambdaQueryWrapper<>();
        if (size != null && !size.isEmpty()) {
            wrapper.eq(StorageGrid::getSize, size);
        }
        if (status != null) {
            wrapper.eq(StorageGrid::getStatus, status);
        }
        if (location != null && !location.isEmpty()) {
            wrapper.like(StorageGrid::getLocation, location);
        }
        wrapper.orderByAsc(StorageGrid::getGridNo);
        return storageGridMapper.selectPage(page, wrapper);
    }

    @Override
    public StorageGrid getGridById(Long gridId) {
        return storageGridMapper.selectById(gridId);
    }

    @Override
    public StorageGrid getMyGrid(Long userId) {
        LambdaQueryWrapper<StorageGrid> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(StorageGrid::getCurrentUserId, userId);
        wrapper.eq(StorageGrid::getStatus, 1);
        return storageGridMapper.selectOne(wrapper);
    }

    @Override
    public Map<String, BigDecimal> getPrices() {
        Map<String, BigDecimal> prices = new HashMap<>();
        prices.put("小", new BigDecimal("1.00"));
        prices.put("中", new BigDecimal("1.50"));
        prices.put("大", new BigDecimal("2.00"));
        return prices;
    }

    @Override
    public boolean updateGridStatus(Long gridId, Integer status) {
        StorageGrid grid = storageGridMapper.selectById(gridId);
        if (grid == null) {
            return false;
        }
        grid.setStatus(status);
        return storageGridMapper.updateById(grid) > 0;
    }

    @Override
    public boolean releaseGrid(Long gridId) {
        StorageGrid grid = storageGridMapper.selectById(gridId);
        if (grid == null) {
            return false;
        }
        grid.setStatus(0);
        grid.setCurrentUserId(null);
        grid.setStartTime(null);
        grid.setEndTime(null);
        return storageGridMapper.updateById(grid) > 0;
    }
}
