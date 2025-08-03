package com.socket.chat.user;

import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.messaging.handler.annotation.MessageMapping;
import org.springframework.messaging.handler.annotation.Payload;
import org.springframework.messaging.handler.annotation.SendTo;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
@RequiredArgsConstructor
public class UserController {

    private final UserService userService;

    /*
     * Xử lý message STOMP gửi đến destination "/app/user.addUser".
     * Annotation @MessageMapping tương tự như @RequestMapping, nhưng dùng cho WebSocket.
     *
     * Khi client gửi message STOMP đến "/app/user.addUser", method này sẽ được gọi.
     * Sau khi xử lý, kết quả sẽ được gửi tới tất cả client đã subscribe "/user/public".
     */
    @MessageMapping("/user.addUser")
    @SendTo("/user/public")
    public UserDTO addUser(@Payload UserDTO user) {
        userService.saveUser(user);

        // Gửi lại thông tin người dùng đến tất cả client subscribe "/user/public"
        return user;
    }

    @MessageMapping("/user.disconnectUser")
    @SendTo("/user/public")
    public UserDTO disconnectUser(@Payload UserDTO user) {
        userService.disconnect(user);
        return user;
    }

    @GetMapping("/users")
    public ResponseEntity<List<UserDTO>> findConnectedUsers() {
        return ResponseEntity.ok(userService.findConnectedUsers());
    }
}
