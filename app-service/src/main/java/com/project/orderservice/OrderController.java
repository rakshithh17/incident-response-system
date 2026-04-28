package com.project.orderservice;

import org.springframework.web.bind.annotation.*;
import java.util.*;
import org.springframework.web.client.RestTemplate;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Sort;


@RestController
public class OrderController {

    private boolean isDown = false;

    private final String PAYMENT_URL = "http://localhost:8082/payment/process";

    private final String INVENTORY_URL = "http://localhost:8084/inventory/check";

    @Autowired
    private OrderRepository orderRepository;
    
   

   @PostMapping("/orders")
public Order createOrder(@RequestBody Order order) {

    
    order.setStatus("CREATED");

    RestTemplate restTemplate = new RestTemplate();

    try {
        // 🔥 Step 1: Payment
        String paymentResponse = restTemplate.postForObject(
                "http://localhost:8082/payment/process",
                null,
                String.class
        );

        if (!paymentResponse.contains("SUCCESS")) {
            order.setStatus("FAILED");
            orderRepository.save(order);
            return order;
        }

        // 🔥 Step 2: Inventory
        String inventoryResponse = restTemplate.postForObject(
                INVENTORY_URL + "?product=" + order.getProductName() + "&quantity=" + order.getQuantity(),
                null,
                String.class
        );

        if (!inventoryResponse.contains("RESERVED")) {
            order.setStatus("FAILED");
            orderRepository.save(order);
            return order;
        }

        // 🔥 SUCCESS
        order.setStatus("COMPLETED");

    } catch (Exception e) {
        order.setStatus("FAILED");
    }

    orderRepository.save(order);

    return order;
}

   @GetMapping("/orders/{id}")
    public Order getOrder(@PathVariable Long id) {
    return orderRepository.findById(id).orElse(null);
}

   @GetMapping("/orders")
    public List<Order> getAllOrders() {
     return orderRepository.findAll(Sort.by(Sort.Direction.DESC, "id"));
}

    @GetMapping("/test")
    public String test() {
        return "Hello, I am working fine! ";
    }

    @GetMapping("/health")
    public String health() {
        if(isDown)
        {
            return "DOWN";
        }
        return "UP";
    }

    @PostMapping("/toggle")
    public String toggle() {
        isDown = !isDown;

        if(isDown)
        {
            return "Service is Down now!";
        }
        else
         {
            return "Service is Up Again!";
         }
    }
}