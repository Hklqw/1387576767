package com.mall.dto;

import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class ChatMessageRequest {

    @NotNull(message = "接收者ID不能为空")
    private Long receiverId;

    private String content;

    private String messageType = "TEXT"; // TEXT, ORDER

    private Long orderId; // 订单ID（当发送订单消息时）
}
