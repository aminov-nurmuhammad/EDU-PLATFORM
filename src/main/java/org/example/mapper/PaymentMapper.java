package org.example.mapper;

import lombok.RequiredArgsConstructor;
import org.example.entity.PaymentTransaction;
import org.example.entity.PayoutRequest;
import org.example.response.PaymentTransactionDto;
import org.example.response.PayoutRequestDto;
import org.example.response.BalanceDto;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.util.List;
import java.util.stream.Collectors;

@Component
@RequiredArgsConstructor
public class PaymentMapper {

    public PaymentTransactionDto toPaymentTransactionDto(PaymentTransaction transaction) {
        if (transaction == null) {
            return null;
        }

        return PaymentTransactionDto.builder()
                .id(transaction.getId())
                .userId(transaction.getUser() != null ? transaction.getUser().getId() : null)
                .amount(transaction.getAmount())
                .provider(transaction.getProvider())
                .maskedCard(transaction.getMaskedCardNumber())
                .status(transaction.getStatus())
                .createdAt(transaction.getCreatedAt())
                .build();
    }

    public List<PaymentTransactionDto> toPaymentTransactionDtoList(List<PaymentTransaction> transactions) {
        if (transactions == null) {
            return List.of();
        }

        return transactions.stream()
                .map(this::toPaymentTransactionDto)
                .collect(Collectors.toList());
    }

    public PayoutRequestDto toPayoutRequestDto(PayoutRequest payoutRequest) {
        if (payoutRequest == null) {
            return null;
        }

        return PayoutRequestDto.builder()
                .id(payoutRequest.getId())
                .teacherId(payoutRequest.getTeacher().getId())
                .amount(payoutRequest.getAmount())
                .status(payoutRequest.getStatus())
                .requestedAt(payoutRequest.getRequestedAt())
                .processedAt(payoutRequest.getProcessedAt())
                .build();
    }

    public List<PayoutRequestDto> toPayoutRequestDtoList(List<PayoutRequest> payoutRequests) {
        if (payoutRequests == null) {
            return List.of();
        }

        return payoutRequests.stream()
                .map(this::toPayoutRequestDto)
                .collect(Collectors.toList());
    }

    public BalanceDto toBalanceDto(BigDecimal balance) {
        return new BalanceDto(balance != null ? balance : BigDecimal.ZERO);
    }
}
