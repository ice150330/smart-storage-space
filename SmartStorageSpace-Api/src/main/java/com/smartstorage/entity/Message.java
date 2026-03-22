package com.smartstorage.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import java.io.Serializable;
import java.time.LocalDateTime;

@Data
@TableName("message")
public class Message implements Serializable {
    @TableId(type = IdType.AUTO)
    private Long id;
    private Long userId;
    private String messageType;
    private String title;
    private String content;
    private Integer readStatus;
    private LocalDateTime sendTime;
}
