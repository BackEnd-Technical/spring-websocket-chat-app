package com.socket.chat.chatmessage;

import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.messaging.handler.annotation.MessageMapping;
import org.springframework.messaging.handler.annotation.Payload;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

@Controller
@RequiredArgsConstructor
public class ChatController {

    private final SimpMessagingTemplate messagingTemplate;
    private final ChatMessageService chatMessageService;

    /*
     * Xử lý các message WebSocket gửi đến "/app/chat".
     * Đây là endpoint mà client sẽ gửi message STOMP tới để bắt đầu một đoạn chat.
     */
    @MessageMapping("/chat")
    public void processMessage(@Payload ChatMessageDTO chatMessage) {
        ChatMessageDTO savedMsg = chatMessageService.save(chatMessage);

        /*
         * Gửi thông báo tin nhắn đến người nhận thông qua WebSocket.
         *
         * convertAndSendToUser sẽ gửi tới một người cụ thể (user destination),
         * dựa theo userId và mặc định prefix "/user".
         *
         * Ví dụ: người nhận có ID là "user123" thì tin nhắn sẽ được gửi tới:
         * /user/user123/queue/messages
         */
        messagingTemplate.convertAndSendToUser(chatMessage.getRecipientId(), "/queue/messages",
                new ChatNotificationDTO(savedMsg.getId(), savedMsg.getSenderId(), savedMsg.getRecipientId(),
                        savedMsg.getContent()));
    }

    /*
     * REST endpoint để lấy lịch sử tin nhắn giữa hai người dùng.
     * Gọi GET /messages/{senderId}/{recipientId} để lấy toàn bộ tin nhắn đã gửi/nhận giữa hai người.
     */
    @GetMapping("/messages/{senderId}/{recipientId}")
    public ResponseEntity<List<ChatMessageDTO>> findChatMessages(@PathVariable String senderId,
            @PathVariable String recipientId) {
        return ResponseEntity.ok(chatMessageService.findChatMessages(senderId, recipientId));
    }
}
