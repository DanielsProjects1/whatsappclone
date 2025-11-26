package com.example.WhatsAppClone.message;

import com.example.WhatsAppClone.entity.Message;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

@RestController
@RequestMapping("/api/v1/messages")
@RequiredArgsConstructor
@Tag(name = "Message")
public class MessageController {

    private final MessageService service;

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public void saveMessage(@RequestBody MessageRequest message) {
        service.saveMessage(message);
    }

    @PostMapping(value = "/upload-media", consumes = "multipart/form-data")
    @ResponseStatus(HttpStatus.CREATED)
    public void uploadMessage(
            @RequestParam("chat-id") String chatId,
            // todo add @Parameter from swagger
            @Parameter()
            @RequestParam("file") MultipartFile file,
            Authentication auth
            ) {
        service.uploadMediaMessage(chatId, file, auth);

    }

    @PatchMapping
    @ResponseStatus(HttpStatus.ACCEPTED)
    public void setMessagesToSeen(@RequestParam("chat-id") String chatId, Authentication auth) {
        service.setMessagesToSeen(chatId, auth);
    }

    @GetMapping("/chat/{id}")
    public ResponseEntity<List<MessageResponse>> getMessages(@PathVariable("id") String chatId) {
        return ResponseEntity.ok(service.findChatMessages(chatId));

    }


}
