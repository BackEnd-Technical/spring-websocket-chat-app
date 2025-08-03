package com.socket.chat.chatroom;

import java.util.Optional;
import org.springframework.data.mongodb.repository.MongoRepository;

public interface ChatRoomRepository extends MongoRepository<ChatRoomDTO, String> {
    Optional<ChatRoomDTO> findBySenderIdAndRecipientId(String senderId, String recipientId);
}
