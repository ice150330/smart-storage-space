package com.smartstorage.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.smartstorage.entity.Message;
import com.smartstorage.mapper.MessageMapper;
import com.smartstorage.service.MessageService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
public class MessageServiceImpl implements MessageService {

    @Autowired
    private MessageMapper messageMapper;

    @Override
    public IPage<Message> getMessageList(Page<Message> page, Long userId, String messageType, Integer readStatus) {
        LambdaQueryWrapper<Message> wrapper = new LambdaQueryWrapper<>();
        if (userId != null) {
            wrapper.eq(Message::getUserId, userId);
        }
        if (messageType != null && !messageType.isEmpty()) {
            wrapper.eq(Message::getMessageType, messageType);
        }
        if (readStatus != null) {
            wrapper.eq(Message::getReadStatus, readStatus);
        }
        wrapper.orderByDesc(Message::getSendTime);
        return messageMapper.selectPage(page, wrapper);
    }

    @Override
    public boolean markAsRead(Long messageId) {
        Message message = messageMapper.selectById(messageId);
        if (message == null) {
            return false;
        }
        message.setReadStatus(1);
        return messageMapper.updateById(message) > 0;
    }

    @Override
    public boolean markAllAsRead(Long userId) {
        LambdaQueryWrapper<Message> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Message::getUserId, userId);
        wrapper.eq(Message::getReadStatus, 0);
        List<Message> messages = messageMapper.selectList(wrapper);
        
        for (Message message : messages) {
            message.setReadStatus(1);
            messageMapper.updateById(message);
        }
        return true;
    }

    @Override
    public boolean deleteMessage(Long messageId) {
        return messageMapper.deleteById(messageId) > 0;
    }

    @Override
    public long getUnreadCount(Long userId) {
        LambdaQueryWrapper<Message> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Message::getUserId, userId);
        wrapper.eq(Message::getReadStatus, 0);
        return messageMapper.selectCount(wrapper);
    }

    @Override
    public void sendMessage(Long userId, String type, String title, String content) {
        Message message = new Message();
        message.setUserId(userId);
        message.setMessageType(type);
        message.setTitle(title);
        message.setContent(content);
        message.setReadStatus(0);
        message.setSendTime(LocalDateTime.now());
        messageMapper.insert(message);
    }

    @Override
    public void broadcastMessage(List<Long> userIds, String type, String title, String content) {
        LocalDateTime now = LocalDateTime.now();
        for (Long userId : userIds) {
            Message message = new Message();
            message.setUserId(userId);
            message.setMessageType(type);
            message.setTitle(title);
            message.setContent(content);
            message.setReadStatus(0);
            message.setSendTime(now);
            messageMapper.insert(message);
        }
    }

    @Override
    public Map<String, Object> getMessageStats() {
        Map<String, Object> stats = new HashMap<>();

        long total = messageMapper.selectCount(null);
        stats.put("total", total);

        LambdaQueryWrapper<Message> systemWrapper = new LambdaQueryWrapper<>();
        systemWrapper.eq(Message::getMessageType, "系统通知");
        long systemCount = messageMapper.selectCount(systemWrapper);
        stats.put("system", systemCount);

        LambdaQueryWrapper<Message> expireWrapper = new LambdaQueryWrapper<>();
        expireWrapper.eq(Message::getMessageType, "到期提醒");
        long expireCount = messageMapper.selectCount(expireWrapper);
        stats.put("expire", expireCount);

        LambdaQueryWrapper<Message> overdueWrapper = new LambdaQueryWrapper<>();
        overdueWrapper.eq(Message::getMessageType, "逾期提示");
        long overdueCount = messageMapper.selectCount(overdueWrapper);
        stats.put("overdue", overdueCount);

        return stats;
    }
}
