# Bài 4: System Prompt & Xử Lý Đối Thoại Điền Khuyết Thông Tin (Slot Filling)

Spring Boot + Spring AI. Banking AI Agent đóng vai giao dịch viên cẩn trọng: chỉ gọi Tool chuyển khoản khi đã đủ 4 tham số bắt buộc; nếu thiếu thì hỏi lại và nhớ ngữ cảnh qua nhiều lượt (Chat Memory).

## Cấu trúc

```
banking-agent-slot-filling/
├── pom.xml
└── src/main/
    ├── java/com/rikkei/bankingagent/
    │   ├── BankingAgentApplication.java
    │   ├── controller/BankingAgentController.java   # System Prompt + Chat Memory + Tool
    │   ├── config/ChatMemoryConfig.java             # Cấu hình Chat Memory (in-memory)
    │   ├── dto/ApiResponse.java
    │   └── tool/BankTransferTool.java
    └── resources/
        ├── application.yml
        └── system-prompt.txt                        # Nội dung System Prompt chi tiết
```

## 3 yêu cầu của đề — cách đáp ứng

| Yêu cầu | Nơi thực hiện |
|---------|---------------|
| System Prompt giao dịch viên cẩn trọng | `resources/system-prompt.txt`, nạp qua `.defaultSystem(...)` |
| Không gọi Tool khi thiếu tham số | Ràng buộc trong System Prompt + lập trình phòng thủ trong `BankTransferTool` |
| Chat Memory nhớ ngữ cảnh (Slot Filling) | `ChatMemoryConfig` (MessageWindowChatMemory) + `MessageChatMemoryAdvisor` |

> Lưu ý phiên bản: Spring AI 1.0 thay `InMemoryChatMemory` bằng `MessageWindowChatMemory` (lưu trong RAM, giới hạn cửa sổ tin nhắn). Bản chất vẫn là in-memory chat memory như đề yêu cầu.

## Chạy

```bash
export OPENROUTER_API_KEY="sk-or-..."
mvn spring-boot:run
```

## Test cuộc đối thoại Slot Filling (dùng chung conversationId)

Lượt 1 — thiếu thông tin:
```bash
curl -X POST "http://localhost:8080/api/v1/agent/chat" \
  --data-urlencode "prompt=Chuyển giúp tôi 100k" \
  --data-urlencode "conversationId=kh-001"
```
→ Agent hỏi lại: tài khoản nguồn, số tài khoản nhận, ngân hàng nhận. (KHÔNG gọi Tool)

Lượt 2 — bổ sung thông tin (cùng conversationId):
```bash
curl -X POST "http://localhost:8080/api/v1/agent/chat" \
  --data-urlencode "prompt=Tài khoản nguồn ACC-123, tài khoản nhận là 123456 ngân hàng Techcombank" \
  --data-urlencode "conversationId=kh-001"
```
→ Đủ 4 tham số → Agent gọi Tool → phản hồi giao dịch thành công (kèm mã TXN).

## Minh chứng cần nộp
- Dán log console mô tả 2 lượt hội thoại ở trên (lượt 1 hỏi lại, lượt 2 gọi Tool thành công).
- Đẩy project lên GitHub và nộp link repository riêng cho Bài 4.
