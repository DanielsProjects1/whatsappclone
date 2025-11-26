package com.example.WhatsAppClone.message;

import com.example.WhatsAppClone.entity.Chat;
import com.example.WhatsAppClone.entity.Message;
import com.example.WhatsAppClone.entity.MessageState;
import com.example.WhatsAppClone.entity.MessageType;
import com.example.WhatsAppClone.file.FileService;
import com.example.WhatsAppClone.file.FileUtils;
import com.example.WhatsAppClone.notification.Notification;
import com.example.WhatsAppClone.notification.NotificationService;
import com.example.WhatsAppClone.notification.NotificationType;
import com.example.WhatsAppClone.repo.ChatRepository;
import com.example.WhatsAppClone.repo.MessageRepository;
import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.security.core.Authentication;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

@Service
@RequiredArgsConstructor
public class MessageService {
    private final MessageRepository messageRepo;
    private final ChatRepository chatRepo;
    private final MessageMapper mapper;
    private final FileService fileService;
    private final NotificationService notiService;

    public void saveMessage(MessageRequest req) {
        Chat chat = chatRepo.findById(req.getChatId())
                .orElseThrow(() -> new EntityNotFoundException("Chat not found"));
        Message message = new Message();
        message.setContent(req.getContent());
        message.setChat(chat);
        message.setSenderID(req.getSenderId());
        message.setReceiverID(req.getReceiverId());
        message.setType(req.getType());
        message.setState(MessageState.SENT);

        messageRepo.save(message);

        // todo notification
        Notification notification = Notification.builder()
                .chatId(chat.getId())
                .messageType(req.getType())
                .content(req.getContent())
                .senderId(req.getSenderId())
                .receiverId(req.getReceiverId())
                .type(NotificationType.MESSAGE)
                .chatName(chat.getChatName(message.getSenderID()))
                .build();

        notiService.sendNotification(message.getReceiverID(), notification);

    }

    public List<MessageResponse> findChatMessages(String chatId) {
        return messageRepo.findMessagesByChatId(chatId)
                .stream()
                .map(mapper::toMessageResponse)
                .toList();
    }

    @Transactional
    public void setMessagesToSeen(String chatId, Authentication authentication) {
        Chat chat = chatRepo.findById(chatId)
                .orElseThrow(() -> new EntityNotFoundException("Chat not found"));

        final String recipientId = getRecipientId(chat, authentication);
        messageRepo.setMessagesToSeenByChat(chatId, MessageState.SEEN);

        // todo notification
        Notification notification = Notification.builder()
                .chatId(chat.getId())
                .senderId(recipientId)
                .receiverId(getSenderId(chat, authentication))
                .type(NotificationType.SEEN)
                .build();

        notiService.sendNotification(recipientId, notification);

    }

    public void uploadMediaMessage(String chatId, MultipartFile file, Authentication auth) {
        Chat chat = chatRepo.findById(chatId)
                .orElseThrow(() -> new EntityNotFoundException("Chat not found"));

        final String senderId = getSenderId(chat, auth);
        final String recipientId = getRecipientId(chat, auth);

        final String filePath = fileService.saveFile(file, senderId);
        Message message = new Message();
        message.setChat(chat);
        message.setSenderID(senderId);
        message.setReceiverID(recipientId);
        message.setType(MessageType.IMAGE);
        message.setState(MessageState.SENT);
        message.setMediaFilePath(filePath);
        messageRepo.save(message);

        // todo notification
        Notification notification = Notification.builder()
                .chatId(chat.getId())
                .messageType(MessageType.IMAGE)
                .senderId(senderId)
                .receiverId(recipientId)
                .type(NotificationType.IMAGE)
                .image(FileUtils.readFileFromLocation(filePath))
                .build();

        notiService.sendNotification(recipientId, notification);
    }

    private String getSenderId(Chat chat, Authentication auth) {
        if (chat.getSender().getId().equals(auth.getName())) {
            return chat.getSender().getId();
        }
        return chat.getRecipient().getId();
    }

    private String getRecipientId(Chat chat, Authentication authentication) {
        if (chat.getSender().equals(authentication.getName())) {
            return chat.getRecipient().getId();
        }
        return chat.getSender().getId();
    }
}
