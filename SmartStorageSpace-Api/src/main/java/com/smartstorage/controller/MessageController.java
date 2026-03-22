package com.smartstorage.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.smartstorage.entity.Message;
import com.smartstorage.entity.User;
import com.smartstorage.mapper.MessageMapper;
import com.smartstorage.mapper.UserMapper;
import com.smartstorage.security.JwtTokenProvider;
import com.smartstorage.service.MessageService;
import com.smartstorage.vo.Result;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.*;

@RestController
@RequestMapping("/api/v1/messages")
public class MessageController {

    @Autowired
    private MessageService messageService;

    @Autowired
    private MessageMapper messageMapper;

    @Autowired
    private UserMapper userMapper;

    @Autowired
    private JwtTokenProvider jwtTokenProvider;

    @GetMapping
    public Result<Map<String, Object>> getMessageList(
            Authentication authentication,
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(defaultValue = "10") Integer pageSize,
            @RequestParam(required = false) String messageType,
            @RequestParam(required = false) Integer readStatus) {
        
        Long userId = jwtTokenProvider.getUserIdFromToken(authentication.getCredentials().toString());
        Page<Message> pageParam = new Page<>(page, pageSize);
        IPage<Message> messagePage = messageService.getMessageList(pageParam, userId, messageType, readStatus);
        
        Map<String, Object> result = new HashMap<>();
        result.put("list", messagePage.getRecords());
        result.put("total", messagePage.getTotal());
        return Result.success(result);
    }

    @PutMapping("/{messageId}/read")
    public Result<Void> markAsRead(@PathVariable Long messageId) {
        boolean success = messageService.markAsRead(messageId);
        return success ? Result.success() : Result.error("标记已读失败");
    }

    @PutMapping("/read-all")
    public Result<Void> markAllAsRead(Authentication authentication) {
        Long userId = jwtTokenProvider.getUserIdFromToken(authentication.getCredentials().toString());
        boolean success = messageService.markAllAsRead(userId);
        return success ? Result.success() : Result.error("标记全部已读失败");
    }

    @DeleteMapping("/{messageId}")
    public Result<Void> deleteMessage(@PathVariable Long messageId) {
        boolean success = messageService.deleteMessage(messageId);
        return success ? Result.success() : Result.error("删除消息失败");
    }

    @GetMapping("/unread-count")
    public Result<Map<String, Object>> getUnreadCount(Authentication authentication) {
        Long userId = jwtTokenProvider.getUserIdFromToken(authentication.getCredentials().toString());
        long count = messageService.getUnreadCount(userId);
        
        Map<String, Object> result = new HashMap<>();
        result.put("count", count);
        return Result.success(result);
    }

    @PostMapping("/send")
    @PreAuthorize("hasRole('ADMIN')")
    public Result<String> sendMessage(@RequestBody Map<String, Object> params) {
        List<Long> userIds = (List<Long>) params.get("userIds");
        String type = (String) params.get("type");
        String title = (String) params.get("title");
        String content = (String) params.get("content");

        if (userIds == null || userIds.isEmpty()) {
            List<User> allUsers = userMapper.selectList(null);
            userIds = new ArrayList<>();
            for (User user : allUsers) {
                userIds.add(user.getId());
            }
        }

        messageService.broadcastMessage(userIds, type, title, content);
        return Result.success("消息发送成功", "消息发送成功");
    }

    @GetMapping("/stats")
    @PreAuthorize("hasRole('ADMIN')")
    public Result<Map<String, Object>> getMessageStats() {
        Map<String, Object> stats = messageService.getMessageStats();
        return Result.success(stats);
    }

    @GetMapping("/history")
    @PreAuthorize("hasRole('ADMIN')")
    public Result<Map<String, Object>> getMessageHistory(
            @RequestParam(required = false) String type,
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(defaultValue = "10") Integer pageSize) {
        
        Page<Message> pageParam = new Page<>(page, pageSize);
        LambdaQueryWrapper<Message> wrapper = new LambdaQueryWrapper<>();
        
        if (type != null && !type.isEmpty()) {
            wrapper.eq(Message::getMessageType, type);
        }
        
        wrapper.orderByDesc(Message::getSendTime);
        IPage<Message> messagePage = messageMapper.selectPage(pageParam, wrapper);
        
        Map<String, Object> result = new HashMap<>();
        result.put("list", messagePage.getRecords());
        result.put("total", messagePage.getTotal());
        return Result.success(result);
    }
}
