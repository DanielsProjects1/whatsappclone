package com.example.WhatsAppClone.repo;

import com.example.WhatsAppClone.entity.Chat;
import com.example.WhatsAppClone.entity.Message;
import com.example.WhatsAppClone.entity.MessageState;
import com.example.WhatsAppClone.entity.constants.MessageConstants;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Collection;
import java.util.List;

public interface MessageRepository extends JpaRepository<Message, Long> {

    @Query(name = MessageConstants.FIND_MESSAGES_BY_CHAT_ID)
    List<Message> findMessagesByChatId(String chatId);

    @Query(name = MessageConstants.SET_MESSAGES_TO_SEEN_BY_CHAT)
    @Modifying
    void setMessagesToSeenByChat(@Param("chatId") String chatId,
                                 @Param("newState") MessageState state);
}
