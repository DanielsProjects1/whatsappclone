package com.example.WhatsAppClone.chat;

import com.example.WhatsAppClone.entity.Chat;
import com.example.WhatsAppClone.entity.User;
import com.example.WhatsAppClone.repo.ChatRepository;
import com.example.WhatsAppClone.repo.UserRepository;
import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class ChatService {

    private final ChatRepository chatRepo;
    private final UserRepository userRepo;
    private final ChatMapper mapper;

    @Transactional(readOnly = true)
    public List<ChatResponse> getChatsByReceiverId(Authentication currentUser) {
        final String userId = currentUser.getName();
        return chatRepo.findChatsBySenderId(userId)
                .stream()
                .map(chat -> mapper.toChatResponse(chat, userId))
                .toList();
    }

    public String createChat(String senderId, String receiverId) {
        Optional<Chat> existingChat = chatRepo.findChatByReceiverAndSender(senderId, receiverId);
        if (existingChat.isPresent()) {
            return existingChat.get().getId();
        }

        User sender = userRepo.findUserByPublicId(senderId)
                .orElseThrow(() -> new EntityNotFoundException(("User with id " + senderId + " not found")));
        User receiver = userRepo.findUserByPublicId(receiverId)
                .orElseThrow(() -> new EntityNotFoundException(("User with id " + receiverId + " not found")));

        Chat chat = new Chat();
        chat.setSender(sender);
        chat.setRecipient(receiver);
        Chat savedChat = chatRepo.save(chat);
        return savedChat.getId();
    }
}
