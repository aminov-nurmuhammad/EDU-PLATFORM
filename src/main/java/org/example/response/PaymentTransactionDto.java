package org.example.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.example.entity.PaymentTransaction;
import org.example.entity.enums.PaymentProvider;
import org.example.entity.enums.TransactionStatus;

import java.math.BigDecimal;
import java.time.Instant;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class PaymentTransactionDto {
    private Long id;
    private Long userId;
    private BigDecimal amount;
    private PaymentProvider provider;
    private String maskedCard;
    private TransactionStatus status;
    private Instant createdAt;

    public static PaymentTransactionDto fromEntity(PaymentTransaction t) {
        return PaymentTransactionDto.builder().id(t.getId()).userId(t.getUser() != null ? t.getUser().getId() : null).amount(t.getAmount()).provider(t.getProvider()).maskedCard(t.getMaskedCardNumber()).status(t.getStatus()).createdAt(t.getCreatedAt()).build();
    }
}
