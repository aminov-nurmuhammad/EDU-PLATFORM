package org.example.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.example.entity.PayoutRequest;
import org.example.entity.enums.TransactionStatus;

import java.math.BigDecimal;
import java.time.Instant;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class PayoutRequestDto {
    private Long id;
    private Long teacherId;
    private BigDecimal amount;
    private TransactionStatus status;
    private Instant requestedAt;
    private Instant processedAt;

    public static PayoutRequestDto fromEntity(PayoutRequest p) {
        return PayoutRequestDto.builder()
                .id(p.getId())
                .teacherId(p.getTeacher().getId())
                .amount(p.getAmount())
                .status(p.getStatus())
                .requestedAt(p.getRequestedAt())
                .processedAt(p.getProcessedAt())
                .build();
    }
}