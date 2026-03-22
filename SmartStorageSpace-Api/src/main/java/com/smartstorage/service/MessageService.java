package com.smartstorage.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.smartstorage.entity.Message;

import java.util.List;
import java.util.Map;

public interface MessageService {
    IPage<Message> getMessageList(Page<Message> page, Long userId, String messageType, Integer readStatus);
    boolean markAsRead(Long messageId);
    boolean markAllAsRead(Long userId);
    boolean deleteMessage(Long messageId);
    long getUnreadCount(Long userId);
    void sendMessage(Long userId, String type, String title, String content);
    void broadcastMessage(List<Long> userIds, String type, String title, String content);
    Map<String, Object> getMessageStats();
}
