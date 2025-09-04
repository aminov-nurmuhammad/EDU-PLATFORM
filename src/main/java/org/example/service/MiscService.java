package org.example.service;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class MiscService {
    public Map<String, String> health() {
        return Map.of("status", "ok", "time", Instant.now().toString());
    }

    public String version() {
        return "1.0.0";
    }
}