package com.rikkei.bankingagent.tool;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.ai.tool.annotation.Tool;
import org.springframework.ai.tool.annotation.ToolParam;
import org.springframework.stereotype.Component;

import java.util.UUID;

/**
 * Tool chuyển khoản. LLM chỉ được gọi khi đã đủ 4 tham số bắt buộc
 * (theo ràng buộc trong System Prompt). Tại đây vẫn giữ lập trình phòng thủ
 * để chặn trường hợp LLM lỡ gọi Tool với tham số rỗng.
 */
@Component
public class BankTransferTool {

    private static final Logger log = LoggerFactory.getLogger(BankTransferTool.class);

    @Tool(description = "Thực hiện lệnh chuyển khoản ngân hàng. CHỈ gọi khi đã có đầy đủ: "
            + "senderAccountId, receiverAccountNumber, bankCode và amount.")
    public String bankTransfer(
            @ToolParam(description = "Tài khoản nguồn của người gửi") String senderAccountId,
            @ToolParam(description = "Số tài khoản của người nhận") String receiverAccountNumber,
            @ToolParam(description = "Ngân hàng thụ hưởng, ví dụ Techcombank") String bankCode,
            @ToolParam(description = "Số tiền chuyển khoản tính bằng VND") Long amount,
            @ToolParam(description = "Nội dung chuyển khoản (tùy chọn)", required = false) String content
    ) {
        log.info("[TOOL] bankTransfer: sender={}, receiver={}, bank={}, amount={}, content={}",
                senderAccountId, receiverAccountNumber, bankCode, amount, content);

        // Lập trình phòng thủ: chặn tham số rỗng dù System Prompt đã ràng buộc
        if (senderAccountId == null || senderAccountId.isBlank()
                || receiverAccountNumber == null || receiverAccountNumber.isBlank()
                || bankCode == null || bankCode.isBlank()) {
            return "GIAO DỊCH THẤT BẠI: Thiếu thông tin bắt buộc (tài khoản nguồn/nhận hoặc ngân hàng).";
        }
        if (amount == null || amount <= 0) {
            return "GIAO DỊCH THẤT BẠI: Số tiền không hợp lệ. Số tiền phải lớn hơn 0 VND.";
        }

        String note = (content == null || content.isBlank()) ? "Chuyen tien" : content;
        String transactionId = "TXN-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase();

        log.info("[TOOL] Giao dịch thành công, mã {}", transactionId);

        return String.format(
                "GIAO DỊCH THÀNH CÔNG. Mã giao dịch: %s. Đã chuyển %,d VND từ tài khoản %s "
                        + "đến tài khoản %s tại %s với nội dung \"%s\".",
                transactionId, amount, senderAccountId, receiverAccountNumber, bankCode, note);
    }
}
