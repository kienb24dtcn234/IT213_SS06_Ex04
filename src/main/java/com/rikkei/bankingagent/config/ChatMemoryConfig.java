package com.rikkei.bankingagent.config;

import org.springframework.ai.chat.memory.ChatMemory;
import org.springframework.ai.chat.memory.MessageWindowChatMemory;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * Cấu hình Chat Memory để Agent nhớ ngữ cảnh hội thoại qua nhiều lượt,
 * phục vụ quá trình Slot Filling (thu thập dần thông tin còn thiếu).
 *
 * MessageWindowChatMemory là bản kế thừa của InMemoryChatMemory trong Spring AI 1.0:
 * lưu lịch sử hội thoại trong bộ nhớ (RAM), giới hạn theo cửa sổ N tin nhắn gần nhất.
 */
@Configuration
public class ChatMemoryConfig {

    @Bean
    public ChatMemory chatMemory() {
        return MessageWindowChatMemory.builder()
                .maxMessages(20) // giữ 20 tin nhắn gần nhất cho mỗi hội thoại
                .build();
    }
}
