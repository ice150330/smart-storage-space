package com.smartstorage.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.smartstorage.entity.StorageGrid;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

public interface StorageGridService {
    IPage<StorageGrid> getGridList(Page<StorageGrid> page, String size, Integer status, String location);
    StorageGrid getGridById(Long gridId);
    StorageGrid getMyGrid(Long userId);
    Map<String, BigDecimal> getPrices();
    boolean updateGridStatus(Long gridId, Integer status);
    boolean releaseGrid(Long gridId);
}
