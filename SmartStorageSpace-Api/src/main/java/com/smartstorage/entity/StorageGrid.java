package com.smartstorage.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@TableName("storage_grid")
public class StorageGrid implements Serializable {
    @TableId(type = IdType.AUTO)
    private Long id;
    private String gridNo;
    private String size;
    private String location;
    private Integer status;
    private BigDecimal rentPrice;
    private Long currentUserId;
    private LocalDateTime startTime;
    private LocalDateTime endTime;
    private LocalDateTime createTime;
}
