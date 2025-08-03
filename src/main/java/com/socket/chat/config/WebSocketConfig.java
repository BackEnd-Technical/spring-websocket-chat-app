package com.socket.chat.config;

import com.fasterxml.jackson.databind.ObjectMapper;
import java.util.List;
import org.springframework.context.annotation.Configuration;
import org.springframework.messaging.converter.DefaultContentTypeResolver;
import org.springframework.messaging.converter.MappingJackson2MessageConverter;
import org.springframework.messaging.converter.MessageConverter;
import org.springframework.messaging.simp.config.MessageBrokerRegistry;
import org.springframework.util.MimeTypeUtils;
import org.springframework.web.socket.config.annotation.EnableWebSocketMessageBroker;
import org.springframework.web.socket.config.annotation.StompEndpointRegistry;
import org.springframework.web.socket.config.annotation.WebSocketMessageBrokerConfigurer;

@Configuration
@EnableWebSocketMessageBroker
public class WebSocketConfig implements WebSocketMessageBrokerConfigurer {
    @Override
    public void configureMessageBroker(MessageBrokerRegistry config) {

        /*
         * Bật một simple message broker để xử lý các message gửi từ server đến client.
         * Các client có thể subscribe đến các destination bắt đầu bằng "/topic".
         * Ví dụ: client subscribe "/topic/chat" sẽ nhận message gửi đến "/topic/chat".
         */
        config.enableSimpleBroker("/topic");

        /*
         * Định nghĩa prefix cho các message gửi từ client đến server.
         * Các message gửi đến "/app/**" sẽ được định tuyến đến các phương thức
         * controller có annotation @MessageMapping.
         * Ví dụ: message gửi đến "/app/hello" sẽ được xử lý bởi @MessageMapping("/hello").
         */
        config.setApplicationDestinationPrefixes("/app");
    }

    @Override
    public void registerStompEndpoints(StompEndpointRegistry registry) {

        /*
         * Đăng ký một endpoint WebSocket tại đường dẫn "/ws".
         * Đây là địa chỉ client sẽ dùng để mở kết nối WebSocket với server.
         * Ví dụ: client kết nối đến ws://localhost:8080/ws
         */
        registry.addEndpoint("/ws")

                /*
                 * Bật SockJS để hỗ trợ fallback nếu trình duyệt không hỗ trợ WebSocket.
                 * SockJS sẽ tự động sử dụng các phương thức thay thế như long polling hoặc xhr-streaming.
                 * Điều này giúp cải thiện khả năng tương thích giữa client và server.
                 */.withSockJS();
    }

    @Override
    public boolean configureMessageConverters(List<MessageConverter> messageConverters) {
        /*
         * Tạo một ContentTypeResolver mặc định để xác định loại MIME (Media Type) cho message.
         * Ở đây ta thiết lập MIME mặc định là "application/json".
         * Điều này giúp các message mặc định sẽ được hiểu là JSON nếu client không chỉ rõ content-type.
         */
        DefaultContentTypeResolver resolver = new DefaultContentTypeResolver();
        resolver.setDefaultMimeType(MimeTypeUtils.APPLICATION_JSON);

        /*
         * Tạo một converter sử dụng Jackson để chuyển đổi giữa JSON và object Java.
         * MappingJackson2MessageConverter là converter mặc định được dùng với WebSocket để xử lý JSON.
         */
        MappingJackson2MessageConverter converter = new MappingJackson2MessageConverter();

        /*
         * Gán một instance ObjectMapper cho converter.
         * Có thể tùy biến ObjectMapper này nếu cần cấu hình thêm (ví dụ: format date, ignore null...).
         */
        converter.setObjectMapper(new ObjectMapper());

        /*
         * Gán content type resolver (đã tạo ở trên) cho converter.
         * Điều này đảm bảo converter sẽ áp dụng content-type là JSON theo mặc định.
         */
        converter.setContentTypeResolver(resolver);

        /*
         * Thêm converter đã cấu hình vào danh sách các message converter được Spring sử dụng.
         */
        messageConverters.add(converter);

        /*
         * Trả về false để cho phép Spring sử dụng thêm các converter mặc định khác bên cạnh converter vừa thêm.
         * Nếu trả về true thì chỉ sử dụng danh sách đã khai báo (có thể gây lỗi nếu thiếu converter cần thiết).
         */
        return false;
    }
}
