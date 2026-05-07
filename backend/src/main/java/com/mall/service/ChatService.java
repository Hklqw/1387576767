package com.mall.service;

import com.mall.dto.ChatMessageDTO;
import com.mall.dto.ChatMessageRequest;
import com.mall.entity.ChatMessage;
import com.mall.entity.Order;
import com.mall.entity.User;
import com.mall.repository.ChatMessageRepository;
import com.mall.repository.OrderRepository;
import com.mall.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class ChatService {

    private final ChatMessageRepository chatMessageRepository;
    private final UserRepository userRepository;
    private final OrderRepository orderRepository;
    private final UserService userService;

    @Transactional
    public ChatMessageDTO sendMessage(ChatMessageRequest request) {
        User sender = userService.getCurrentUserEntity();
        User receiver = userRepository.findById(request.getReceiverId())
                .orElseThrow(() -> new RuntimeException("接收者不存在"));

        ChatMessage message = new ChatMessage();
        message.setSender(sender);
        message.setReceiver(receiver);
        message.setContent(request.getContent());
        message.setMessageType(request.getMessageType() != null ? request.getMessageType() : "TEXT");

        // 如果是订单消息，关联订单
        if ("ORDER".equals(request.getMessageType()) && request.getOrderId() != null) {
            Order order = orderRepository.findById(request.getOrderId())
                    .orElseThrow(() -> new RuntimeException("订单不存在"));
            message.setOrder(order);
            message.setContent("订单消息");
        }

        message = chatMessageRepository.save(message);
        return convertToDTO(message, sender.getId());
    }

    @Transactional(readOnly = true)
    public List<ChatMessageDTO> getConversation(Long otherUserId) {
        User currentUser = userService.getCurrentUserEntity();
        List<ChatMessage> messages = chatMessageRepository.findConversation(currentUser.getId(), otherUserId);

        return messages.stream()
                .map(m -> convertToDTO(m, currentUser.getId()))
                .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public List<ChatMessageDTO> getConversationList() {
        User currentUser = userService.getCurrentUserEntity();

        // Get all partner IDs
        List<Long> receiverIds = chatMessageRepository.findReceiverIds(currentUser.getId());
        List<Long> senderIds = chatMessageRepository.findSenderIds(currentUser.getId());

        // Combine and deduplicate
        java.util.Set<Long> partnerIds = new java.util.HashSet<>();
        partnerIds.addAll(receiverIds);
        partnerIds.addAll(senderIds);
        partnerIds.remove(currentUser.getId()); // Remove self

        // 返回每个对话的最后一条消息
        return partnerIds.stream()
                .map(partnerId -> {
                    List<ChatMessage> msgs = chatMessageRepository.findConversation(currentUser.getId(), partnerId);
                    if (!msgs.isEmpty()) {
                        return convertToDTO(msgs.get(msgs.size() - 1), currentUser.getId());
                    }
                    return null;
                })
                .filter(dto -> dto != null)
                .collect(Collectors.toList());
    }

    private ChatMessageDTO convertToDTO(ChatMessage message, Long currentUserId) {
        ChatMessageDTO dto = new ChatMessageDTO();
        dto.setId(message.getId());
        dto.setSenderId(message.getSender().getId());
        dto.setSenderName(message.getSender().getUsername());
        dto.setReceiverId(message.getReceiver().getId());
        dto.setReceiverName(message.getReceiver().getUsername());
        dto.setContent(message.getContent());
        dto.setMessageType(message.getMessageType());
        dto.setCreatedAt(message.getCreatedAt());
        dto.setIsMine(message.getSender().getId().equals(currentUserId));

        // 如果是订单消息，填充订单信息
        if ("ORDER".equals(message.getMessageType()) && message.getOrder() != null) {
            Order order = message.getOrder();
            dto.setOrderId(order.getId());
            dto.setOrderNo(order.getOrderNo());
            dto.setOrderStatus(order.getStatus());
            dto.setOrderStatusText(getOrderStatusText(order.getStatus()));
            dto.setOrderAmount(order.getTotalAmount());
        }

        return dto;
    }

    private String getOrderStatusText(Integer status) {
        return switch (status) {
            case 0 -> "待支付";
            case 1 -> "已支付";
            case 2 -> "已发货";
            case 3 -> "已签收";
            case 4 -> "已取消";
            default -> "未知状态";
        };
    }
}
