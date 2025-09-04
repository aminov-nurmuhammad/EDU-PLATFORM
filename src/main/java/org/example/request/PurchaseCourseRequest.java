package org.example.request;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.example.entity.enums.PaymentProvider;

import java.math.BigDecimal;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class PurchaseCourseRequest {
    private Long courseId;
    private BigDecimal amount;
    private String cardNumber;
    private PaymentProvider provider;
}
