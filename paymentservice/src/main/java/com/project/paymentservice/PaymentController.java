package com.project.paymentservice;

import org.springframework.web.bind.annotation.*;

import java.util.Random;

@RestController
@RequestMapping("/payment")
public class PaymentController {

    private boolean isDown = false;
    private Random random = new Random();

    // 🔷 Health check (for monitor)
    @GetMapping("/health")
    public String health() {
        return isDown ? "DOWN" : "UP";
    }

    // 🔷 Toggle failure manually
    @PostMapping("/toggle")
    public String toggle() {
        isDown = !isDown;
        return isDown ? "Payment Service DOWN" : "Payment Service UP";
    }

    // 🔷 Process payment (simulate real behavior)
    @PostMapping("/process")
    public String processPayment() {

        if (isDown) {
            throw new RuntimeException("Payment service is down!");
        }

        // Simulate random failure (30%)
        if (random.nextInt(10) < 3) {
            return "PAYMENT FAILED ";
        }

        return "PAYMENT SUCCESS ";
    }
}