package com.socket.chat.chatmessage;

import java.util.List;
import org.springframework.data.mongodb.repository.MongoRepository;

public interface ChatMessageRepository extends MongoRepository<ChatMessageDTO, String> {
    List<ChatMessageDTO> findByChatId(String chatId);
}
