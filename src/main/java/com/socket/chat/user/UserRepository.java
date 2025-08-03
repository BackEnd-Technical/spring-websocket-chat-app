package com.socket.chat.user;

import java.util.List;
import org.springframework.data.mongodb.repository.MongoRepository;

public interface UserRepository extends MongoRepository<UserDTO, String> {
    List<UserDTO> findAllByStatus(Status status);
}