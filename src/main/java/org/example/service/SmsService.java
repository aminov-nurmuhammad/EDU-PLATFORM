package org.example.service;

import lombok.extern.slf4j.Slf4j;
import org.example.exception.BadRequestException;
import org.example.exception.TooManyRequestsException;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

import java.security.SecureRandom;
import java.time.Instant;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

@Slf4j
@Service
public class SmsService {
    private static final int CODE_TTL_SECONDS = 300;
    private static final int MAX_SMS_ATTEMPTS = 3;
    private final Map<String, CodeEntry> codes = new ConcurrentHashMap<>();
    private final Map<String, Integer> sendAttempts = new ConcurrentHashMap<>();
    private final SecureRandom random = new SecureRandom();

    public void sendCode(String phoneNumber, String type) {
        int attempts = sendAttempts.compute(phoneNumber, (k, v) -> v == null ? 1 : v + 1);
        if (attempts > MAX_SMS_ATTEMPTS) {
            throw new TooManyRequestsException("Too many SMS requests. Try again later.", "TOO_MANY_REQUESTS");
        }
        String code = generateNumericCode(6);
        codes.put(phoneNumber + ":" + type, new CodeEntry(code, Instant.now().getEpochSecond() + CODE_TTL_SECONDS));
        log.info("[SMS] {} code for {}: {}", type, phoneNumber, code);
    }

    public void verifyCode(String phoneNumber, String code, String type) {
        CodeEntry entry = codes.get(phoneNumber + ":" + type);
        if (entry == null) {
            throw new BadRequestException("Code not found or expired", type.equals("VERIFICATION") ? "INVALID_SMS_CODE" : "INVALID_OTP");
        }
        if (entry.isExpired()) {
            codes.remove(phoneNumber + ":" + type);
            throw new BadRequestException("Code expired", type.equals("VERIFICATION") ? "EXPIRED_SMS_CODE" : "EXPIRED_OTP");
        }
        if (!entry.code.equals(code)) {
            throw new BadRequestException("Invalid code", type.equals("VERIFICATION") ? "INVALID_SMS_CODE" : "INVALID_OTP");
        }
        codes.remove(phoneNumber + ":" + type);
        sendAttempts.remove(phoneNumber);
    }

    public void clearCode(String phoneNumber, String type) {
        codes.remove(phoneNumber + ":" + type);
        sendAttempts.remove(phoneNumber);
    }

    private String generateNumericCode(int length) {
        int min = (int) Math.pow(10, length - 1);
        int max = (int) Math.pow(10, length) - 1;
        return String.valueOf(min + random.nextInt(max - min + 1));
    }

    @Scheduled(fixedRate = 60000)
    public void cleanupExpired() {
        long now = Instant.now().getEpochSecond();
        codes.entrySet().removeIf(e -> e.getValue().expiryEpochSec < now);
        sendAttempts.entrySet().removeIf(e -> e.getValue() >= MAX_SMS_ATTEMPTS && codes.get(e.getKey()) == null);
    }

    private static class CodeEntry {
        final String code;
        final long expiryEpochSec;

        CodeEntry(String code, long expiryEpochSec) {
            this.code = code;
            this.expiryEpochSec = expiryEpochSec;
        }

        boolean isExpired() {
            return Instant.now().getEpochSecond() > expiryEpochSec;
        }
    }
}