package com.socket.chat.user;

import lombok.Getter;
import lombok.Setter;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

@Getter
@Setter
@Document
public class UserDTO {
    @Id
    private String nickName;
    private String fullName;
    private Status status;
}