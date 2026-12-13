package com.sre.paymentguard.controller;

import io.micrometer.core.instrument.MeterRegistry;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ThreadLocalRandom;

@RestController
@RequestMapping("/api/v1/payments")
public class PaymentController {

    private final MeterRegistry meterRegistry;
    private static final List<byte[]> LEAK_BUCKET = new ArrayList<>();

    public PaymentController(MeterRegistry meterRegistry) {
        this.meterRegistry = meterRegistry;
    }

    @PostMapping("/process")
    public ResponseEntity<?> processPayment(
            @RequestParam(defaultValue = "0") int delayMs,
            @RequestParam(defaultValue = "0.0") double errorRate) throws InterruptedException {

        int actualDelay = delayMs > 0 ? delayMs : ThreadLocalRandom.current().nextInt(15, 60);
        Thread.sleep(actualDelay);

        if (ThreadLocalRandom.current().nextDouble() < errorRate) {
            meterRegistry.counter("payment_transactions_total", "status", "failed").increment();
            return ResponseEntity.internalServerError()
                    .body(Map.of("status", "FAILED", "reason", "Upstream gateway timeout"));
        }

        meterRegistry.counter("payment_transactions_total", "status", "success").increment();
        return ResponseEntity.ok(Map.of("status", "PROCESSED", "latencyMs", actualDelay));
    }

    @PostMapping("/chaos/allocate")
    public Map<String, Object> allocateMemory(@RequestParam(defaultValue = "20") int mb) {
        LEAK_BUCKET.add(new byte[mb * 1024 * 1024]);
        long usedMb = (Runtime.getRuntime().totalMemory() - Runtime.getRuntime().freeMemory()) / (1024 * 1024);
        return Map.of("allocatedBlocks", LEAK_BUCKET.size(), "approxUsedHeapMb", usedMb);
    }
}
