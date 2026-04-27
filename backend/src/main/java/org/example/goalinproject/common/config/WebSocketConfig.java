// src/main/java/org/example/goalinproject/common/config/WebSocketConfig.java
package org.example.goalinproject.common.config;

import io.jsonwebtoken.JwtException;
import org.springframework.context.annotation.Configuration;
import org.springframework.messaging.Message;
import org.springframework.messaging.MessageChannel;
import org.springframework.messaging.simp.config.ChannelRegistration;
import org.springframework.messaging.simp.config.MessageBrokerRegistry;
import org.springframework.messaging.simp.stomp.StompCommand;
import org.springframework.messaging.simp.stomp.StompHeaderAccessor;
import org.springframework.messaging.support.ChannelInterceptor;
import org.springframework.messaging.support.MessageHeaderAccessor;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.web.socket.config.annotation.EnableWebSocketMessageBroker;
import org.springframework.web.socket.config.annotation.StompEndpointRegistry;
import org.springframework.web.socket.config.annotation.WebSocketMessageBrokerConfigurer;

import java.util.List;

@Configuration
@EnableWebSocketMessageBroker
public class WebSocketConfig implements WebSocketMessageBrokerConfigurer {

    private final JwtDecoder jwtDecoder;

    public WebSocketConfig(JwtDecoder jwtDecoder) {
        this.jwtDecoder = jwtDecoder;
    }

    @Override
    public void configureMessageBroker(MessageBrokerRegistry config) {
        config.enableSimpleBroker("/topic"); // Tiền tố cho các kênh phát sóng
        config.setApplicationDestinationPrefixes("/app"); // Tiền tố cho Client gửi lên
    }

    @Override
    public void registerStompEndpoints(StompEndpointRegistry registry) {
        registry.addEndpoint("/ws-crm")
                .setAllowedOrigins("http://localhost:5173", "http://127.0.0.1:5173")
                .withSockJS();
    }

    @Override
    public void configureClientInboundChannel(ChannelRegistration registration) {
        registration.interceptors(new ChannelInterceptor() {
            @Override
            public Message<?> preSend(Message<?> message, MessageChannel channel) {
                StompHeaderAccessor accessor = MessageHeaderAccessor.getAccessor(message, StompHeaderAccessor.class);

                if (StompCommand.CONNECT.equals(accessor.getCommand())) {

                    String token = accessor.getFirstNativeHeader("Authorization");
                    if (token == null) {
                        token = accessor.getFirstNativeHeader("authorization");
                    }

                    if (token != null && token.startsWith("Bearer ")) {
                        // 🔥 1. Cắt chuỗi và loại bỏ mọi khoảng trắng thừa
                        token = token.substring(7).trim();

                        // 🔥 2. CHỐT CHẶN: Đảm bảo token không bị rỗng
                        if (!token.isEmpty()) {
                            try {
                                // Đưa Token cho JwtDecoder giải mã
                                Jwt jwt = jwtDecoder.decode(token);

                                // Lấy User ID ra
                                Long userId = jwt.getClaim("userId");
                                if (accessor.getSessionAttributes() != null) {
                                    accessor.getSessionAttributes().put("USER_ID", userId);
                                    System.out.println("✅ [WebSocket] Auth Success - User ID: " + userId);
                                }

                            } catch (Exception e) {
                                // 🔥 3. Dùng Exception e ĐỂ TÓM MỌI LOẠI LỖI (Bao gồm cả JwtException và IllegalArgumentException)
                                // Nhờ vậy đường ống WebSocket sẽ không bao giờ bị sập
                                System.err.println("❌ [WebSocket] Lỗi giải mã JWT: " + e.getMessage());
                            }
                        } else {
                            System.out.println("⚠️ [WebSocket] Token bị rỗng (Chỉ có chữ Bearer)!");
                        }
                    } else {
                        System.out.println("⚠️ [WebSocket] Client kết nối mà không gửi Token!");
                    }
                }
                return message;
            }
        });
    }
}