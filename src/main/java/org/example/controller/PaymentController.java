package org.example.controller;

import org.example.request.RequestPayoutRequest;
import org.example.request.TopUpRequest;
import org.example.response.BalanceDto;
import org.example.response.PageDto;
import org.example.response.PaymentTransactionDto;
import org.example.response.PayoutRequestDto;
import org.example.service.PaymentService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
 
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/payments")
@RequiredArgsConstructor
public class PaymentController {
    private final PaymentService paymentService;

    @PostMapping("/top-up")
    public ResponseEntity<PaymentTransactionDto> topUp(@Valid @RequestBody TopUpRequest request) {
        return ResponseEntity.ok(paymentService.topUp(request));
    }

    @GetMapping("/me/balance")
    public ResponseEntity<BalanceDto> myBalance() {
        return ResponseEntity.ok(paymentService.getMyBalance());
    }

    @GetMapping("/me/transactions")
    public ResponseEntity<PageDto<PaymentTransactionDto>> myTransactions(@RequestParam(defaultValue = "0") int page,
                                                                         @RequestParam(defaultValue = "20") int size) {
        return ResponseEntity.ok(paymentService.myTransactions(page, size));
    }

    @PostMapping("/teachers/request-payout")
    public ResponseEntity<PayoutRequestDto> requestPayout(@Valid @RequestBody RequestPayoutRequest request) {
        return ResponseEntity.ok(paymentService.requestPayout(request));
    }

    @GetMapping("/teachers/payouts")
    public ResponseEntity<PageDto<PayoutRequestDto>> myPayoutRequests(@RequestParam(defaultValue = "0") int page,
                                                                      @RequestParam(defaultValue = "20") int size) {
        return ResponseEntity.ok(paymentService.myPayoutRequests(page, size));
    }
}