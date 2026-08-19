package com.rikkei.bankingagent.controller;

import com.rikkei.bankingagent.dto.ApiResponse;
import com.rikkei.bankingagent.tool.BankTransferTool;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.client.advisor.MessageChatMemoryAdvisor;
import org.springframework.ai.chat.memory.ChatMemory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.Resource;
import org.springframework.util.StreamUtils;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.io.IOException;
import java.nio.charset.StandardCharsets;

import static org.springframework.ai.chat.client.advisor.AbstractChatMemoryAdvisor.CHAT_MEMORY_CONVERSATION_ID_KEY;

/**
 * Banking AI Agent hỗ trợ Slot Filling:
 *  - Nạp System Prompt (giao dịch viên cẩn trọng) vào ChatClient.
 *  - Gắn Chat Memory qua MessageChatMemoryAdvisor để nhớ ngữ cảnh hội thoại nhiều lượt.
 *  - Đăng ký bankTransferTool; LLM chỉ gọi Tool khi đã đủ 4 tham số bắt buộc.
 */
@RestController
@RequestMapping("/api/v1/agent")
public class BankingAgentController {

    private final ChatClient chatClient;
    private final BankTransferTool bankTransferTool;

    public BankingAgentController(ChatClient.Builder chatClientBuilder,
                                  ChatMemory chatMemory,
                                  BankTransferTool bankTransferTool,
                                  @Value("classpath:system-prompt.txt") Resource systemPrompt) throws IOException {
        String systemText = StreamUtils.copyToString(
                systemPrompt.getInputStream(), StandardCharsets.UTF_8);

        this.chatClient = chatClientBuilder
                // System Prompt định hình vai trò giao dịch viên cẩn trọng + quy tắc Slot Filling
                .defaultSystem(systemText)
                // Chat Memory: Agent nhớ các lượt hội thoại trước để gộp thông tin
                .defaultAdvisors(MessageChatMemoryAdvisor.builder(chatMemory).build())
                .build();

        this.bankTransferTool = bankTransferTool;
    }

    /**
     * Endpoint chat có trạng thái theo conversationId.
     *
     * @param prompt         tin nhắn của người dùng
     * @param conversationId khóa hội thoại; mọi lượt cùng conversationId chia sẻ chung bộ nhớ
     */
    @PostMapping("/chat")
    public ApiResponse<String> chat(
            @RequestParam("prompt") String prompt,
            @RequestParam(value = "conversationId", defaultValue = "default") String conversationId) {

        String content = chatClient
                .prompt()
                .user(prompt)
                .tools(bankTransferTool)
                // Gắn conversationId để Chat Memory tách riêng ngữ cảnh từng khách/hội thoại
                .advisors(a -> a.param(CHAT_MEMORY_CONVERSATION_ID_KEY, conversationId))
                .call()
                .content();

        return ApiResponse.success(content);
    }
}
