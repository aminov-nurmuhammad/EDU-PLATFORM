package org.example.service;

import lombok.RequiredArgsConstructor;
import org.example.entity.Course;
import org.example.entity.CoursePurchase;
import org.example.entity.PaymentTransaction;
import org.example.entity.PayoutRequest;
import org.example.entity.TeacherProfile;
import org.example.entity.User;
import org.example.entity.enums.TransactionStatus;
import org.example.repository.CoursePurchaseRepository;
import org.example.repository.CourseRepository;
import org.example.repository.PaymentTransactionRepository;
import org.example.repository.PayoutRequestRepository;
import org.example.repository.TeacherProfileRepository;
import org.example.repository.UserRepository;
import org.example.request.RequestPayoutRequest;
import org.example.request.TopUpRequest;
import org.example.response.BalanceDto;
import org.example.response.PageDto;
import org.example.response.PaymentTransactionDto;
import org.example.response.PayoutRequestDto;
import org.example.util.JwtService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class PaymentService {
    
    private final CourseRepository courseRepository;
    private final UserRepository userRepository;
    private final CoursePurchaseRepository coursePurchaseRepository;
    private final PaymentTransactionRepository paymentTransactionRepository;
    
    @Transactional
    public PaymentTransaction processPayment(Long courseId, Long userId, String paymentMethod) {
        Course course = courseRepository.findById(courseId)
                .orElseThrow(() -> new IllegalArgumentException("Course not found"));
        
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new IllegalArgumentException("User not found"));
        
        if (coursePurchaseRepository.existsByBuyerAndCourse(user, course)) {
            throw new IllegalArgumentException("Course already purchased");
        }
        PaymentTransaction transaction = PaymentTransaction.builder()
                .transactionId(UUID.randomUUID().toString())
                .amount(course.getPrice())
                .currency("USD")
                .status(TransactionStatus.PENDING)
                .paymentMethod(paymentMethod)
                .user(user)
                .course(course)
                .createdAt(Instant.now())
                .build();
        transaction.setStatus(TransactionStatus.COMPLETED);
        transaction.setCompletedAt(Instant.now());
        
        PaymentTransaction savedTransaction = paymentTransactionRepository.save(transaction);
        
        CoursePurchase purchase = CoursePurchase.builder()
                .buyer(user)
                .course(course)
                .price(course.getPrice())
                .purchaseDate(Instant.now())
                .transactionId(savedTransaction.getTransactionId())
                .build();
        
        coursePurchaseRepository.save(purchase);
        
        course.setViews(course.getViews() + 1);
        courseRepository.save(course);
        
        System.out.println("Payment processed successfully: " + savedTransaction.getTransactionId());
        return savedTransaction;
    }
    
    @Transactional
    public PaymentTransaction refundPayment(String transactionId) {
        PaymentTransaction transaction = paymentTransactionRepository.findByTransactionId(transactionId);
        if (transaction == null) {
            throw new IllegalArgumentException("Transaction not found");
        }
        
        if (transaction.getStatus() != TransactionStatus.COMPLETED) {
            throw new IllegalArgumentException("Transaction cannot be refunded");
        }
        
        transaction.setStatus(TransactionStatus.REFUNDED);
        transaction.setRefundedAt(Instant.now());
        PaymentTransaction savedTransaction = paymentTransactionRepository.save(transaction);
        coursePurchaseRepository.deleteByTransactionId(transactionId);
        System.out.println("Payment refunded successfully: " + transactionId);
        return savedTransaction;
    }
    
    public PaymentTransaction getTransaction(String transactionId) {
        PaymentTransaction transaction = paymentTransactionRepository.findByTransactionId(transactionId);
        if (transaction == null) {
            throw new IllegalArgumentException("Transaction not found");
        }
        return transaction;
    }

    private final PayoutRequestRepository payoutRequestRepository;
    private final TeacherProfileRepository teacherProfileRepository;
    private final JwtService jwtService;

    @Transactional
    public PaymentTransactionDto topUp(TopUpRequest request) {
        User u = jwtService.getCurrentUser();
        PaymentTransaction tx = PaymentTransaction.builder()
                .user(u)
                .amount(request.getAmount())
                .provider(org.example.entity.enums.PaymentProvider.CARD)
                .maskedCardNumber(mask(request.getCardNumber()))
                .status(TransactionStatus.COMPLETED)
                .createdAt(Instant.now())
                .build();
        
        PaymentTransaction savedTx = paymentTransactionRepository.save(tx);
        return PaymentTransactionDto.fromEntity(savedTx);
    }

    public BalanceDto getMyBalance() {
        User u = jwtService.getCurrentUser();
        BigDecimal balance = BigDecimal.ZERO;
        return new BalanceDto(balance);
    }

    public PageDto<PaymentTransactionDto> myTransactions(int page, int size) {
        Pageable p = PageRequest.of(page, size, Sort.by(Sort.Direction.DESC, "createdAt"));
        Page<PaymentTransaction> pg = paymentTransactionRepository.findByUserId(jwtService.getCurrentUser().getId(), p);
        List<PaymentTransactionDto> items = pg.getContent().stream()
                .map(PaymentTransactionDto::fromEntity)
                .collect(Collectors.toList());
        return new PageDto<>(items, pg.getTotalElements(), pg.getNumber(), pg.getSize());
    }

    @Transactional
    public PayoutRequestDto requestPayout(RequestPayoutRequest request) {
        TeacherProfile teacher = teacherProfileRepository.findByUser(jwtService.getCurrentUser()).orElseThrow();
        PayoutRequest pr = PayoutRequest.builder()
                .teacher(teacher)
                .amount(request.getAmount())
                .status(TransactionStatus.PENDING)
                .requestedAt(Instant.now())
                .build();
        
        PayoutRequest savedPr = payoutRequestRepository.save(pr);
        return PayoutRequestDto.fromEntity(savedPr);
    }

    public PageDto<PayoutRequestDto> myPayoutRequests(int page, int size) {
        Pageable p = PageRequest.of(page, size, Sort.by(Sort.Direction.DESC, "requestedAt"));
        Page<PayoutRequest> pg = payoutRequestRepository.findByTeacherUserId(jwtService.getCurrentUser().getId(), p);
        List<PayoutRequestDto> items = pg.getContent().stream()
                .map(PayoutRequestDto::fromEntity)
                .collect(Collectors.toList());
        return new PageDto<>(items, pg.getTotalElements(), pg.getNumber(), pg.getSize());
    }

    private String mask(String card) {
        if (card == null) return null;
        String trimmed = card.replaceAll("\\s+", "");
        if (trimmed.length() <= 4) return "****";
        return "**** **** **** " + trimmed.substring(trimmed.length() - 4);
    }
}