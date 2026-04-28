package com.project.inventoryservice;

import org.springframework.web.bind.annotation.*;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/inventory")
public class InventoryController {

    private boolean isDown = false;

    @Autowired
    private InventoryRepository inventoryRepository;

   
    // 🔷 Health check
    @GetMapping("/health")
    public String health() {
        return isDown ? "DOWN" : "UP";
    }

    // 🔷 Toggle failure
    @PostMapping("/toggle")
    public String toggle() {
        isDown = !isDown;
        return isDown ? "Inventory DOWN" : "Inventory UP";
    }

    // 🔷 Check & reduce stock
   @PostMapping("/check")
public String checkStock(@RequestParam String product, @RequestParam int quantity) {

    if (isDown) {
        throw new RuntimeException("Inventory service down");
    }

    Inventory item = inventoryRepository.findByProductName(product).orElse(null);

    if (item == null) {
        return "OUT OF STOCK ";
    }

    if (item.getQuantity() >= quantity) {
        item.setQuantity(item.getQuantity() - quantity);
        inventoryRepository.save(item);

        return "STOCK RESERVED ";
    } else {
        return "OUT OF STOCK ";
    }
}

@PostMapping("/init")
public String initData() {

    Inventory item1 = new Inventory();
    item1.setProductName("Laptop");
    item1.setQuantity(5);

    Inventory item2 = new Inventory();
    item2.setProductName("Phone");
    item2.setQuantity(10);

    inventoryRepository.save(item1);
    inventoryRepository.save(item2);

    return "Inventory initialized";
}
}