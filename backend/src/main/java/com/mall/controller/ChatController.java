package com.mall.controller;

import com.mall.dto.ChatMessageDTO;
import com.mall.dto.ChatMessageRequest;
import com.mall.dto.Result;
import com.mall.service.ChatService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/chat")
@RequiredArgsConstructor
@Tag(name = "聊天接口", description = "客服聊天相关操作")
public class ChatController {

    private final ChatService chatService;

    @PostMapping("/send")
    @Operation(summary = "发送消息", description = "发送聊天消息")
    public Result<ChatMessageDTO> sendMessage(@Valid @RequestBody ChatMessageRequest request) {
        try {
            return Result.success("发送成功", chatService.sendMessage(request));
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    @GetMapping("/conversation/{userId}")
    @Operation(summary = "获取对话", description = "获取与指定用户的对话记录")
    public Result<List<ChatMessageDTO>> getConversation(@PathVariable Long userId) {
        try {
            return Result.success(chatService.getConversation(userId));
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    @GetMapping("/conversations")
    @Operation(summary = "获取对话列表", description = "获取所有对话列表")
    public Result<List<ChatMessageDTO>> getConversationList() {
        try {
            return Result.success(chatService.getConversationList());
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }
}
