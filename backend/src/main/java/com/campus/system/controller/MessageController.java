package com.campus.system.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.campus.system.common.Result;
import com.campus.system.entity.Message;
import com.campus.system.mapper.MessageMapper;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import javax.servlet.http.HttpServletRequest;
import java.util.List;

@RestController
@RequestMapping("/api/messages")
public class MessageController {

    @Resource
    private MessageMapper messageMapper;

    /** 发送消息 */
    @PostMapping("/send")
    public Result<?> send(HttpServletRequest request, @RequestBody Message msg) {
        Long userId = (Long) request.getAttribute("userId");
        msg.setSenderId(userId);
        messageMapper.insert(msg);
        return Result.success(msg);
    }

    /** 获取与某用户的聊天记录 */
    @GetMapping("/chat/{targetUserId}")
    public Result<?> chat(HttpServletRequest request, @PathVariable Long targetUserId,
                          @RequestParam(required = false) Long productId) {
        Long userId = (Long) request.getAttribute("userId");
        LambdaQueryWrapper<Message> wrapper = new LambdaQueryWrapper<>();
        // 双向消息：我是发送方或接收方，对方是接收方或发送方
        wrapper.and(w -> w
                .and(a -> a.eq(Message::getSenderId, userId).eq(Message::getReceiverId, targetUserId))
                .or(a -> a.eq(Message::getSenderId, targetUserId).eq(Message::getReceiverId, userId))
        );
        if (productId != null) {
            wrapper.eq(Message::getProductId, productId);
        }
        wrapper.orderByAsc(Message::getCreateTime);
        return Result.success(messageMapper.selectList(wrapper));
    }

    /** 获取当前用户的会话列表 */
    @GetMapping("/conversations")
    public Result<?> conversations(HttpServletRequest request) {
        Long userId = (Long) request.getAttribute("userId");
        // 查询所有与我相关的消息，按对方聚合
        List<Message> all = messageMapper.selectList(
                new LambdaQueryWrapper<Message>()
                        .and(w -> w.eq(Message::getSenderId, userId).or().eq(Message::getReceiverId, userId))
                        .orderByDesc(Message::getCreateTime)
        );
        return Result.success(all);
    }
}
