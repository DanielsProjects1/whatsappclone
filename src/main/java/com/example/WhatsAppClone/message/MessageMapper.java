package com.example.WhatsAppClone.message;

import com.example.WhatsAppClone.entity.Message;
import com.example.WhatsAppClone.file.FileUtils;
import org.springframework.stereotype.Service;

@Service
public class MessageMapper {
    public MessageResponse toMessageResponse(Message message) {
        return MessageResponse.builder()
                .id(message.getId())
                .content(message.getContent())
                .senderId(message.getSenderID())
                .receiverId(message.getReceiverID())
                .type(message.getType())
                .state(message.getState())
                .createdDate(message.getCreatedDate())
                // todo read the media file
                .media(FileUtils.readFileFromLocation(message.getMediaFilePath()))
                .build();
    }
}
