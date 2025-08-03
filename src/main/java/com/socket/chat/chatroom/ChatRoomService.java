package com.socket.chat.chatroom;

import java.util.Optional;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class ChatRoomService {

    private final ChatRoomRepository chatRoomRepository;

    /**
     * Lấy ID của phòng chat dựa trên sender và recipient. Nếu phòng chat không tồn tại và tham số
     * `createNewRoomIfNotExists` là true, sẽ tạo một phòng chat mới.
     *
     * @param senderId                 ID của người gửi
     * @param recipientId              ID của người nhận
     * @param createNewRoomIfNotExists Có tạo phòng chat mới nếu không tồn tại hay không
     * @return Một Optional chứa ID của phòng chat, hoặc Optional rỗng nếu phòng chat không tồn tại và không được phép
     * tạo mới
     */
    public Optional<String> getChatRoomId(String senderId, String recipientId, boolean createNewRoomIfNotExists) {
        return chatRoomRepository.findBySenderIdAndRecipientId(senderId, recipientId).map(ChatRoomDTO::getChatId)
                .or(() -> {
                    if (createNewRoomIfNotExists) {
                        var chatId = createChatId(senderId, recipientId);
                        return Optional.of(chatId);
                    }

                    return Optional.empty();
                });
    }

    /**
     * Tạo ID phòng chat dựa trên sender và recipient, đồng thời lưu hai bản ghi vào cơ sở dữ liệu để hỗ trợ tìm kiếm
     * phòng chat theo cả hai chiều (sender -> recipient và recipient -> sender).
     *
     * @param senderId    ID của người gửi
     * @param recipientId ID của người nhận
     * @return ID của phòng chat được tạo
     */
    private String createChatId(String senderId, String recipientId) {
        var chatId = String.format("%s_%s", senderId, recipientId);

        ChatRoomDTO senderRecipient = ChatRoomDTO.builder().chatId(chatId).senderId(senderId).recipientId(recipientId)
                .build();

        ChatRoomDTO recipientSender = ChatRoomDTO.builder().chatId(chatId).senderId(recipientId).recipientId(senderId)
                .build();

        chatRoomRepository.save(senderRecipient);
        chatRoomRepository.save(recipientSender);

        return chatId;
    }
}