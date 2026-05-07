package com.mall.dto;

import lombok.Data;

import java.time.LocalDateTime;

@Data
public class ChatMessageDTO {
    private Long id;
    private Long senderId;
    private String senderName;
    private Long receiverId;
    private String receiverName;
    private String content;
    private String messageType; // TEXT, ORDER

    // Order info when messageType is ORDER
    private Long orderId;
    private String orderNo;
    private Integer orderStatus;
    private String orderStatusText;
    private java.math.BigDecimal orderAmount;

    private LocalDateTime createdAt;
    private Boolean isMine; // 是否是自己发送的
}
