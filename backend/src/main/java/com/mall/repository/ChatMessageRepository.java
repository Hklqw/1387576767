package com.mall.repository;

import com.mall.entity.ChatMessage;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ChatMessageRepository extends JpaRepository<ChatMessage, Long> {

        @Query("SELECT m FROM ChatMessage m " +
                        "LEFT JOIN FETCH m.sender " +
                        "LEFT JOIN FETCH m.receiver " +
                        "LEFT JOIN FETCH m.order " +
                        "WHERE (m.sender.id = :userId1 AND m.receiver.id = :userId2) " +
                        "   OR (m.sender.id = :userId2 AND m.receiver.id = :userId1) " +
                        "ORDER BY m.createdAt ASC")
        List<ChatMessage> findConversation(@Param("userId1") Long userId1, @Param("userId2") Long userId2);

        @Query("SELECT DISTINCT m.receiver.id FROM ChatMessage m WHERE m.sender.id = :userId")
        List<Long> findReceiverIds(@Param("userId") Long userId);

        @Query("SELECT DISTINCT m.sender.id FROM ChatMessage m WHERE m.receiver.id = :userId")
        List<Long> findSenderIds(@Param("userId") Long userId);
}
